package com.changaya.changaya_backend.DTOs;

import java.util.List;

public class MensajeLeidoDTO {

    private Long idChat;
    private Long idUsuario;
    private List<Long> idsLeidos;
    
    public MensajeLeidoDTO() {
    }
   
    public MensajeLeidoDTO(Long idChat, Long idUsuario) {
        this.idChat = idChat;
        this.idUsuario = idUsuario;
    }
    
    public MensajeLeidoDTO(Long idChat, Long idUsuario, List<Long> idsLeidos) {
        this.idChat = idChat;
        this.idUsuario = idUsuario;
        this.idsLeidos = idsLeidos;
    }
    
    public Long getIdChat() {
        return idChat;
    }

    public void setIdChat(Long idChat) {
        this.idChat = idChat;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public List<Long> getIdsLeidos() {
        return idsLeidos;
    }

    public void setIdsLeidos(List<Long> idsLeidos) {
        this.idsLeidos = idsLeidos;
    }
}
