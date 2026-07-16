package com.cpshalom.cpshalom.DocumentoClinico;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentoClinicoDTO {
    private UUID id;
    private UUID idHistoria;
    private String nombreArchivo;
    private String rutaArchivo;
    private String tipoArchivo;
    private Long tamanoBytes;
    private LocalDateTime fechaSubida;
}

