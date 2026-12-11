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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * RF21: un usuario bloqueó a otro. Un par se guarda una sola vez; para saber
 * si dos usuarios pueden interactuar se mira en los dos sentidos
 * ({@code BloqueoServicio.estaBloqueado}).
 */
@Entity
@Table(name = "bloqueo", uniqueConstraints = @UniqueConstraint(name = "uk_bloqueo_par", columnNames = {
        "id_bloqueador", "id_bloqueado" }))
public class Bloqueo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBloqueo;

    /** Quien bloqueó. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bloqueador", nullable = false)
    private Usuario bloqueador;

    /** A quien bloquearon. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bloqueado", nullable = false)
    private Usuario bloqueado;

    @Column(name = "fecha_bloqueo", nullable = false)
    private LocalDateTime fechaBloqueo = LocalDateTime.now();

    public Bloqueo() {
    }

    public Bloqueo(Usuario bloqueador, Usuario bloqueado) {
        this.bloqueador = bloqueador;
        this.bloqueado = bloqueado;
    }

    public Long getIdBloqueo() {
        return idBloqueo;
    }

    public Usuario getBloqueador() {
        return bloqueador;
    }

    public Usuario getBloqueado() {
        return bloqueado;
    }

    public LocalDateTime getFechaBloqueo() {
        return fechaBloqueo;
    }
}
