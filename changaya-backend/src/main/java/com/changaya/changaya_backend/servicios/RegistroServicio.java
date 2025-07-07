package com.changaya.changaya_backend.servicios;

import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioChanguero;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioChangueroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistroServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private RubroRepositorio rubroRepositorio;

    @Autowired
    private UsuarioChangueroRepositorio usuarioChangueroRepositorio;

    @Autowired
    private UsuarioRubroRepositorio usuarioRubroRepositorio;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String registrarUsuario(RegistroClienteDTO dto) {
        if (usuarioRepositorio.existsByEmail(dto.getEmail())) {
            return "Ya existe un usuario con este email.";
        }

        if (usuarioRepositorio.existsByNombreUsuario(dto.getNombreUsuario())) {
            return "El nombre de usuario ya está en uso.";
        }

        if (usuarioRepositorio.existsByCedula(dto.getCedula())) {
            return "Ya existe un usuario con esta cédula.";
        }

        Usuario nuevo = new Usuario();
        nuevo.setCedula(dto.getCedula());
        nuevo.setNombre(dto.getNombre());
        nuevo.setApellido(dto.getApellido());
        nuevo.setGenero(dto.getGenero());
        nuevo.setFechaNacimiento(dto.getFechaNacimiento());
        nuevo.setPais(dto.getPais());
        nuevo.setTelefono(dto.getTelefono());

        nuevo.setNombreUsuario(dto.getNombreUsuario());
        nuevo.setEmail(dto.getEmail());
        nuevo.setContrasena(passwordEncoder.encode(dto.getContrasena()));

        nuevo.setEstadoConexion(false);
        nuevo.setEstadoDisponibilidad("No Disponible");
        nuevo.setVerificado(false);
        nuevo.setEmailConfirmado(false);
        nuevo.setFechaRegistro(LocalDateTime.now());

        usuarioRepositorio.save(nuevo);
        return "Registro exitoso";
    }

    public String registrarChanguero(RegistroChangueroDTO dto) {

        // Validaciones previas
        if (usuarioRepositorio.existsByEmail(dto.getEmail()) ||
                usuarioRepositorio.existsByNombreUsuario(dto.getNombreUsuario()) ||
                usuarioRepositorio.existsByCedula(dto.getCedula())) {
            return "Ya existe un usuario con estos datos.";
        }

        // Crear y guardar el usuario base
        Usuario usuario = new Usuario();
        usuario.setCedula(dto.getCedula());
        usuario.setNombre(dto.getNombre());
        usuario.setApellido(dto.getApellido());
        usuario.setGenero(dto.getGenero());
        usuario.setFechaNacimiento(dto.getFechaNacimiento());
        usuario.setPais(dto.getPais());
        usuario.setTelefono(dto.getTelefono());
        usuario.setNombreUsuario(dto.getNombreUsuario());
        usuario.setEmail(dto.getEmail());
        usuario.setContrasena(passwordEncoder.encode(dto.getContrasena()));
        usuario.setEstadoConexion(false);
        usuario.setEstadoDisponibilidad("Disponible");
        usuario.setVerificado(false);
        usuario.setEmailConfirmado(false);
        usuario.setFechaRegistro(LocalDateTime.now());

        usuarioRepositorio.save(usuario);

        // Crear UsuarioChanguero
        PerfilPublico perfil = new PerfilPublico();
        perfil.setUsuario(usuario);
        perfil.setDescripcion(dto.getDescripcion());
        perfil.setPromedioValoracion(null);
        // Guardar perfil (si usás repositorio de PerfilPublico)
        // perfilPublicoRepositorio.save(perfil);

        UsuarioChanguero changuero = new UsuarioChanguero(perfil);
        usuarioChangueroRepositorio.save(changuero);

        // Asociar rubros seleccionados
        List<Rubro> rubros = rubroRepositorio.findAllById(dto.getRubrosSeleccionados());
        for (Rubro rubro : rubros) {
            UsuarioRubro usuarioRubro = new UsuarioRubro(usuario, rubro);
            usuarioRubroRepositorio.save(usuarioRubro);
        }

        return "Registro de changuero exitoso.";
    }
}
