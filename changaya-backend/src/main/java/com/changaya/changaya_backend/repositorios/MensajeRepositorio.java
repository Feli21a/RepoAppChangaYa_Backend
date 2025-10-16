package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Mensaje;

public interface MensajeRepositorio extends JpaRepository<Mensaje, Long> {

    // 🔹 Traer todos los mensajes de un chat de changa ordenados por fecha
    List<Mensaje> findByChat_IdChatOrderByFechaEnvioAsc(Long idChat);

    // 🔹 Traer todos los mensajes de un chat de postulacion ordenados por fecha
    List<Mensaje> findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(Long idChatPostulacion);

    // 🔹 Si querés usar solo por idChat
    List<Mensaje> findByChat_IdChat(Long idChat);

    // 🔹 Si necesitás todos los mensajes de una postulacion (opcional)
    List<Mensaje> findByChatPostulacion_IdChatPostulacion(Long idChatPostulacion);
}
