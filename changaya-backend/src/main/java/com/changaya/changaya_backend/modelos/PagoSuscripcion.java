package com.changaya.changaya_backend.modelos;
import java.math.BigDecimal;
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
@Table(name = "pago_suscripcion")
public class PagoSuscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago_suscripcion")
    private Long idPagoSuscripcion;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_suscripcion", nullable = false)
    private Suscripcion suscripcion;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    @Column(nullable = false)
    private BigDecimal monto;

    @Column(nullable = false)
    private String estado;

    @Column(name = "metodo_pago")
    private String metodoPago;

    // === Constructor vacío ===
    public PagoSuscripcion() {}

    // === Constructor completo ===
    public PagoSuscripcion(Long id, Usuario usuario, Suscripcion suscripcion,
                           LocalDateTime fechaPago, BigDecimal monto,
                           String estado, String metodoPago) {
        this.idPagoSuscripcion = id;
        this.usuario = usuario;
        this.suscripcion = suscripcion;
        this.fechaPago = fechaPago;
        this.monto = monto;
        this.estado = estado;
        this.metodoPago = metodoPago;
    }

    // === Getters y Setters ===
    public Long getIdPagoSuscripcion() { return idPagoSuscripcion; }
    public void setIdPagoSuscripcion(Long id) { this.idPagoSuscripcion = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Suscripcion getSuscripcion() { return suscripcion; }
    public void setSuscripcion(Suscripcion suscripcion) { this.suscripcion = suscripcion; }

    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
}
