package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuariochanguero")
@PrimaryKeyJoinColumn(name = "id_usuario") // comparte la PK con Usuario
public class UsuarioChanguero extends Usuario {

    @Column(name = "rubros")
    private String rubros;

    public UsuarioChanguero() {
    }

    public UsuarioChanguero(Usuario usuarioBase, String rubros) {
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
    }

    public String getRubros() {
        return rubros;
    }

    public void setRubros(String rubros) {
        this.rubros = rubros;
    }
}
