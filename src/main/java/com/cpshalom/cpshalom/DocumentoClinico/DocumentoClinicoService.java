package com.cpshalom.cpshalom.DocumentoClinico;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.cpshalom.cpshalom.HistoriaClinica.HistoriaClinica;
import com.cpshalom.cpshalom.HistoriaClinica.HistoriaClinicaService;
import com.cpshalom.cpshalom.exception.BadRequestException;
import com.cpshalom.cpshalom.exception.InternalServerException;
import com.cpshalom.cpshalom.exception.NotFoundException;

@Service
@Transactional
public class DocumentoClinicoService {

    @Autowired
    private DocumentoClinicoRepository documentoRepository;

    @Autowired
    private HistoriaClinicaService historiaClinicaService;

    @Value("${app.documentos.directorio:src/main/resources/static/documentos}")
    private String directorioBase;

    @Transactional(readOnly = true)
    public List<DocumentoClinicoDTO> findByHistoria(UUID idHistoria) {
        historiaClinicaService.findOrThrow(idHistoria);
        return documentoRepository.findByHistoriaClinicaId(idHistoria)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public DocumentoClinicoDTO upload(UUID idHistoria, MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new BadRequestException("El archivo no puede estar vacío");
        }

        HistoriaClinica historia = historiaClinicaService.findOrThrow(idHistoria);

        String nombreOriginal = archivo.getOriginalFilename();
        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            throw new BadRequestException("El archivo no tiene nombre");
        }

        String extension = "";
        int idx = nombreOriginal.lastIndexOf('.');
        if (idx >= 0) {
            extension = nombreOriginal.substring(idx);
        }
        String nombreUnico = UUID.randomUUID() + extension;

        Path dirPath = Paths.get(directorioBase, idHistoria.toString());
        Path rutaCompleta = dirPath.resolve(nombreUnico);

        try {
            Files.createDirectories(dirPath);
            Files.copy(archivo.getInputStream(), rutaCompleta, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new InternalServerException("Error al guardar el archivo: " + e.getMessage());
        }

        String rutaRelativa = "documentos/" + idHistoria + "/" + nombreUnico;

        DocumentoClinico doc = DocumentoClinico.builder()
                .historiaClinica(historia)
                .nombreArchivo(nombreOriginal)
                .rutaArchivo(rutaRelativa)
                .tipoArchivo(archivo.getContentType() != null ? archivo.getContentType() : "application/octet-stream")
                .tamanoBytes(archivo.getSize())
                .fechaSubida(LocalDateTime.now())
                .build();

        return toDTO(documentoRepository.save(doc));
    }

    public void delete(UUID idHistoria, UUID idDocumento) {
        historiaClinicaService.findOrThrow(idHistoria);

        DocumentoClinico doc = documentoRepository.findById(idDocumento)
                .orElseThrow(() -> new NotFoundException("Documento no encontrado con id: " + idDocumento));

        if (!doc.getHistoriaClinica().getId().equals(idHistoria)) {
            throw new BadRequestException("El documento no pertenece a la historia clínica indicada");
        }

        Path rutaCompleta = Paths.get(directorioBase, idHistoria.toString(),
                Paths.get(doc.getRutaArchivo()).getFileName().toString());
        try {
            Files.deleteIfExists(rutaCompleta);
        } catch (IOException e) {
            // Log but don't fail — DB record is removed regardless
        }

        documentoRepository.delete(doc);
    }

    private DocumentoClinicoDTO toDTO(DocumentoClinico d) {
        return DocumentoClinicoDTO.builder()
                .id(d.getId())
                .idHistoria(d.getHistoriaClinica().getId())
                .nombreArchivo(d.getNombreArchivo())
                .rutaArchivo(d.getRutaArchivo())
                .tipoArchivo(d.getTipoArchivo())
                .tamanoBytes(d.getTamanoBytes())
                .fechaSubida(d.getFechaSubida())
                .build();
    }
}

