package com.changaya.changaya_backend.DTOs;

public class ConfiguracionUsuarioDTO {
    private Long idUsuario;
    private Boolean notificacionesEmail;
    private Boolean notificacionesPush;
    private Integer radioGeolocalizacion;

    // === Constructores ===
    public ConfiguracionUsuarioDTO() {}

    public ConfiguracionUsuarioDTO(Long idUsuario, Boolean notificacionesEmail, Boolean notificacionesPush, Integer radioGeolocalizacion) {
        this.idUsuario = idUsuario;
        this.notificacionesEmail = notificacionesEmail;
        this.notificacionesPush = notificacionesPush;
        this.radioGeolocalizacion = radioGeolocalizacion;
    }

    // === Getters y Setters ===
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public Boolean getNotificacionesEmail() { return notificacionesEmail; }
    public void setNotificacionesEmail(Boolean notificacionesEmail) { this.notificacionesEmail = notificacionesEmail; }

    public Boolean getNotificacionesPush() { return notificacionesPush; }
    public void setNotificacionesPush(Boolean notificacionesPush) { this.notificacionesPush = notificacionesPush; }

    public Integer getRadioGeolocalizacion() { return radioGeolocalizacion; }
    public void setRadioGeolocalizacion(Integer radioGeolocalizacion) { this.radioGeolocalizacion = radioGeolocalizacion; }
}