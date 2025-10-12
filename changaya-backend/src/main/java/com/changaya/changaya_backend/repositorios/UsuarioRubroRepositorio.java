package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.modelos.UsuarioRubroId;

public interface UsuarioRubroRepositorio extends JpaRepository<UsuarioRubro, UsuarioRubroId> {

    List<UsuarioRubro> findByIdUsuario(Usuario usuario);

    List<UsuarioRubro> findByIdUsuario_IdUsuario(Long idUsuario);

    List<UsuarioRubro> findByIdRubro(Rubro rubro);
}
