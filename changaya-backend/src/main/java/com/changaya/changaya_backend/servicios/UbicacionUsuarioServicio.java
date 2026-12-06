package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.utiles.GeoUtil;

import jakarta.transaction.Transactional;

/**
 * RF28: guarda la última ubicación conocida del usuario. La app la manda sola
 * al abrirse (si el usuario dio permiso de GPS). La usan Explorar (distancias)
 * y RF38 de Juan (changueros dentro del radio). Ver GeoUtil.
 */
@Service
public class UbicacionUsuarioServicio {

    private final UsuarioRepositorio usuarioRepositorio;

    public UbicacionUsuarioServicio(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Transactional
    public void actualizar(Long idUsuario, Double latitud, Double longitud) {
        if (!GeoUtil.valida(latitud, longitud)) {
            throw new ReglaNegocioException("La ubicación no es válida.");
        }
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));
        usuario.setLatitud(latitud);
        usuario.setLongitud(longitud);
        usuario.setUbicacionActualizada(LocalDateTime.now());
        usuarioRepositorio.save(usuario);
    }
}
