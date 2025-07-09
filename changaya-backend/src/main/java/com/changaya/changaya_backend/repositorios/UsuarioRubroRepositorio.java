package com.changaya.changaya_backend.repositorios;

import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.modelos.UsuarioRubroId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRubroRepositorio extends JpaRepository<UsuarioRubro, UsuarioRubroId> {

}
