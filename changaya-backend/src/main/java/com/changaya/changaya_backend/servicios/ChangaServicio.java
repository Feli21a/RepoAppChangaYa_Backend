package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

/**
 * Servicio que gestiona la creación y operaciones relacionadas a changas.
 */
@Service
public class ChangaServicio {

    private final ChangaRepositorio changaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final RubroRepositorio rubroRepositorio;

    /**
     * Constructor con inyección de dependencias.
     */
    public ChangaServicio(
        ChangaRepositorio changaRepositorio,
        UsuarioRepositorio usuarioRepositorio,
        RubroRepositorio rubroRepositorio
    ) {
        this.changaRepositorio = changaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.rubroRepositorio = rubroRepositorio;
    }

    /**
     * Crea una nueva changa a partir de un DTO de registro.
     *
     * @param dto Objeto con los datos necesarios para registrar una changa.
     * @throws RuntimeException si el usuario o rubro no existen.
     */
    public void crearChangaDesdeDTO(RegistroChangaDTO dto) {
        Usuario usuario = usuarioRepositorio.findById(dto.getIdUsuario())
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Rubro rubro = rubroRepositorio.findById(dto.getIdRubro())
            .orElseThrow(() -> new RuntimeException("Rubro no encontrado"));

        Changa changa = new Changa();
        changa.setUsuario(usuario);
        changa.setRubro(rubro);
        changa.setFechaCreacion(LocalDateTime.now());
        changa.setFechaLimite(dto.getFechaLimite());
        changa.setPresupuesto(dto.getPresupuesto());
        changa.setEstado(dto.getEstado());
        changa.setTipoChanga(dto.getTipoChanga());

        changaRepositorio.save(changa);
    }
}
