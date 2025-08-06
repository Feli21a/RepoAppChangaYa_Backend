package com.changaya.changaya_backend.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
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
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioChanguero;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.RolRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioChangueroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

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

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String registrarUsuario(RegistroClienteDTO dto) {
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

        // Buscar rol de CLIENTE (debe existir en la tabla de roles)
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
        usuario.setContrasena(passwordEncoder.encode(dto.getContrasena()));
        usuario.setTerminosAceptados(true);
        usuario.setRol(rolCliente);

        usuarioRepositorio.save(usuario);

        // Generar JWT para login automático
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", usuario.getIdUsuario());
        claims.put("nombreUsuario", usuario.getNombreUsuario());
        claims.put("email", usuario.getEmail());
        claims.put("rol", usuario.getRol().getNombre());

        return jwtServicio.generarToken(usuario.getEmail(), claims);
    }

    public String registrarChanguero(RegistroChangueroDTO dto) {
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

            LocalDate fechaNacimiento = LocalDate.parse(dto.getFechaNacimiento(), DateTimeFormatter.ofPattern("d/M/yyyy"));
            Rol rolChanguero = rolRepositorio.findByNombreIgnoreCase("CHANGUERO")
                    .orElseThrow(() -> new RuntimeException("Rol CHANGUERO no encontrado"));

            UsuarioChanguero changuero = new UsuarioChanguero();
// seteo de todos los atributos heredados (como si fuera Usuario)
            changuero.setCedula(dto.getCedula());
            changuero.setNombre(dto.getNombre());
            changuero.setApellido(dto.getApellido());
            changuero.setGenero(dto.getGenero());
            changuero.setFechaNacimiento(fechaNacimiento);
            changuero.setTelefono(dto.getTelefono());
            changuero.setPais(dto.getPais());
            changuero.setEmail(dto.getEmail());
            changuero.setNombreUsuario(dto.getNombreUsuario());
            changuero.setContrasena(passwordEncoder.encode(dto.getContrasena()));
            changuero.setTerminosAceptados(true);
            changuero.setRol(rolChanguero);
            changuero.setChangasRealizadas(0);
            

// campo propio
            changuero.setRubros((dto.getRubros() != null && !dto.getRubros().isEmpty())
                    ? String.join(",", dto.getRubros())
                    : "");

// Guardamos directamente como changuero (Hibernate maneja ambas tablas)
            usuarioChangueroRepositorio.save(changuero);
            usuarioChangueroRepositorio.flush(); // Fuerza a que Hibernate asigne el ID al changuero

            PerfilPublico perfil = new PerfilPublico();
            perfil.setUsuario(changuero);
            perfil.setDescripcion("Hola mi nombre es " + changuero.getNombre());
            perfil.setPromedioValoracion(BigDecimal.ZERO);
            perfil.setRubros((dto.getRubros() != null && !dto.getRubros().isEmpty())
                    ? String.join(",", dto.getRubros())
                    : "");

            perfilPublicoRepositorio.save(perfil);

            // se vincula con el usuario, pero no afecta id_usuario
            usuarioChangueroRepositorio.save(changuero);
            // ahora debería persistir bien

            // Generar JWT para login automático
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", changuero.getIdUsuario());
            claims.put("nombreUsuario", changuero.getNombreUsuario());
            claims.put("email", changuero.getEmail());
            claims.put("rol", changuero.getRol().getNombre());

// generar token
            return jwtServicio.generarToken(changuero.getEmail(), claims);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error en registro de changuero: " + e.getMessage());
        }
    }

}
