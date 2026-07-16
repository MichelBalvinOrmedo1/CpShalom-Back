package com.cpshalom.cpshalom.DocumentoClinico;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cpshalom.cpshalom.ApiResponse.ApiResponse;

@RestController
@RequestMapping("/historias/{idHistoria}/documentos")
public class DocumentoClinicoController {

    @Autowired
    private DocumentoClinicoService documentoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DocumentoClinicoDTO>>> listar(
            @PathVariable UUID idHistoria) {
        return ResponseEntity.ok(ApiResponse.success("Documentos obtenidos",
                documentoService.findByHistoria(idHistoria)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentoClinicoDTO>> subir(
            @PathVariable UUID idHistoria,
            @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(ApiResponse.success("Documento subido correctamente",
                documentoService.upload(idHistoria, archivo)));
    }

    @DeleteMapping("/{idDocumento}")
    public ResponseEntity<ApiResponse<Void>> eliminar(
            @PathVariable UUID idHistoria,
            @PathVariable UUID idDocumento) {
        documentoService.delete(idHistoria, idDocumento);
        return ResponseEntity.ok(ApiResponse.success("Documento eliminado", null));
    }
}

