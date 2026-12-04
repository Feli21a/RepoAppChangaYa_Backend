package com.changaya.changaya_backend.servicios;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.modelos.Imagen;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ImagenRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Service
public class ImagenServicio {

    private final Cloudinary cloudinary;
    private final ImagenRepositorio imagenRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ImagenServicio(Cloudinary cloudinary,
            ImagenRepositorio imagenRepositorio,
            UsuarioRepositorio usuarioRepositorio) {
        this.cloudinary = cloudinary;
        this.imagenRepositorio = imagenRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public Imagen subirImagenPerfil(Long idUsuario, MultipartFile archivo) throws IOException {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    
        if (usuario.getImagenPerfil() != null) {
            Imagen anterior = usuario.getImagenPerfil();
            try {
                String publicId = extraerPublicId(anterior.getUrl());
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            } catch (Exception e) {
                
            }
            usuario.setImagenPerfil(null);
            usuarioRepositorio.save(usuario);
            imagenRepositorio.delete(anterior);
        }

        //subir nueva
        Map<?, ?> resultado = cloudinary.uploader().upload(archivo.getBytes(), ObjectUtils.emptyMap());
        String urlImagen = resultado.get("secure_url").toString();

        Imagen imagen = new Imagen();
        imagen.setUrl(urlImagen);
        imagen.setFechaSubida(LocalDateTime.now());
        imagen.setUsuario(usuario);
        imagen.setTipo(TipoImagen.PERFIL);

        imagenRepositorio.save(imagen);
        usuario.setImagenPerfil(imagen);
        usuarioRepositorio.save(usuario);

        return imagen;
    }

    public Imagen subirImagenPortafolio(Long idUsuario, MultipartFile archivo, String descripcion) throws IOException {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        //Verificación de tipo de usuario
        if (!usuario.getRol().getNombre().equalsIgnoreCase("CHANGUERO")) {
            throw new RuntimeException("Solo los usuarios changueros pueden subir imágenes al portafolio.");
        }

        Map<?, ?> resultado = cloudinary.uploader().upload(archivo.getBytes(), ObjectUtils.emptyMap());
        String urlImagen = resultado.get("secure_url").toString();

        Imagen imagen = new Imagen();
        imagen.setUrl(urlImagen);
        imagen.setDescripcion(descripcion);
        imagen.setFechaSubida(LocalDateTime.now());
        imagen.setUsuario(usuario);
        imagen.setTipo(TipoImagen.PORTFOLIO);

        return imagenRepositorio.save(imagen);
    }

    public List<Imagen> obtenerImagenesPortafolio(Long idUsuario) {
        return imagenRepositorio.findByUsuarioIdUsuarioAndTipo(idUsuario, TipoImagen.PORTFOLIO);
    }

    public Optional<String> obtenerImagenPerfil(Long idUsuario) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getImagenPerfil() != null) {
            return Optional.of(usuario.getImagenPerfil().getUrl());
        }
        return Optional.empty();
    }

    /**
     * Evidencia de que una changa se terminó (RF35): la sube el changuero
     * asignado. Queda a su nombre, con tipo EVIDENCIA.
     */
    public Imagen subirImagenEvidencia(Usuario changuero, MultipartFile archivo, String descripcion)
            throws IOException {
        Map<?, ?> resultado = cloudinary.uploader().upload(archivo.getBytes(), ObjectUtils.emptyMap());

        Imagen imagen = new Imagen();
        imagen.setUrl(resultado.get("secure_url").toString());
        imagen.setDescripcion(descripcion);
        imagen.setFechaSubida(LocalDateTime.now());
        imagen.setUsuario(changuero);
        imagen.setTipo(TipoImagen.EVIDENCIA);

        return imagenRepositorio.save(imagen);
    }

    //Extraer el publicId desde la URL
    private String extraerPublicId(String url) {
        try {
            String[] partes = url.split("/");
            String nombreConExtension = partes[partes.length - 1];
            return nombreConExtension.split("\\.")[0];
        } catch (Exception e) {
            
            return "";
        }
    }

}
