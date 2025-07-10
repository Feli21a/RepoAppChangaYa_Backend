package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.TokenVerificacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioChanguero;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioChangueroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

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

    @Autowired
    private TokenVerificacionServicio tokenVerificacionServicio;

    @Autowired
    private CorreoServicio correoServicio;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final String URL_VERIFICACION = "http://localhost:8080/api/verificar?token=";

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

        // Crear token y enviar correo
        TokenVerificacion token = tokenVerificacionServicio.generarToken(nuevo);
        String enlace = URL_VERIFICACION + token.getToken();

        correoServicio.enviarCorreo(
                nuevo.getEmail(),
                "Verificación de cuenta",
                "Hola " + nuevo.getNombreUsuario() + ",\n\n" +
                        "Gracias por registrarte en ChangaYa. Por favor verificá tu cuenta haciendo clic en el siguiente enlace:\n\n"
                        +
                        enlace + "\n\nEste enlace es válido por 24 horas.");

        return "Registro exitoso. Por favor verificá tu correo.";
    }

    public String registrarChanguero(RegistroChangueroDTO dto) {
        if (usuarioRepositorio.existsByEmail(dto.getEmail()) ||
                usuarioRepositorio.existsByNombreUsuario(dto.getNombreUsuario()) ||
                usuarioRepositorio.existsByCedula(dto.getCedula())) {
            return "Ya existe un usuario con estos datos.";
        }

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

        PerfilPublico perfil = new PerfilPublico();
        perfil.setUsuario(usuario);
        perfil.setDescripcion(dto.getDescripcion());
        perfil.setPromedioValoracion(null);

        UsuarioChanguero changuero = new UsuarioChanguero(perfil);
        usuarioChangueroRepositorio.save(changuero);

        List<Rubro> rubros = rubroRepositorio.findAllById(dto.getRubrosSeleccionados());
        for (Rubro rubro : rubros) {
            UsuarioRubro usuarioRubro = new UsuarioRubro(usuario, rubro);
            usuarioRubroRepositorio.save(usuarioRubro);
        }

        // Crear token y enviar correo
        TokenVerificacion token = tokenVerificacionServicio.generarToken(usuario);
        String enlace = URL_VERIFICACION + token.getToken();

        correoServicio.enviarCorreo(
                usuario.getEmail(),
                "Verificación de cuenta",
                "Hola " + usuario.getNombreUsuario() + ",\n\n" +
                        "Gracias por registrarte en ChangaYa. Por favor verificá tu cuenta haciendo clic en el siguiente enlace:\n\n"
                        +
                        enlace + "\n\nEste enlace es válido por 24 horas.");

        return "Registro de changuero exitoso. Por favor verificá tu correo.";
    }

}