package com.changaya.changaya_backend.servicios;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ConfiguracionUsuarioDTO;
import com.changaya.changaya_backend.modelos.ConfiguracionUsuario;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ConfiguracionUsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class ConfiguracionUsuarioServicio {

    @Autowired
    private ConfiguracionUsuarioRepositorio configuracionUsuarioRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    // Obtener la configuración actual por idUsuario
    public ConfiguracionUsuarioDTO obtenerConfiguracionPorUsuario(Long idUsuario) {
        Optional<ConfiguracionUsuario> configOpt = configuracionUsuarioRepositorio.findByUsuarioIdUsuario(idUsuario);
        if (configOpt.isPresent()) {
            ConfiguracionUsuario config = configOpt.get();
            return new ConfiguracionUsuarioDTO(
                config.getUsuario().getIdUsuario(),
                config.getNotificacionesEmail(),
                config.getNotificacionesPush(),
                config.getRadioGeolocalizacion()
            );
        } else {
            // Si no existe, devolver DTO con valores por defecto
            return new ConfiguracionUsuarioDTO(
                idUsuario, true, true, 0
            );
        }
    }

    // Actualizar o crear la configuración del usuario
    public ConfiguracionUsuarioDTO actualizarConfiguracion(ConfiguracionUsuarioDTO dto) {
        Optional<Usuario> usuarioOpt = usuarioRepositorio.findById(dto.getIdUsuario());
        if (usuarioOpt.isEmpty()) {
            throw new RuntimeException("No se encontró el usuario con id: " + dto.getIdUsuario());
        }
        Usuario usuario = usuarioOpt.get();

        ConfiguracionUsuario config = configuracionUsuarioRepositorio
                .findByUsuarioIdUsuario(dto.getIdUsuario())
                .orElse(new ConfiguracionUsuario());

        config.setUsuario(usuario);
        config.setNotificacionesEmail(dto.getNotificacionesEmail());
        config.setNotificacionesPush(dto.getNotificacionesPush());
        config.setRadioGeolocalizacion(dto.getRadioGeolocalizacion());

        configuracionUsuarioRepositorio.save(config);

        return dto;
    }
}

