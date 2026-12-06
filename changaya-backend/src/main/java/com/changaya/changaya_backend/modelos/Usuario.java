package com.changaya.changaya_backend.modelos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(nullable = false, unique = true)
    private String cedula;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false)
    private String genero;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false)
    private String pais;

    @Column(name = "nombre_usuario", nullable = false, unique = true)
    private String nombreUsuario;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String contrasena;

    private String telefono;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_imagen_perfil")
    private Imagen imagenPerfil;

    @Column(name = "descripcionPerfil")
    private String descripcionPerfil;

    @Column(name = "estado_conexion")
    private Boolean estadoConexion;

    @Column(name = "estado_disponibilidad")
    private String estadoDisponibilidad;

    private Boolean verificado;

    @Column(name = "ultima_conexion")
    private LocalDateTime ultimaConexion;

    @Column(name = "email_confirmado")
    private Boolean emailConfirmado;

    @Column(name = "terminos_aceptados", nullable = false)
    private Boolean terminosAceptados = false;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @OneToOne(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private ConfiguracionUsuario configuracion;

    @OneToMany(mappedBy = "receptor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Valoracion> valoracionesRecibidas;

    @ManyToOne
    @JoinColumn(name = "id_suscripcion")
    private Suscripcion suscripcion;

    @ManyToOne
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;
    
    public Usuario() {
    }
    
    public Usuario(Long idUsuario, String cedula, String nombre, String apellido, String genero,
            LocalDate fechaNacimiento, String pais, String nombreUsuario, String email, String descripcionPerfil,
            String contrasena, String telefono, Boolean estadoConexion, String estadoDisponibilidad,
            Boolean verificado, LocalDateTime ultimaConexion, Boolean emailConfirmado,
            LocalDateTime fechaRegistro, Suscripcion suscripcion, Imagen imagenPerfil,
            ConfiguracionUsuario configuracion, Rol rol, List<Valoracion> valoracionesRecibidas) {

        this.idUsuario = idUsuario;
        this.cedula = cedula;
        this.nombre = nombre;
        this.apellido = apellido;
        this.genero = genero;
        this.fechaNacimiento = fechaNacimiento;
        this.pais = pais;
        this.nombreUsuario = nombreUsuario;
        this.email = email;
        this.contrasena = contrasena;
        this.telefono = telefono;
        this.descripcionPerfil = descripcionPerfil;
        this.imagenPerfil = imagenPerfil;
        this.estadoConexion = estadoConexion;
        this.estadoDisponibilidad = estadoDisponibilidad;
        this.verificado = verificado;
        this.ultimaConexion = ultimaConexion;
        this.emailConfirmado = emailConfirmado;
        this.fechaRegistro = fechaRegistro;
        this.suscripcion = suscripcion;
        this.rol = rol;
        this.configuracion = configuracion;
        this.valoracionesRecibidas = valoracionesRecibidas;
    }
    
    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getDescripcionPerfil() {
        return descripcionPerfil;
    }

    public void setDescripcionPerfil(String descripcionPerfil) {
        this.descripcionPerfil = descripcionPerfil;
    }

    public Imagen getImagenPerfil() {
        return imagenPerfil;
    }

    public void setImagenPerfil(Imagen imagenPerfil) {
        this.imagenPerfil = imagenPerfil;
    }

    public Boolean getEstadoConexion() {
        return estadoConexion;
    }

    public void setEstadoConexion(Boolean estadoConexion) {
        this.estadoConexion = estadoConexion;
    }

    public String getEstadoDisponibilidad() {
        return estadoDisponibilidad;
    }

    public void setEstadoDisponibilidad(String estadoDisponibilidad) {
        this.estadoDisponibilidad = estadoDisponibilidad;
    }

    public Boolean getVerificado() {
        return verificado;
    }

    public void setVerificado(Boolean verificado) {
        this.verificado = verificado;
    }

    public void setTerminosAceptados(Boolean terminosAceptados) {
        this.terminosAceptados = terminosAceptados;
    }

    public Boolean isTerminosAceptados() {
        return terminosAceptados;
    }

    public LocalDateTime getUltimaConexion() {
        return ultimaConexion;
    }

    public void setUltimaConexion(LocalDateTime ultimaConexion) {
        this.ultimaConexion = ultimaConexion;
    }

    public Boolean getEmailConfirmado() {
        return emailConfirmado;
    }

    public void setEmailConfirmado(Boolean emailConfirmado) {
        this.emailConfirmado = emailConfirmado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Suscripcion getSuscripcion() {
        return suscripcion;
    }

    public void setSuscripcion(Suscripcion suscripcion) {
        this.suscripcion = suscripcion;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public ConfiguracionUsuario getConfiguracion() {
        return configuracion;
    }

    public void setConfiguracion(ConfiguracionUsuario configuracion) {
        this.configuracion = configuracion;
    }

    public List<Valoracion> getValoracionesRecibidas() {
        return valoracionesRecibidas;
    }

    public void setValoracionesRecibidas(List<Valoracion> valoracionesRecibidas) {
        this.valoracionesRecibidas = valoracionesRecibidas;
    }

    // RF28: última ubicación conocida del usuario. La app la manda sola al
    // abrirse (PUT /api/usuarios/ubicacion) si dio permiso de GPS; si no, null.
    // Juan: es la que usa RF38 para ver qué changueros están dentro del radio.
    // Es privada: no la devuelvas en ningún DTO público.
    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @Column(name = "ubicacion_actualizada")
    private LocalDateTime ubicacionActualizada;

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }

    public LocalDateTime getUbicacionActualizada() {
        return ubicacionActualizada;
    }

    public void setUbicacionActualizada(LocalDateTime ubicacionActualizada) {
        this.ubicacionActualizada = ubicacionActualizada;
    }

}
