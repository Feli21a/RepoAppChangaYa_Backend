package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNotificacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_destino", nullable = false)
    private Usuario usuarioDestino;

    private String titulo;
    private String mensaje;
    private String tipo; // TipoNotificacion.name(), ej. "POSTULACION_NUEVA"
    private boolean leida = false;
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // RF26: changa a la que se refiere, para abrirla al tocar la notificación.
    // Columna nueva (ddl-auto): queda en null en las filas viejas.
    @Column(name = "id_changa")
    private Long idChanga;

    // RF26: agrupa avisos repetidos. Mientras haya una notificación sin leer
    // con la misma referencia (ej. "CHAT_CHANGA:12"), se actualiza esa en vez
    // de crear otra: un solo aviso por chat, no uno por mensaje.
    @Column(name = "referencia", length = 60)
    private String referencia;

    public Notificacion() {
    }

    public Notificacion(Usuario usuarioDestino, String titulo, String mensaje, String tipo) {
        this.usuarioDestino = usuarioDestino;
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.tipo = tipo;
    }

    public Long getIdNotificacion() {
        return idNotificacion;
    }

    public void setIdNotificacion(Long idNotificacion) {
        this.idNotificacion = idNotificacion;
    }

    public Usuario getUsuarioDestino() {
        return usuarioDestino;
    }

    public void setUsuarioDestino(Usuario usuarioDestino) {
        this.usuarioDestino = usuarioDestino;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public boolean isLeida() {
        return leida;
    }

    public void setLeida(boolean leida) {
        this.leida = leida;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Long getIdChanga() {
        return idChanga;
    }

    public void setIdChanga(Long idChanga) {
        this.idChanga = idChanga;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

}
