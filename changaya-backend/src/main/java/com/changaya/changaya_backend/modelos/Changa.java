package com.changaya.changaya_backend.modelos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.changaya.changaya_backend.enums.EstadoChanga;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "changa")
public class Changa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_changa")
    private Long idChanga;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_rubro", nullable = false)
    private Rubro rubro;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_limite", nullable = false)
    private LocalDateTime fechaLimite;

    @Column(name = "fecha_realizacion", nullable = true)
    private LocalDateTime fechaRealizacion; // Obligatoria en Express, opcional en Tradicional

    @ManyToOne
    @JoinColumn(name = "id_changuero_asignado", nullable = true)
    private Usuario changueroAsignado;

    private BigDecimal presupuesto;

    // Se guarda como texto ("EN CURSO", etc.) con EstadoChangaConverter.
    @Column(nullable = false)
    private EstadoChanga estado;

    @Column(name = "tipo_changa", nullable = false)
    private String tipoChanga;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private String ubicacion;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    
    public Long getIdChanga() {
        return idChanga;
    }

    public void setId(Long id) {
        this.idChanga = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Usuario getChangueroAsignado() {
        return changueroAsignado;
    }

    public void setChangueroAsignado(Usuario changueroAsignado) {
        this.changueroAsignado = changueroAsignado;
    }

    public Rubro getRubro() {
        return rubro;
    }

    public void setRubro(Rubro rubro) {
        this.rubro = rubro;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaLimite() {
        return fechaLimite;
    }

    public void setFechaLimite(LocalDateTime fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public LocalDateTime getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(LocalDateTime fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    public BigDecimal getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(BigDecimal presupuesto) {
        this.presupuesto = presupuesto;
    }

    public EstadoChanga getEstado() {
        return estado;
    }

    public void setEstado(EstadoChanga estado) {
        this.estado = estado;
    }

    public String getTipoChanga() {
        return tipoChanga;
    }

    public void setTipoChanga(String tipoChanga) {
        this.tipoChanga = tipoChanga;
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

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    // ---------- Finalización con evidencia (RF35) ----------
    // El changuero la da por terminada con una foto (queda
    // PENDIENTE_CONFIRMACION) y el cliente la confirma (FINALIZADA).

    @ManyToOne
    @JoinColumn(name = "id_imagen_evidencia", nullable = true)
    private Imagen imagenEvidencia;

    @Column(name = "comentario_finalizacion", columnDefinition = "TEXT")
    private String comentarioFinalizacion;

    // Cuándo el changuero pidió la confirmación (RF55 la cierra sola a las 48 h).
    @Column(name = "fecha_solicitud_finalizacion")
    private LocalDateTime fechaSolicitudFinalizacion;

    @Column(name = "fecha_finalizacion")
    private LocalDateTime fechaFinalizacion;

    // RF55: si ya se mandó el recordatorio de "confirmá la changa". Boolean
    // (no boolean) porque las filas viejas quedan con la columna en null.
    @Column(name = "recordatorio_confirmacion_enviado")
    private Boolean recordatorioConfirmacionEnviado;

    // true solo si la confirmó el sistema por vencimiento (RF55), no el cliente.
    @Column(name = "finalizada_automaticamente")
    private Boolean finalizadaAutomaticamente;

    public boolean isRecordatorioConfirmacionEnviado() {
        return Boolean.TRUE.equals(recordatorioConfirmacionEnviado);
    }

    public void setRecordatorioConfirmacionEnviado(boolean enviado) {
        this.recordatorioConfirmacionEnviado = enviado;
    }

    public boolean isFinalizadaAutomaticamente() {
        return Boolean.TRUE.equals(finalizadaAutomaticamente);
    }

    public void setFinalizadaAutomaticamente(boolean automatica) {
        this.finalizadaAutomaticamente = automatica;
    }

    public Imagen getImagenEvidencia() {
        return imagenEvidencia;
    }

    public void setImagenEvidencia(Imagen imagenEvidencia) {
        this.imagenEvidencia = imagenEvidencia;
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

    public LocalDateTime getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    public void setFechaFinalizacion(LocalDateTime fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }
    // RF28: ubicación exacta (null en changas viejas). Antes de tener changuero
    // asignado solo se muestra aproximada (GeoUtil.aproximar).
    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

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

}
