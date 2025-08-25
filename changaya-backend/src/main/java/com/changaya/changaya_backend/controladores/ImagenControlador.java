package com.changaya.changaya_backend.controladores;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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

    // ✅ Perfil (reemplaza la existente si ya hay una)
    @PostMapping("/perfil/{idUsuario}")
    public ResponseEntity<String> subirImagenPerfil(@PathVariable Long idUsuario,
            @RequestParam("archivo") MultipartFile archivo) {
        try {
            Imagen imagen = imagenServicio.subirImagenPerfil(idUsuario, archivo);
            return ResponseEntity.ok(imagen.getUrl());
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error al subir la imagen de perfil");
        }
    }

    // ✅ Portfolio (puede agregar varias)
    @PostMapping("/portfolio/{idUsuario}")
    public ResponseEntity<String> subirImagenPortfolio(@PathVariable Long idUsuario,
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam(name = "descripcion", required = false) String descripcion) {
        try {
            Imagen imagen = imagenServicio.subirImagenPortafolio(idUsuario, archivo, descripcion);
            return ResponseEntity.ok(imagen.getUrl());
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error al subir imagen al portafolio");
        }
    }

    @GetMapping("/portfolio/{idUsuario}")
    public ResponseEntity<List<Imagen>> obtenerPortfolio(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(imagenServicio.obtenerImagenesPortafolio(idUsuario));
    }

    // ✅ Nuevo: obtener url de imagen de perfil
    @GetMapping("/perfil/{idUsuario}")
    public ResponseEntity<String> obtenerImagenPerfil(@PathVariable Long idUsuario) {
        return imagenServicio.obtenerImagenPerfil(idUsuario)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

}
