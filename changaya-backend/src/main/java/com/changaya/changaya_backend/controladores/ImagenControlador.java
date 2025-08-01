package com.changaya.changaya_backend.controladores;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.changaya.changaya_backend.modelos.Imagen;
import com.changaya.changaya_backend.servicios.ImagenServicio;

@RestController
@RequestMapping("/api/imagenes")
public class ImagenControlador {

    private final ImagenServicio imagenServicio;

    public ImagenControlador(ImagenServicio imagenServicio) {
        this.imagenServicio = imagenServicio;
    }

    @PostMapping("/perfil/{idUsuario}")
    public ResponseEntity<String> subirImagenPerfil(@PathVariable Long idUsuario,
            @RequestParam("archivo") MultipartFile archivo) {
        try {
            Imagen imagen = imagenServicio.subirImagenPerfil(idUsuario, archivo);
            return ResponseEntity.ok(imagen.getUrl());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error al subir la imagen");
        }
    }
}
