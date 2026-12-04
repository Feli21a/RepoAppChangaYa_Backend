package com.changaya.changaya_backend.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.Usuario;

public interface ChatRepositorio extends JpaRepository<Chat, Long> {

    // Buscar chat por changa (solo debería haber 1 por changa en curso)
    Optional<Chat> findByChanga(Changa changa);

    // Listar todos los chats de un usuario (como cliente o changuero)
    List<Chat> findByClienteOrChanguero(Usuario cliente, Usuario changuero);

    Optional<Chat> findByClienteAndChanguero(Usuario cliente, Usuario changuero);

    // Una changa puede tener más de un chat si un changuero la canceló (RF13):
    // el suyo queda cerrado como historial y el del nuevo changuero es otro.
    // Se devuelve el activo; si no hay, el más nuevo.
    List<Chat> findByChanga_IdChangaOrderByActivoDescIdChatDesc(Long idChanga);

    default Optional<Chat> findByChanga_IdChanga(Long idChanga) { //necesario aca
        return findByChanga_IdChangaOrderByActivoDescIdChatDesc(idChanga).stream().findFirst();
    }

}
