package com.changaya.changaya_backend.modelos;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario_changuero")
@PrimaryKeyJoinColumn(name = "id_usuario") // comparte la PK con Usuario
public class UsuarioChanguero extends Usuario {

    @Column(name = "rubros")
    private String rubros;

    @Column(name = "changas_realizadas")
    private int changasRealizadas;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Imagen> portfolios;

    public UsuarioChanguero() {
    }

    public UsuarioChanguero(Usuario usuarioBase, String rubros, List<Imagen> portfolios, int changasRealizadas) {
        // Copiar atributos del usuario base a este
        this.setIdUsuario(usuarioBase.getIdUsuario());
        this.setCedula(usuarioBase.getCedula());
        this.setNombre(usuarioBase.getNombre());
        this.setApellido(usuarioBase.getApellido());
        this.setGenero(usuarioBase.getGenero());
        this.setFechaNacimiento(usuarioBase.getFechaNacimiento());
        this.setTelefono(usuarioBase.getTelefono());
        this.setPais(usuarioBase.getPais());
        this.setEmail(usuarioBase.getEmail());
        this.setNombreUsuario(usuarioBase.getNombreUsuario());
        this.setContrasena(usuarioBase.getContrasena());
        this.setTerminosAceptados(usuarioBase.isTerminosAceptados());
        this.setRol(usuarioBase.getRol());

        this.rubros = rubros;
        this.portfolios = portfolios;
        this.changasRealizadas = changasRealizadas;
    }

    public String getRubros() {
        return rubros;
    }

    public void setRubros(String rubros) {
        this.rubros = rubros;
    }

    public List<Imagen> getPortfolios() {
        return portfolios;
    }

    public void setPortfolios(List<Imagen> portfolios) {
        this.portfolios = portfolios;
    }

    public int getChangasRealizadas() {
        return changasRealizadas;
    }

    public void setChangasRealizadas(int changasRealizadas) {
        this.changasRealizadas = changasRealizadas;
    }
}
