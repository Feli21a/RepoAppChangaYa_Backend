package com.changaya.changaya_backend.DTOs;

public class ValoracionPendienteDTO {

    private Long idChanga;
    private String tituloChanga;
    private Long idUsuarioAValorar;
    private String nombreUsuario;
    private String fotoPerfil;

    public ValoracionPendienteDTO(Long idChanga, String tituloChanga, Long idUsuarioAValorar, String nombreUsuario, String fotoPerfil) {
        this.idChanga = idChanga;
        this.tituloChanga = tituloChanga;
        this.idUsuarioAValorar = idUsuarioAValorar;
        this.nombreUsuario = nombreUsuario;
        this.fotoPerfil = fotoPerfil;
    }

    public Long getIdChanga() {
        return idChanga;
    }

    public String getTituloChanga() {
        return tituloChanga;
    }

    public Long getIdUsuarioAValorar() {
        return idUsuarioAValorar;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getFotoPerfil() {
        return fotoPerfil;
    }
}
