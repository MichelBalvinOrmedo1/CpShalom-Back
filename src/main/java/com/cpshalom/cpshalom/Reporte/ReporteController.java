package com.cpshalom.cpshalom.Reporte;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cpshalom.cpshalom.ApiResponse.ApiResponse;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/financiero")
    public ResponseEntity<ApiResponse<ResumenFinancieroDTO>> resumenFinanciero(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(ApiResponse.success("Reporte financiero generado",
                reporteService.getResumenFinanciero(inicio, fin)));
    }

    @GetMapping("/financiero/pdf")
    public ResponseEntity<byte[]> resumenFinancieroPdf(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        byte[] pdf = reporteService.getResumenFinancieroPdf(inicio, fin);
        String nombreArchivo = "reporte-financiero-" + inicio + "-" + fin + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(nombreArchivo).build());

        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/citas")
    public ResponseEntity<ApiResponse<ResumenCitasDTO>> resumenCitas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(ApiResponse.success("Reporte de citas generado",
                reporteService.getResumenCitas(inicio, fin)));
    }
}

