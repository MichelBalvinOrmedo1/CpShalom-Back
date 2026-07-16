package com.cpshalom.cpshalom.Recordatorio;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cpshalom.cpshalom.Cita.Cita;
import com.cpshalom.cpshalom.Cita.CitaRepository;
import com.cpshalom.cpshalom.enums.EstadoCita;

@Service
public class RecordatorioService {

    private static final Logger log = LoggerFactory.getLogger(RecordatorioService.class);

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional(readOnly = true)
    public void enviarRecordatoriosDiarios() {
        LocalDate manana = LocalDate.now().plusDays(1);
        List<Cita> citas = citaRepository.findByFechaCitaAndEstadoCita(manana, EstadoCita.PROGRAMADA);

        log.info("Enviando recordatorios para {} cita(s) del {}", citas.size(), manana);

        for (Cita cita : citas) {
            String correo = cita.getPaciente().getCorreoElectronico();
            if (correo != null && !correo.isBlank()) {
                try {
                    enviarCorreo(cita, correo);
                    log.info("Recordatorio enviado a {}", correo);
                } catch (Exception e) {
                    log.error("Error enviando recordatorio a {}: {}", correo, e.getMessage());
                }
            }
        }
    }

    private void enviarCorreo(Cita cita, String destino) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destino);
        mensaje.setSubject("Recordatorio de cita - " + cita.getFechaCita());
        mensaje.setText(
            "Estimado/a " + cita.getPaciente().getNombres() + " " + cita.getPaciente().getApellidos() + ",\n\n" +
            "Le recordamos que tiene una cita programada para mañana:\n" +
            "  Fecha  : " + cita.getFechaCita() + "\n" +
            "  Hora   : " + cita.getHoraCita() + "\n" +
            "  Tipo   : " + (cita.getTipoCita() != null ? cita.getTipoCita().name() : "-") + "\n" +
            "  Profesional: " + cita.getProfesional().getNombres() + " " + cita.getProfesional().getApellidos() + "\n\n" +
            "Si necesita cancelar o reprogramar, contáctenos con anticipación.\n\n" +
            "Atentamente,\nConsultorio Psicológico"
        );
        mailSender.send(mensaje);
    }
}

