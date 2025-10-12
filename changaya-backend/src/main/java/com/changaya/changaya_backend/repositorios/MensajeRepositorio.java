package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Mensaje;

public interface MensajeRepositorio extends JpaRepository<Mensaje, Long> {

    // Traer todos los mensajes de un chat ordenados por fecha
    List<Mensaje> findByChat_IdChatOrderByFechaEnvioAsc(Long idChat);

    // ✅ En lugar de Optional<ConfirmacionChanga>
    List<Mensaje> findByChat_IdChat(Long idChat);
}
