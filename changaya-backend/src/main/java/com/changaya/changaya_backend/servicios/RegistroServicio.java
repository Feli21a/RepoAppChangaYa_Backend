package com.changaya.changaya_backend.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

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
import com.changaya.changaya_backend.validadores.CedulaValidador;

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

    
    public String registrarUsuario(RegistroClienteDTO dto, boolean verificarAhora) {
        
        if (!dto.isTerminosAceptados()) {
            throw new RuntimeException("Debes aceptar los términos y condiciones.");
        }
        dto.setCedula(validarDatosPersonales(dto.getCedula(), dto.getEmail(), dto.getFechaNacimiento()));

        if (usuarioRepositorio.existsByCedula(dto.getCedula())) {
            throw new RuntimeException("La cédula ya está registrada.");
        }
        if (usuarioRepositorio.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El email ya está registrado.");
        }
        if (usuarioRepositorio.existsByNombreUsuario(dto.getNombreUsuario())) {
            throw new RuntimeException("El nombre de usuario ya está en uso.");
        }

        // Parsear fecha de nacimiento (formato DD/MM/AAAA)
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

        //  crear configuración predeterminada
        configuracionUsuarioServicio.crearPredeterminadaPara(usuario);

     
        if (verificarAhora) {            
            tokenVerificacionServicio.eliminarTokensDeUsuario(usuario.getIdUsuario());
            TokenVerificacion token = tokenVerificacionServicio.generarToken(usuario);
            correoServicio.enviarCorreoVerificacion(usuario, token);
        }
       
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", usuario.getIdUsuario());
        claims.put("nombreUsuario", usuario.getNombreUsuario());
        claims.put("email", usuario.getEmail());
        claims.put("rol", usuario.getRol().getNombre());

        return jwtServicio.generarToken(usuario.getEmail(), claims);
    }
    
    public String registrarUsuario(RegistroClienteDTO dto) {
        return registrarUsuario(dto, false);
    }
    
    public String registrarChanguero(RegistroChangueroDTO dto, boolean verificarAhora) {
        try {
            System.out.println("=== Iniciando registro changuero ===");

            // Validaciones
            if (!dto.isTerminosAceptados()) {
                throw new RuntimeException("Debes aceptar los términos y condiciones.");
            }
            dto.setCedula(validarDatosPersonales(dto.getCedula(), dto.getEmail(), dto.getFechaNacimiento()));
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

            
            configuracionUsuarioServicio.crearPredeterminadaPara(changuero);

            PerfilPublico perfil = new PerfilPublico();
            perfil.setUsuario(changuero);
            perfil.setDescripcion("Hola mi nombre es " + changuero.getNombre());
            perfil.setPromedioValoracion(BigDecimal.ZERO);
            perfil.setRubros((dto.getRubros() != null && !dto.getRubros().isEmpty())
                    ? String.join(",", dto.getRubros())
                    : "");
            perfilPublicoRepositorio.save(perfil);
            
            if (verificarAhora) {
                tokenVerificacionServicio.eliminarTokensDeUsuario(changuero.getIdUsuario());
                TokenVerificacion token = tokenVerificacionServicio.generarToken(changuero);
                correoServicio.enviarCorreoVerificacion(changuero, token);
            }
            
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
    
    public String registrarChanguero(RegistroChangueroDTO dto) {
        return registrarChanguero(dto, false);
    }

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Revisa lo mismo que la app antes de registrar, por si alguien llama a la
     * API directo:
     * <ul>
     *   <li>cédula uruguaya válida (dígito verificador);</li>
     *   <li>correo con formato válido;</li>
     *   <li>mayor de 18 años.</li>
     * </ul>
     * Devuelve la cédula solo con números ("1.234.567-2" pasa a "12345672"),
     * así no se registra dos veces la misma cédula escrita de distinta forma.
     */
    static String validarDatosPersonales(String cedula, String email, String fechaNacimiento) {
        if (!CedulaValidador.validarCedulaUruguaya(cedula)) {
            throw new RuntimeException("La cédula no es válida.");
        }
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new RuntimeException("El correo electrónico no es válido.");
        }
        LocalDate nacimiento;
        try {
            nacimiento = LocalDate.parse(fechaNacimiento, DateTimeFormatter.ofPattern("d/M/yyyy"));
        } catch (RuntimeException e) {
            throw new RuntimeException("La fecha de nacimiento no es válida.");
        }
        if (Period.between(nacimiento, LocalDate.now()).getYears() < 18) {
            throw new RuntimeException("Tenés que ser mayor de edad para registrarte.");
        }
        return cedula.replaceAll("[^0-9]", "");
    }
}
