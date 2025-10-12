package com.changaya.changaya_backend.servicios;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.DTOs.UsuarioPerfilDTO;
import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ImagenRepositorio;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

@Service
public class UsuarioServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    @Autowired
    private ImagenRepositorio imagenRepositorio;

    // 🔐 Nuevo: para verificar y hashear contraseñas
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UsuarioRubroRepositorio usuarioRubroRepositorio;

    // =========================
    // PERFIL (tu método existente)
    // =========================
    public UsuarioPerfilDTO obtenerPerfilPorEmail(String email) {
        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Long idUsuario = usuario.getIdUsuario();
        int edad = Period.between(usuario.getFechaNacimiento(), LocalDate.now()).getYears();

        // Descripción automática si está vacía
        String descripcion = usuario.getDescripcionPerfil();
        if (descripcion == null || descripcion.isBlank()) {
            descripcion = "Hola, soy " + usuario.getNombre() + " " + usuario.getApellido() + " y uso ChangaYa";
            usuario.setDescripcionPerfil(descripcion);
            usuarioRepositorio.save(usuario);
        }

        String imagenPerfilUrl = imagenRepositorio
                .findByUsuarioIdUsuarioAndTipo(idUsuario, TipoImagen.PERFIL)
                .stream()
                .findFirst()
                .map(imagen -> imagen.getUrl())
                .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png");

        String tipoCuenta;
        String nombreRol = usuario.getRol().getNombre();
        if (nombreRol != null && nombreRol.equalsIgnoreCase("CHANGUERO")) {
            tipoCuenta = "changuero";
        } else {
            tipoCuenta = "cliente";
        }

        double valoracion = 0.0;

        List<String> rubros = new ArrayList<>();
        if (tipoCuenta.equals("changuero")) {
            rubros = usuarioRubroRepositorio.findByIdUsuario_IdUsuario(idUsuario)
                    .stream()
                    .map(ur -> ur.getRubro().getNombre())
                    .toList();
        }

        List<String> urlsPortafolio = imagenRepositorio
                .findByUsuarioIdUsuarioAndTipo(idUsuario, TipoImagen.PORTFOLIO)
                .stream()
                .map(imagen -> imagen.getUrl())
                .toList();

        return new UsuarioPerfilDTO(
                idUsuario,
                usuario.getEmail(),
                usuario.getNombre() + " " + usuario.getApellido(),
                usuario.getNombreUsuario(),
                edad,
                usuario.getPais(),
                valoracion,
                descripcion,
                imagenPerfilUrl,
                tipoCuenta,
                rubros,
                urlsPortafolio,
                usuario.getVerificado()
        );
    }

    public List<UsuarioListaDTO> obtenerTodos() {
        List<Usuario> usuarios = usuarioRepositorio.findAll();

        return usuarios.stream().map(usuario -> {
            String nombreRol = usuario.getRol().getNombre();
            String tipoCuenta = (nombreRol != null && nombreRol.equalsIgnoreCase("CHANGUERO"))
                    ? "Changuero"
                    : "Cliente";

            String urlFoto = imagenRepositorio
                    .findByUsuarioIdUsuarioAndTipo(usuario.getIdUsuario(), TipoImagen.PERFIL)
                    .stream()
                    .findFirst()
                    .map(imagen -> imagen.getUrl())
                    .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png");

            return new UsuarioListaDTO(
                    usuario.getIdUsuario(),
                    usuario.getNombre() + " " + usuario.getApellido(),
                    usuario.getNombreUsuario(),
                    tipoCuenta,
                    urlFoto
            );
        }).toList();
    }

    // =========================
    // NUEVO: CAMBIO DE CONTRASEÑA
    // =========================
    @Transactional
    public void cambiarContrasena(String email, String contrasenaActual, String contrasenaNueva) {
        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Ajusta getPassword() si tu campo se llama distinto (p. ej. getContrasena()).
        String hashActual = usuario.getContrasena();

        // 1) Verificar que la actual coincida
        boolean coincide = passwordEncoder.matches(contrasenaActual, hashActual);
        if (!coincide) {
            throw new RuntimeException("La contraseña actual no es correcta");
        }

        // 2) Evitar que sea igual a la anterior
        boolean igualALaAnterior = passwordEncoder.matches(contrasenaNueva, hashActual);
        if (igualALaAnterior) {
            throw new RuntimeException("La nueva contraseña no puede ser igual a la actual");
        }

        // 3) Política mínima
        validarPoliticaContrasena(contrasenaNueva);

        // 4) Hashear y guardar
        String nuevoHash = passwordEncoder.encode(contrasenaNueva);
        usuario.setContrasena(nuevoHash);
        usuarioRepositorio.save(usuario);
    }

    // Validación mínima: 8+ chars, mayúscula, minúscula y número
    private void validarPoliticaContrasena(String valor) {
        if (valor == null) {
            throw new RuntimeException("La contraseña no puede ser nula");
        }
        if (valor.length() < 8) {
            throw new RuntimeException("La contraseña debe tener al menos 8 caracteres");
        }
        boolean tieneMayuscula = valor.matches(".*[A-ZÁÉÍÓÚÑ].*");
        boolean tieneMinuscula = valor.matches(".*[a-záéíóúñ].*");
        boolean tieneNumero = valor.matches(".*\\d.*");

        if (!tieneMayuscula || !tieneMinuscula || !tieneNumero) {
            throw new RuntimeException("La contraseña debe incluir mayúscula, minúscula y número");
        }
    }
}
