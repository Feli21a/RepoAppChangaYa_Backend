package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "configuracion_usuario")
public class ConfiguracionUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_configuracion")
    private Long idConfiguracion;

    @OneToOne
    @JoinColumn(name = "id_usuario", unique = true, nullable = false)
    private Usuario usuario;

    @Column(name = "radio_geolocalizacion")
    private Integer radioGeolocalizacion;

    @Column(name = "notificaciones_email")
    private Boolean notificacionesEmail;

    @Column(name = "notificaciones_push")
    private Boolean notificacionesPush;

    @Column(name = "notificaciones_changueando")
    private Boolean recibirNotificacionesChangueando;

    @Column(name = "notificaciones_offline")
    private Boolean recibirNotificacionesOffline;

    // === Constructor vacío ===
    public ConfiguracionUsuario() {
    }

    // === Constructor completo ===
    public ConfiguracionUsuario(Long id, Usuario usuario, Integer radioGeolocalizacion,
            Boolean notificacionesEmail, Boolean notificacionesPush, Boolean recibirNotificacionesChangueando, Boolean recibirNotificacionesOffline) {
        this.idConfiguracion = id;
        this.usuario = usuario;
        this.radioGeolocalizacion = radioGeolocalizacion;
        this.notificacionesEmail = notificacionesEmail;
        this.notificacionesPush = notificacionesPush;
        this.recibirNotificacionesChangueando = recibirNotificacionesChangueando;
        this.recibirNotificacionesOffline = recibirNotificacionesOffline;
    }

    // === Getters y Setters ===
    public Long getIdConfiguracion() {
        return idConfiguracion;
    }

    public void setIdConfiguracion(Long id) {
        this.idConfiguracion = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Integer getRadioGeolocalizacion() {
        return radioGeolocalizacion;
    }

    public void setRadioGeolocalizacion(Integer radioGeolocalizacion) {
        this.radioGeolocalizacion = radioGeolocalizacion;
    }

    public Boolean getNotificacionesEmail() {
        return notificacionesEmail;
    }

    public void setNotificacionesEmail(Boolean notificacionesEmail) {
        this.notificacionesEmail = notificacionesEmail;
    }

    public Boolean getNotificacionesPush() {
        return notificacionesPush;
    }

    public void setNotificacionesPush(Boolean notificacionesPush) {
        this.notificacionesPush = notificacionesPush;
    }

    public Boolean getRecibirNotificacionesChangueando() {
        return recibirNotificacionesChangueando;
    }

    public void setRecibirNotificacionesChangueando(Boolean recibirNotificacionesChangueando) {
        this.recibirNotificacionesChangueando = recibirNotificacionesChangueando;
    }

    public Boolean getRecibirNotificacionesOffline() {
        return recibirNotificacionesOffline;
    }

    public void setRecibirNotificacionesOffline(Boolean recibirNotificacionesOffline) {
        this.recibirNotificacionesOffline = recibirNotificacionesOffline;
    }

}
