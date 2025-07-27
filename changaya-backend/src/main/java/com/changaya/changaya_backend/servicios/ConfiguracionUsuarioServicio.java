package com.changaya.changaya_backend.servicios;

import com.changaya.changaya_backend.DTOs.ConfiguracionUsuarioDTO;
import com.changaya.changaya_backend.modelos.ConfiguracionUsuario;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ConfiguracionUsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ConfiguracionUsuarioServicio {

    @Autowired
    private ConfiguracionUsuarioRepositorio configuracionUsuarioRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public ConfiguracionUsuarioDTO obtenerConfiguracionPorUsuario(Long idUsuario) {
        Optional<Usuario> usuarioOpt = usuarioRepositorio.findById(idUsuario);
        if (usuarioOpt.isEmpty()) {
            throw new RuntimeException("No existe el usuario con id: " + idUsuario);
        }

        Optional<ConfiguracionUsuario> configOpt = configuracionUsuarioRepositorio.findByUsuarioIdUsuario(idUsuario);
        if (configOpt.isPresent()) {
            ConfiguracionUsuario config = configOpt.get();
            return new ConfiguracionUsuarioDTO(
                    config.getUsuario().getIdUsuario(),
                    config.getNotificacionesEmail(),
                    config.getNotificacionesPush(),
                    config.getRadioGeolocalizacion(),
                    config.getRecibirNotificacionesChangueando(),
                    config.getRecibirNotificacionesOffline()
            );
        } else {
            throw new RuntimeException("No existe configuración para el usuario con id: " + idUsuario);
        }
    }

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
        config.setRecibirNotificacionesChangueando(dto.getRecibirNotificacionesChangueando());
        config.setRecibirNotificacionesOffline(dto.getRecibirNotificacionesOffline());

        configuracionUsuarioRepositorio.save(config);

        return dto;
    }
}




