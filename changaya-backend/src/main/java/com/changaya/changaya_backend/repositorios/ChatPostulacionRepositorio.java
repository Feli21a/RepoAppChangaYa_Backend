package com.changaya.changaya_backend.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.ChatPostulacion;
import com.changaya.changaya_backend.modelos.Postulacion;

public interface ChatPostulacionRepositorio extends JpaRepository<ChatPostulacion, Long> {
    Optional<ChatPostulacion> findByPostulacion(Postulacion postulacion);
}
