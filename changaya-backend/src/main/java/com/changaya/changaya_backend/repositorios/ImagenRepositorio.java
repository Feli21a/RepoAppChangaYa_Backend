package com.changaya.changaya_backend.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Imagen;

public interface ImagenRepositorio extends JpaRepository<Imagen, Long> {
}
