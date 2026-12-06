package com.changaya.changaya_backend.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DetalleChangaDTO {

    private Long idChanga;
    private String titulo;
    private String descripcion;
    private Long idRubro; // Descripción detallada de la changa
    private String rubro;
    private String ubicacion;
    private BigDecimal presupuesto;
    private String tipoChanga;
    private Long idUsuario;
    private String nombreUsuario;
    private String fotoClienteUrl;
    private String distancia;
    private String estado;
    private LocalDateTime fechaPublicacion;
    private Long idChat;

    public DetalleChangaDTO(Long idChanga, String titulo, String descripcion, Long idRubro, String rubro, String ubicacion,
            BigDecimal presupuesto, String tipoChanga, Long idUsuario, String nombreUsuario, String fotoClienteUrl,
            String distancia, String estado, LocalDateTime fechaPublicacion, Long idChat) {
        this.idChanga = idChanga;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.idRubro = idRubro;
        this.rubro = rubro;
        this.ubicacion = ubicacion;
        this.presupuesto = presupuesto;
        this.tipoChanga = tipoChanga;
        this.idUsuario = idUsuario;            
        this.nombreUsuario = nombreUsuario;
        this.fotoClienteUrl = fotoClienteUrl;
        this.distancia = distancia;
        this.estado = estado;
        this.fechaPublicacion = fechaPublicacion;
        this.idChat = idChat; 
    }

    public Long getIdChanga() {
        return idChanga;
    }

    public void setIdChanga(Long idChanga) {
        this.idChanga = idChanga;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getIdRubro() {
        return idRubro;
    }

    public void setIdRubro(Long idRubro) {
        this.idRubro = idRubro;
    }

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public BigDecimal getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(BigDecimal presupuesto) {
        this.presupuesto = presupuesto;
    }

    public String getTipoChanga() {
        return tipoChanga;
    }

    public void setTipoChanga(String tipoChanga) {
        this.tipoChanga = tipoChanga;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getFotoClienteUrl() {
        return fotoClienteUrl;
    }

    public void setFotoClienteUrl(String fotoClienteUrl) {
        this.fotoClienteUrl = fotoClienteUrl;
    }

    public String getDistancia() {
        return distancia;
    }

    public void setDistancia(String distancia) {
        this.distancia = distancia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Long getIdChat() {
        return idChat;
    }

    public void setIdChat(Long idChat) {
        this.idChat = idChat;
    }

    // ---------- Finalización (RF35) ----------
    // Datos para el panel de changa en curso: quién la está haciendo y, si el
    // changuero ya la dio por terminada, la evidencia que mandó.

    private Long idChangueroAsignado;
    private String nombreChangueroAsignado;
    private String fotoChangueroAsignadoUrl;
    private String urlEvidencia;
    private String comentarioFinalizacion;
    private LocalDateTime fechaSolicitudFinalizacion;
    // RF55: si el cliente no responde antes de esta fecha, se confirma sola.
    private LocalDateTime fechaLimiteConfirmacion;
    private boolean finalizadaAutomaticamente;

    public LocalDateTime getFechaLimiteConfirmacion() {
        return fechaLimiteConfirmacion;
    }

    public void setFechaLimiteConfirmacion(LocalDateTime fechaLimiteConfirmacion) {
        this.fechaLimiteConfirmacion = fechaLimiteConfirmacion;
    }

    public boolean isFinalizadaAutomaticamente() {
        return finalizadaAutomaticamente;
    }

    public void setFinalizadaAutomaticamente(boolean finalizadaAutomaticamente) {
        this.finalizadaAutomaticamente = finalizadaAutomaticamente;
    }

    public Long getIdChangueroAsignado() {
        return idChangueroAsignado;
    }

    public void setIdChangueroAsignado(Long idChangueroAsignado) {
        this.idChangueroAsignado = idChangueroAsignado;
    }

    public String getNombreChangueroAsignado() {
        return nombreChangueroAsignado;
    }

    public void setNombreChangueroAsignado(String nombreChangueroAsignado) {
        this.nombreChangueroAsignado = nombreChangueroAsignado;
    }

    public String getFotoChangueroAsignadoUrl() {
        return fotoChangueroAsignadoUrl;
    }

    public void setFotoChangueroAsignadoUrl(String fotoChangueroAsignadoUrl) {
        this.fotoChangueroAsignadoUrl = fotoChangueroAsignadoUrl;
    }

    public String getUrlEvidencia() {
        return urlEvidencia;
    }

    public void setUrlEvidencia(String urlEvidencia) {
        this.urlEvidencia = urlEvidencia;
    }

    public String getComentarioFinalizacion() {
        return comentarioFinalizacion;
    }

    public void setComentarioFinalizacion(String comentarioFinalizacion) {
        this.comentarioFinalizacion = comentarioFinalizacion;
    }

    public LocalDateTime getFechaSolicitudFinalizacion() {
        return fechaSolicitudFinalizacion;
    }

    public void setFechaSolicitudFinalizacion(LocalDateTime fechaSolicitudFinalizacion) {
        this.fechaSolicitudFinalizacion = fechaSolicitudFinalizacion;
    }
    // RF28: exacta solo para el cliente y el changuero asignado; para el resto,
    // aproximada (ubicacionExacta = false).
    private Double latitud;
    private Double longitud;
    private boolean ubicacionExacta;
    private Double distanciaKm;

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

    public boolean isUbicacionExacta() {
        return ubicacionExacta;
    }

    public void setUbicacionExacta(boolean ubicacionExacta) {
        this.ubicacionExacta = ubicacionExacta;
    }

    public Double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(Double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

}
