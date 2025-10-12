package com.changaya.changaya_backend.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.changaya.changaya_backend.modelos.ConfirmacionChanga;

@Repository
public interface ConfirmacionChangaRepositorio extends JpaRepository<ConfirmacionChanga, Long> {

    Optional<ConfirmacionChanga> findByChanga_IdChangaAndCompletadaFalseAndCanceladaFalse(Long idChanga);

    Optional<ConfirmacionChanga> findByChat_IdChat(Long idChat);

    Optional<ConfirmacionChanga> findByChat_IdChatAndCompletadaFalseAndCanceladaFalse(Long idChat);

    Optional<ConfirmacionChanga> findByChanga_IdChanga(Long idChanga);
}
