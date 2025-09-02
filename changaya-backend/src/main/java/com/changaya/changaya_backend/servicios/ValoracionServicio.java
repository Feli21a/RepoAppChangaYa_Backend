package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.modelos.Valoracion;
import com.changaya.changaya_backend.repositorios.ValoracionRepositorio;

@Service
public class ValoracionServicio {

    private final ValoracionRepositorio valoracionRepositorio;

    @Autowired
    public ValoracionServicio(ValoracionRepositorio valoracionRepositorio) {
        this.valoracionRepositorio = valoracionRepositorio;
    }

    public Valoracion registrarValoracion(Valoracion valoracion) {
        if (valoracion.getEmisor().getIdUsuario().equals(valoracion.getReceptor().getIdUsuario())) {
            throw new IllegalArgumentException("Un usuario no puede valorarse a sí mismo");
        }

        valoracion.setFechaValoracion(LocalDateTime.now());

        return valoracionRepositorio.save(valoracion);
    }

    public List<Valoracion> obtenerValoracionesDeUsuario(Long idUsuario) {
        return valoracionRepositorio.findByReceptorIdUsuario(idUsuario);
    }

    // 👇 Aquí el método para calcular el promedio
    public Double calcularPromedio(Long idUsuario) {
        return valoracionRepositorio.calcularPromedioPorUsuario(idUsuario);
    }
}
