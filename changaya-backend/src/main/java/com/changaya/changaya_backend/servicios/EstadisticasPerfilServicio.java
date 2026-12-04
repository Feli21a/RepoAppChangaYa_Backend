package com.changaya.changaya_backend.servicios;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.enums.EstadoChanga;

import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;

/**
 * Datos que se muestran en la cabecera del perfil (propio y público):
 * desde cuándo está en ChangaYa y cuántas changas terminó.
 */
@Service
public class EstadisticasPerfilServicio {

    private static final EstadoChanga FINALIZADA = EstadoChanga.FINALIZADA;

    private final ChangaRepositorio changaRepositorio;

    public EstadisticasPerfilServicio(ChangaRepositorio changaRepositorio) {
        this.changaRepositorio = changaRepositorio;
    }

    /** Fecha de registro como "aaaa-mm-dd", o null si no se guardó. */
    public String fechaRegistro(Usuario usuario) {
        return usuario.getFechaRegistro() != null
                ? usuario.getFechaRegistro().toLocalDate().toString()
                : null;
    }

    /**
     * Changas finalizadas: las que hizo, si es changuero (estuvo asignado),
     * o las que contrató, si es cliente (las publicó él).
     */
    public long changasRealizadas(Usuario usuario) {
        String rol = usuario.getRol() != null ? usuario.getRol().getNombre() : null;
        if (rol != null && rol.equalsIgnoreCase("CHANGUERO")) {
            return changaRepositorio.countByChangueroAsignado_IdUsuarioAndEstado(
                    usuario.getIdUsuario(), FINALIZADA);
        }
        return changaRepositorio.countByUsuario_IdUsuarioAndEstado(
                usuario.getIdUsuario(), FINALIZADA);
    }
}
