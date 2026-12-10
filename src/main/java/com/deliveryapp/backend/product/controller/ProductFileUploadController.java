package com.deliveryapp.backend.product.controller;

import com.deliveryapp.backend.common.services.ImageService;
import com.deliveryapp.backend.product.service.IProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;


@RequiredArgsConstructor
@RestController
@Slf4j
public class ProductFileUploadController {

    //private final Path uploadDir = Paths.get("uploads");
    private String baseDir = "uploads/";
    private final ImageService imageService;
    private final IProductService productService;

    @PostMapping("/api/v1/products/{id}/imageUpload")
    public ResponseEntity<Void> uploadFile(@RequestParam("file") MultipartFile file, @PathVariable Long id) throws IOException {

        imageService.validarImagen(file);
        String storeProductDir = productService.getProductImagePath(id);
        Path uploadDir = Paths.get(baseDir + storeProductDir );
        Files.createDirectories(uploadDir);
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String newFilename = (extension != null) ? "Image." + extension : "Image";
        Path destination = uploadDir.resolve(newFilename).normalize();

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        String finalPath = "/assets/" + storeProductDir + "/" + newFilename;

        productService.saveProductImagePath(id, finalPath);

        return ResponseEntity.ok().build();
    }




}
