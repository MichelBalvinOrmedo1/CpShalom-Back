package com.cpshalom.cpshalom.Reporte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.cpshalom.cpshalom.Cita.Cita;
import com.cpshalom.cpshalom.Cita.CitaRepository;
import com.cpshalom.cpshalom.Pago.Pago;
import com.cpshalom.cpshalom.Pago.PagoRepository;
import com.cpshalom.cpshalom.enums.EstadoPago;
import com.cpshalom.cpshalom.exception.InternalServerException;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Service
@Transactional(readOnly = true)
public class ReporteService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private CitaRepository citaRepository;

    public ResumenFinancieroDTO getResumenFinanciero(LocalDate inicio, LocalDate fin) {
        LocalDateTime dtInicio = inicio.atStartOfDay();
        LocalDateTime dtFin = fin.atTime(LocalTime.MAX);

        List<Pago> pagos = pagoRepository.findByFechaPagoBetween(dtInicio, dtFin);

        BigDecimal totalIngresos = pagos.stream()
                .filter(p -> p.getEstadoPago() == EstadoPago.PAGADO)
                .map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long completados = pagos.stream().filter(p -> p.getEstadoPago() == EstadoPago.PAGADO).count();
        long pendientes = pagos.stream().filter(p -> p.getEstadoPago() == EstadoPago.PENDIENTE).count();

        Map<String, BigDecimal> porMetodo = pagos.stream()
                .filter(p -> p.getEstadoPago() == EstadoPago.PAGADO)
                .collect(Collectors.groupingBy(
                        p -> p.getMetodoPago().name(),
                        Collectors.reducing(BigDecimal.ZERO, Pago::getMonto, BigDecimal::add)));

        return ResumenFinancieroDTO.builder()
                .totalIngresos(totalIngresos)
                .totalPagos(pagos.size())
                .pagosCompletados((int) completados)
                .pagosPendientes((int) pendientes)
                .ingresosPorMetodoPago(porMetodo)
                .periodoInicio(inicio.toString())
                .periodoFin(fin.toString())
                .build();
    }

    public byte[] getResumenFinancieroPdf(LocalDate inicio, LocalDate fin) {
        ResumenFinancieroDTO resumen = getResumenFinanciero(inicio, fin);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 60, 60);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);

            Paragraph titulo = new Paragraph("Reporte Financiero", titleFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(4);
            document.add(titulo);

            Paragraph periodo = new Paragraph("Período: " + inicio + " al " + fin, smallFont);
            periodo.setAlignment(Element.ALIGN_CENTER);
            periodo.setSpacingAfter(20);
            document.add(periodo);

            document.add(new Paragraph("Resumen General", sectionFont));
            document.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(2);
            tabla.setWidthPercentage(70);
            tabla.setHorizontalAlignment(Element.ALIGN_LEFT);
            tabla.setSpacingAfter(20);

            agregarFilaTabla(tabla, "Total de pagos registrados", String.valueOf(resumen.getTotalPagos()), normalFont);
            agregarFilaTabla(tabla, "Pagos completados", String.valueOf(resumen.getPagosCompletados()), normalFont);
            agregarFilaTabla(tabla, "Pagos pendientes", String.valueOf(resumen.getPagosPendientes()), normalFont);
            agregarFilaTabla(tabla, "Total ingresos", "S/ " + resumen.getTotalIngresos(), normalFont);
            document.add(tabla);

            if (!resumen.getIngresosPorMetodoPago().isEmpty()) {
                document.add(new Paragraph("Ingresos por Método de Pago", sectionFont));
                document.add(new Paragraph(" "));

                PdfPTable tablaMetodos = new PdfPTable(2);
                tablaMetodos.setWidthPercentage(60);
                tablaMetodos.setHorizontalAlignment(Element.ALIGN_LEFT);

                PdfPCell h1 = new PdfPCell(new Phrase("Método", sectionFont));
                PdfPCell h2 = new PdfPCell(new Phrase("Total", sectionFont));
                h1.setBackgroundColor(new Color(220, 220, 220));
                h2.setBackgroundColor(new Color(220, 220, 220));
                tablaMetodos.addCell(h1);
                tablaMetodos.addCell(h2);

                resumen.getIngresosPorMetodoPago().forEach((metodo, monto) -> {
                    tablaMetodos.addCell(new Phrase(metodo, normalFont));
                    tablaMetodos.addCell(new Phrase("S/ " + monto, normalFont));
                });

                document.add(tablaMetodos);
            }

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new InternalServerException("Error generando PDF: " + e.getMessage());
        }
    }

    public ResumenCitasDTO getResumenCitas(LocalDate inicio, LocalDate fin) {
        List<Cita> citas = citaRepository.findByFechaCitaBetween(inicio, fin);

        Map<String, Long> porEstado = citas.stream()
                .collect(Collectors.groupingBy(c -> c.getEstadoCita().name(), Collectors.counting()));

        Map<String, Long> porTipo = new LinkedHashMap<>();
        citas.stream()
                .filter(c -> c.getTipoCita() != null)
                .collect(Collectors.groupingBy(c -> c.getTipoCita().name(), Collectors.counting()))
                .forEach(porTipo::put);

        return ResumenCitasDTO.builder()
                .totalCitas(citas.size())
                .porEstado(porEstado)
                .porTipo(porTipo)
                .periodoInicio(inicio.toString())
                .periodoFin(fin.toString())
                .build();
    }

    private void agregarFilaTabla(PdfPTable tabla, String label, String valor, Font font) {
        tabla.addCell(new Phrase(label, font));
        tabla.addCell(new Phrase(valor, font));
    }
}

