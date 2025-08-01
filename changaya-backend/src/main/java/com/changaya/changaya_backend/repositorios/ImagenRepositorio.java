package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.modelos.Imagen;

public interface ImagenRepositorio extends JpaRepository<Imagen, Long> {

    List<Imagen> findByUsuarioIdUsuarioAndTipo(Long idUsuario, TipoImagen tipo);

}
