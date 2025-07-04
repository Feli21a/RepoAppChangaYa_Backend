package com.changaya.changaya_backend.modelos;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "suscripcion_ventaja")
@IdClass(SuscripcionVentajaId.class)
public class SuscripcionVentaja {

    @Id
    @ManyToOne
    @JoinColumn(name = "id_suscripcion")
    private Suscripcion idSuscripcion;

    @Id
    @ManyToOne
    @JoinColumn(name = "id_ventaja")
    private Ventaja idVentaja;

    @Column(nullable = false)
    private String valor;

    // === Constructor vacío ===
    public SuscripcionVentaja() {}

    // === Constructor completo ===
    public SuscripcionVentaja(Suscripcion suscripcion, Ventaja ventaja, String valor) {
        this.idSuscripcion = suscripcion;
        this.idVentaja = ventaja;
        this.valor = valor;
    }

    // === Getters y Setters ===
    public Suscripcion getSuscripcion() {
        return idSuscripcion;
    }

    public void setSuscripcion(Suscripcion suscripcion) {
        this.idSuscripcion = suscripcion;
    }

    public Ventaja getVentaja() {
        return idVentaja;
    }

    public void setVentaja(Ventaja ventaja) {
        this.idVentaja = ventaja;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }
}
