package com.changaya.changaya_backend.servicios;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ConfiguracionUsuarioDTO;
import com.changaya.changaya_backend.modelos.ConfiguracionUsuario;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ConfiguracionUsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ConfiguracionUsuarioServicio {

    @Autowired
    private ConfiguracionUsuarioRepositorio configuracionUsuarioRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Transactional
public ConfiguracionUsuario crearPredeterminadaPara(Usuario usuario) {
    return configuracionUsuarioRepositorio.findByUsuario(usuario)
        .orElseGet(() -> {
            ConfiguracionUsuario cfg = new ConfiguracionUsuario();
            cfg.setUsuario(usuario);

            // Defaults iniciales (puse lo que me parecío, lo podemos cambiar):
            cfg.setNotificacionesEmail(false);
            cfg.setNotificacionesPush(false);
            cfg.setRadioGeolocalizacion(10); // p.ej. 10 km
            cfg.setRecibirNotificacionesChangueando(false);
            cfg.setRecibirNotificacionesOffline(false);

            return configuracionUsuarioRepositorio.save(cfg);
        });
}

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
            // Valores por defecto si no existe
            return new ConfiguracionUsuarioDTO(
                    idUsuario, true, true, 0, true, false
            );
        }
    }

    public ConfiguracionUsuarioDTO actualizarConfiguracion(ConfiguracionUsuarioDTO dto) {
        Usuario usuario = usuarioRepositorio.findById(dto.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("No se encontró el usuario con id: " + dto.getIdUsuario()));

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
