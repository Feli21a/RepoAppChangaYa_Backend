package com.changaya.changaya_backend.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.Rubro;

public interface RubroRepositorio extends JpaRepository<Rubro, Long> {

    Optional<Rubro> findByNombreIgnoreCase(String nombre);
    // Aquí puedes agregar métodos específicos para Rubro si es necesario

}
