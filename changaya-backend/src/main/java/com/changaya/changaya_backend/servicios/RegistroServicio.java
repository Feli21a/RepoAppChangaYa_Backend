package com.changaya.changaya_backend.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Rol;
import com.changaya.changaya_backend.modelos.TokenVerificacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioChanguero;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.RolRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioChangueroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

@Service
public class RegistroServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private RolRepositorio rolRepositorio;

    @Autowired
    private JWTServicio jwtServicio;

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    @Autowired
    private UsuarioChangueroRepositorio usuarioChangueroRepositorio;

    // 👇 Añadidos para verificación opcional
    @Autowired
    private TokenVerificacionServicio tokenVerificacionServicio;

    @Autowired
    private CorreoServicio correoServicio;

    @Autowired
    private ConfiguracionUsuarioServicio configuracionUsuarioServicio; // NUEVO: para crear configuración por defecto

    @Autowired
    private UsuarioRubroRepositorio usuarioRubroRepositorio;

    @Autowired
    private RubroRepositorio rubroRepositorio;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ======================= CLIENTE =======================
    // NUEVO: sobrecarga con verificarAhora
    public String registrarUsuario(RegistroClienteDTO dto, boolean verificarAhora) {
        // Validar términos aceptados
        if (!dto.isTerminosAceptados()) {
            throw new RuntimeException("Debes aceptar los términos y condiciones.");
        }

        // Verificar duplicados
        if (usuarioRepositorio.existsByCedula(dto.getCedula())) {
            throw new RuntimeException("La cédula ya está registrada.");
        }
        if (usuarioRepositorio.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El email ya está registrado.");
        }
        if (usuarioRepositorio.existsByNombreUsuario(dto.getNombreUsuario())) {
            throw new RuntimeException("El nombre de usuario ya está en uso.");
        }

        // Parsear fecha de nacimiento (formato DD/MM/YYYY)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
        LocalDate fechaNacimiento = LocalDate.parse(dto.getFechaNacimiento(), formatter);

        // Buscar rol de CLIENTE
        Rol rolCliente = rolRepositorio.findByNombreIgnoreCase("CLIENTE")
                .orElseThrow(() -> new RuntimeException("Rol CLIENTE no encontrado"));

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setCedula(dto.getCedula());
        usuario.setNombre(dto.getNombre());
        usuario.setApellido(dto.getApellido());
        usuario.setGenero(dto.getGenero());
        usuario.setFechaNacimiento(fechaNacimiento);
        usuario.setTelefono(dto.getTelefono());
        usuario.setPais(dto.getPais());
        usuario.setEmail(dto.getEmail());
        usuario.setNombreUsuario(dto.getNombreUsuario());
        usuario.setFechaRegistro(LocalDateTime.now()); // Solo fecha
        usuario.setVerificado(false); // Por defecto, no verificado
        usuario.setEmailConfirmado(false);
        usuario.setContrasena(passwordEncoder.encode(dto.getContrasena()));
        usuario.setTerminosAceptados(true);
        usuario.setRol(rolCliente);

        usuarioRepositorio.save(usuario);

        // 👇 NUEVO: crear configuración predeterminada
        configuracionUsuarioServicio.crearPredeterminadaPara(usuario);

        // 🔐 Envío opcional de verificación (según el modal del front)
        if (verificarAhora) {
            // (Opcional) higiene: eliminar tokens previos
            tokenVerificacionServicio.eliminarTokensDeUsuario(usuario.getIdUsuario());
            TokenVerificacion token = tokenVerificacionServicio.generarToken(usuario);
            correoServicio.enviarCorreoVerificacion(usuario, token);
        }

        // Generar JWT para login automático
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", usuario.getIdUsuario());
        claims.put("nombreUsuario", usuario.getNombreUsuario());
        claims.put("email", usuario.getEmail());
        claims.put("rol", usuario.getRol().getNombre());

        return jwtServicio.generarToken(usuario.getEmail(), claims);
    }

    // Mantener compatibilidad: si no te pasan el flag, asume false
    public String registrarUsuario(RegistroClienteDTO dto) {
        return registrarUsuario(dto, false);
    }

    // ======================= CHANGUERO =======================
    // NUEVO: sobrecarga con verificarAhora
    public String registrarChanguero(RegistroChangueroDTO dto, boolean verificarAhora) {
        try {
            System.out.println("=== Iniciando registro changuero ===");

            // Validaciones
            if (!dto.isTerminosAceptados()) {
                throw new RuntimeException("Debes aceptar los términos y condiciones.");
            }
            if (usuarioRepositorio.existsByCedula(dto.getCedula())) {
                throw new RuntimeException("La cédula ya está registrada.");
            }
            if (usuarioRepositorio.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("El email ya está registrado.");
            }
            if (usuarioRepositorio.existsByNombreUsuario(dto.getNombreUsuario())) {
                throw new RuntimeException("El nombre de usuario ya está en uso.");
            }

            LocalDate fechaNacimiento = LocalDate.parse(dto.getFechaNacimiento(),
                    DateTimeFormatter.ofPattern("d/M/yyyy"));
            Rol rolChanguero = rolRepositorio.findByNombreIgnoreCase("CHANGUERO")
                    .orElseThrow(() -> new RuntimeException("Rol CHANGUERO no encontrado"));

            UsuarioChanguero changuero = new UsuarioChanguero();
            changuero.setCedula(dto.getCedula());
            changuero.setNombre(dto.getNombre());
            changuero.setApellido(dto.getApellido());
            changuero.setGenero(dto.getGenero());
            changuero.setFechaNacimiento(fechaNacimiento);
            changuero.setTelefono(dto.getTelefono());
            changuero.setPais(dto.getPais());
            changuero.setEmail(dto.getEmail());
            changuero.setNombreUsuario(dto.getNombreUsuario());
            changuero.setFechaRegistro(LocalDateTime.now());
            changuero.setVerificado(false); // Por defecto, no verificado
            changuero.setEmailConfirmado(false);
            changuero.setContrasena(passwordEncoder.encode(dto.getContrasena()));
            changuero.setTerminosAceptados(true);
            changuero.setRol(rolChanguero);
            changuero.setChangasRealizadas(0);

            usuarioChangueroRepositorio.save(changuero);
            usuarioChangueroRepositorio.flush(); // asegura ID asignado antes de asociar rubros

            if (dto.getRubros() != null && !dto.getRubros().isEmpty()) {
                for (String rubroNombre : dto.getRubros()) {
                    rubroRepositorio.findByNombreIgnoreCase(rubroNombre.trim())
                            .ifPresent(rubro -> {
                                UsuarioRubro usuarioRubro = new UsuarioRubro(changuero, rubro);
                                usuarioRubroRepositorio.save(usuarioRubro);
                            });
                }
            }

            // 👇 NUEVO: crear configuración predeterminada
            configuracionUsuarioServicio.crearPredeterminadaPara(changuero);

            PerfilPublico perfil = new PerfilPublico();
            perfil.setUsuario(changuero);
            perfil.setDescripcion("Hola mi nombre es " + changuero.getNombre());
            perfil.setPromedioValoracion(BigDecimal.ZERO);
            perfil.setRubros((dto.getRubros() != null && !dto.getRubros().isEmpty())
                    ? String.join(",", dto.getRubros())
                    : "");
            perfilPublicoRepositorio.save(perfil);

            // 🔐 Envío opcional de verificación (según el modal del front)
            if (verificarAhora) {
                tokenVerificacionServicio.eliminarTokensDeUsuario(changuero.getIdUsuario());
                TokenVerificacion token = tokenVerificacionServicio.generarToken(changuero);
                correoServicio.enviarCorreoVerificacion(changuero, token);
            }

            // JWT
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", changuero.getIdUsuario());
            claims.put("nombreUsuario", changuero.getNombreUsuario());
            claims.put("email", changuero.getEmail());
            claims.put("rol", changuero.getRol().getNombre());

            return jwtServicio.generarToken(changuero.getEmail(), claims);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error en registro de changuero: " + e.getMessage());
        }
    }

    // Mantener compatibilidad: si no te pasan el flag, asume false
    public String registrarChanguero(RegistroChangueroDTO dto) {
        return registrarChanguero(dto, false);
    }
}
