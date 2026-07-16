package com.cpshalom.cpshalom.File;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.cpshalom.cpshalom.ApiResponse.ApiPaths;
import com.cpshalom.cpshalom.ApiResponse.ApiResponse;

@RestController
@RequestMapping(ApiPaths.File.BASE)
public class FileController {

    @Autowired
    private FileService fileService;

    @PostMapping(ApiPaths.File.SAVE)
    public ResponseEntity<ApiResponse<FileDTO>> saveImage(@RequestParam MultipartFile file, @RequestParam String type) {
        try {
            FileDTO fileDTO = fileService.save(file, type);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("imagen guardada correctamente", fileDTO));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("error al guardar la imagen"));
        }
    }

    @PutMapping(ApiPaths.File.UPDATE)
    public ResponseEntity<ApiResponse<FileDTO>> updateImage(@PathVariable UUID id, @RequestParam MultipartFile file,
            @RequestParam String type) {
        try {
            FileDTO fileDTO = fileService.update(id, file, type);
            return ResponseEntity.ok(ApiResponse.success("imagen actualizada correctamente", fileDTO));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("error al actualizar la imagen"));
        }
    }
}

