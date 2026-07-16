package com.cpshalom.cpshalom.File;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

    @Autowired
    FileRepository fileRepository;
    private final Path rootLocation = Paths.get("src/main/resources/static/image");

    public FileDTO profileDefault() {
        FileModel fileModel = FileModel.builder()
                .name("perfilPreDeter.jpg")
                .type("profile")
                .build();
        FileModel model = fileRepository.save(fileModel);

        return FileDTO.builder()
                .id(model.getId())
                .name(model.getName())
                .type(model.getType())
                .build();
    }

    public FileDTO save(MultipartFile file, String type) throws IOException {
        if (!file.isEmpty()) {
            Path directory = rootLocation.resolve(type);
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
            }

            byte[] bytesImage = file.getBytes();
            Path rutaCompleta = directory.resolve(file.getOriginalFilename());
            Files.write(rutaCompleta, bytesImage);

            FileModel fileModel = FileModel.builder()
                    .name(file.getOriginalFilename())
                    .type(type)
                    .build();
            FileModel model = fileRepository.save(fileModel);

            return FileDTO.builder()
                    .id(model.getId())
                    .name(model.getName())
                    .type(model.getType())
                    .build();
        }
        return null;
    }

    public String getFilePath(UUID id) {
        FileModel fileModel = fileRepository.findById(id).orElseThrow(() -> new RuntimeException("File not found"));
        return "image/" + fileModel.getType() + "/" + fileModel.getName();
    }

    public FileDTO update(UUID id, MultipartFile file, String type) throws IOException {
        FileModel fileModel = fileRepository.findFileById(id);
        if (fileModel == null) {
            throw new IOException("Archivo no encontrado");
        }

        Path oldFilePath = rootLocation.resolve(fileModel.getType()).resolve(fileModel.getName());

        fileModel.setName(file.getOriginalFilename());
        fileModel.setType(type);
        fileRepository.save(fileModel);

        Path directory = rootLocation.resolve(type);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }

        Path newFilePath = directory.resolve(file.getOriginalFilename());
        Files.write(newFilePath, file.getBytes());

        if (!oldFilePath.equals(newFilePath)) {
            Files.deleteIfExists(oldFilePath);
        }

        return FileDTO.builder()
                .id(fileModel.getId())
                .name(fileModel.getName())
                .type(fileModel.getType())
                .build();
    }
}

