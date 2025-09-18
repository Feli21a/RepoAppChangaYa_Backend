package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Postulacion;

public interface PostulacionRepositorio extends JpaRepository<Postulacion, Long> {

    List<Postulacion> findByChangaTradicional_IdChangaTradicional(Long idChanga);

    List<Postulacion> findByChangaTradicional_Changa_IdChanga(Long idChanga);

}
