package com.example.demo.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/archivos")
@CrossOrigin(origins = "*")
public class ArchivoController {

    // Formatos de imagen permitidos.
    private static final Set<String> EXTENSIONES_PERMITIDAS =
            Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final Path carpetaImagenes;

    public ArchivoController(
            @Value("${app.upload-dir:uploads}") String carpeta)
            throws IOException {

        this.carpetaImagenes = Paths.get(carpeta)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(this.carpetaImagenes);
    }

    // Subir una imagen y devolver su URL pública.
    @PostMapping("/imagen")
    public ResponseEntity<Map<String, String>> subirImagen(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debes seleccionar una imagen.");
        }

        String tipo = archivo.getContentType();

        if (tipo == null || !tipo.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "El archivo seleccionado no es una imagen.");
        }

        String nombreOriginal = StringUtils.cleanPath(
                archivo.getOriginalFilename() == null
                        ? ""
                        : archivo.getOriginalFilename());

        int punto = nombreOriginal.lastIndexOf('.');

        String extension = punto >= 0
                ? nombreOriginal.substring(punto + 1).toLowerCase()
                : "";

        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Formato no permitido. Usa JPG, PNG, GIF o WEBP.");
        }

        // Nombre único para que dos imágenes iguales no se pisen.
        String nombreNuevo = UUID.randomUUID() + "." + extension;

        Path destino = carpetaImagenes
                .resolve(nombreNuevo)
                .normalize();

        try (InputStream entrada = archivo.getInputStream()) {
            Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
        }

        // Ejemplo: http://localhost:8080/uploads/3f2a-....jpg
        String url = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/uploads/")
                .path(nombreNuevo)
                .toUriString();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("url", url));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationError(
            IllegalArgumentException error) {

        return ResponseEntity.badRequest().body(error.getMessage());
    }
}