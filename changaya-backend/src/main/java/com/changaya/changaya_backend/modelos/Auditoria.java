package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditoria")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long idAuditoria;

    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora;

    @Column(name = "nombre_tabla", nullable = false)
    private String nombreTabla;

    @Column(name = "id_registro_afectado", nullable = false)
    private Long idRegistroAfectado;

    @Column(name = "tipo_operacion", nullable = false)
    private String tipoOperacion;

    @Column(name = "datos_antiguos", columnDefinition = "jsonb")
    private String datosAntiguos;

    @Column(name = "datos_nuevos", columnDefinition = "jsonb")
    private String datosNuevos;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    // === Constructor vacío ===
    public Auditoria() {}

    // === Constructor completo ===
    public Auditoria(LocalDateTime fechaHora, String nombreTabla, Long idRegistroAfectado,
                     String tipoOperacion, String datosAntiguos, String datosNuevos, Usuario usuario) {
        this.fechaHora = fechaHora;
        this.nombreTabla = nombreTabla;
        this.idRegistroAfectado = idRegistroAfectado;
        this.tipoOperacion = tipoOperacion;
        this.datosAntiguos = datosAntiguos;
        this.datosNuevos = datosNuevos;
        this.usuario = usuario;
    }

    // === Getters y Setters ===
    public Long getIdAuditoria() {
        return idAuditoria;
    }

    public void setIdAuditoria(Long idAuditoria) {
        this.idAuditoria = idAuditoria;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getNombreTabla() {
        return nombreTabla;
    }

    public void setNombreTabla(String nombreTabla) {
        this.nombreTabla = nombreTabla;
    }

    public Long getIdRegistroAfectado() {
        return idRegistroAfectado;
    }

    public void setIdRegistroAfectado(Long idRegistroAfectado) {
        this.idRegistroAfectado = idRegistroAfectado;
    }

    public String getTipoOperacion() {
        return tipoOperacion;
    }

    public void setTipoOperacion(String tipoOperacion) {
        this.tipoOperacion = tipoOperacion;
    }

    public String getDatosAntiguos() {
        return datosAntiguos;
    }

    public void setDatosAntiguos(String datosAntiguos) {
        this.datosAntiguos = datosAntiguos;
    }

    public String getDatosNuevos() {
        return datosNuevos;
    }

    public void setDatosNuevos(String datosNuevos) {
        this.datosNuevos = datosNuevos;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
