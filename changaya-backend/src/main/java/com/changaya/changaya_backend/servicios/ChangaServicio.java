package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.DTOs.PostulacionDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.ChangaExpress;
import com.changaya.changaya_backend.modelos.ChangaTradicional;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.Imagen;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.repositorios.ChangaExpressRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaTradicionalRepositorio;
import com.changaya.changaya_backend.repositorios.PostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ChangaServicio {

    private final ChangaRepositorio changaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final RubroRepositorio rubroRepositorio;
    private final ChangaTradicionalRepositorio changaTradicionalRepositorio;
    private final ChangaExpressRepositorio changaExpressRepositorio;
    private final PostulacionRepositorio postulacionRepositorio;
    private final UsuarioRubroRepositorio usuarioRubroRepositorio; // 👈 nuevo

    private final ValoracionServicio valoracionServicio;
    private final ChatServicio chatServicio;
    private final ChatPostulacionServicio chatPostulacionServicio; // 👈 nuevo

    public ChangaServicio(
            ChangaRepositorio changaRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            RubroRepositorio rubroRepositorio,
            ChangaTradicionalRepositorio changaTradicionalRepositorio,
            ChangaExpressRepositorio changaExpressRepositorio,
            PostulacionRepositorio postulacionRepositorio,
            ValoracionServicio valoracionServicio,
            ChatServicio chatServicio,
            UsuarioRubroRepositorio usuarioRubroRepositorio,
            ChatPostulacionServicio chatPostulacionServicio // 👈 nuevo
    ) {
        this.changaRepositorio = changaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.rubroRepositorio = rubroRepositorio;
        this.changaTradicionalRepositorio = changaTradicionalRepositorio;
        this.changaExpressRepositorio = changaExpressRepositorio;
        this.postulacionRepositorio = postulacionRepositorio;
        this.valoracionServicio = valoracionServicio;
        this.chatServicio = chatServicio;
        this.usuarioRubroRepositorio = usuarioRubroRepositorio;
        this.chatPostulacionServicio = chatPostulacionServicio;
    }

    @Transactional
    public void crearChangaDesdeDTO(RegistroChangaDTO dto) {
        Usuario usuario = usuarioRepositorio.findById(dto.getIdUsuario())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Rubro rubro = rubroRepositorio.findById(dto.getIdRubro())
                .orElseThrow(() -> new RuntimeException("Rubro no encontrado"));

        LocalDateTime ahora = LocalDateTime.now();

        Changa changa = new Changa();
        changa.setUsuario(usuario);
        changa.setRubro(rubro);
        changa.setFechaCreacion(ahora);
        changa.setFechaLimite(ahora.plusDays(20));
        changa.setFechaRealizacion(dto.getFechaRealizacion());
        changa.setPresupuesto(dto.getPresupuesto());
        changa.setEstado("ACTIVA");
        changa.setTipoChanga(dto.getTipoChanga());
        changa.setTitulo(dto.getTitulo());
        changa.setDescripcion(dto.getDescripcion());
        changa.setUbicacion(dto.getUbicacion());
        changa.setObservaciones(dto.getObservaciones());

        Changa changaGuardada = changaRepositorio.save(changa);

        if ("TRADICIONAL".equalsIgnoreCase(dto.getTipoChanga())) {
            ChangaTradicional ct = new ChangaTradicional();
            ct.setChanga(changaGuardada);
            changaTradicionalRepositorio.save(ct);

        } else if ("EXPRESS".equalsIgnoreCase(dto.getTipoChanga())) {
            if (dto.getFechaRealizacion() == null) {
                throw new RuntimeException("La fecha de realización es obligatoria para una changa EXPRESS");
            }

            ChangaExpress ce = new ChangaExpress();
            ce.setChanga(changaGuardada);
            ce.setFechaRealizacion(dto.getFechaRealizacion()); // ✅ Línea agregada
            changaExpressRepositorio.save(ce);

        } else {
            throw new RuntimeException("Tipo de changa no válido: " + dto.getTipoChanga());
        }
    }

    public List<ChangaResumenDTO> listarChangasParaExploracion(String rubro, String tipo) {
        List<Changa> changasActivas;

        boolean hayRubro = rubro != null && !rubro.isBlank();
        boolean hayTipo = tipo != null && !tipo.isBlank();

        if (hayRubro || hayTipo) {
            // Si no se envía rubro o tipo, se manda vacío para que el "Containing" no filtre
            changasActivas = changaRepositorio
                    .findDistinctByEstadoInAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
                            Arrays.asList("ACTIVA", "EN CURSO"),
                            hayRubro ? rubro : "",
                            hayTipo ? tipo : ""
                    );
        } else {
            // Sin filtros → mostrar ACTIVA + EN CURSO
            changasActivas = changaRepositorio
                    .findDistinctByEstadoInAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
                            Arrays.asList("ACTIVA", "EN CURSO"),
                            "",
                            ""
                    );
        }

        return changasActivas.stream()
                .map(ch -> new ChangaResumenDTO(
                ch.getIdChanga(),
                ch.getTitulo(),
                ch.getDescripcion(),
                ch.getUsuario().getNombreUsuario(),
                ch.getTipoChanga(),
                ch.getRubro().getNombre(),
                ch.getUbicacion(),
                ch.getPresupuesto(),
                ch.getFechaCreacion(),
                ch.getEstado(),
                ch.getUsuario().getIdUsuario()
        ))
                .collect(Collectors.toList());

    }

    public List<ChangaResumenDTO> listarChangasSugeridasPorRubros(Long idUsuario) {
        Usuario changuero = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<UsuarioRubro> asociaciones = usuarioRubroRepositorio.findByIdUsuario(changuero);

        if (asociaciones == null || asociaciones.isEmpty()) {
            return List.of();
        }

        List<String> nombresRubros = asociaciones.stream()
                .map(ur -> ur.getRubro().getNombre())
                .toList();

        List<Changa> changas = changaRepositorio
                .findDistinctByEstadoInAndRubro_NombreInAndUsuario_IdUsuarioNot(
                        List.of("ACTIVA"),
                        nombresRubros,
                        idUsuario
                );

        return changas.stream()
                .map(ch -> new ChangaResumenDTO(
                ch.getIdChanga(),
                ch.getTitulo(),
                ch.getDescripcion(),
                ch.getUsuario().getNombreUsuario(),
                ch.getTipoChanga(),
                ch.getRubro().getNombre(),
                ch.getUbicacion(),
                ch.getPresupuesto(),
                ch.getFechaCreacion(),
                ch.getEstado(),
                ch.getUsuario().getIdUsuario()
        ))
                .toList();
    }

    public ChangaResumenDTO obtenerChangaEnCurso(Long idUsuario) {
        List<Changa> changas = changaRepositorio.findChangasActivasPorUsuario(idUsuario);

        // Si no hay changas activas o en curso
        if (changas.isEmpty()) {
            return null;
        }

        // 🔹 Tomamos la más reciente (por fecha de creación)
        Changa ch = changas.stream()
                .sorted((a, b) -> b.getFechaCreacion().compareTo(a.getFechaCreacion()))
                .findFirst()
                .orElse(null);

        if (ch == null) {
            return null;
        }

        return new ChangaResumenDTO(
                ch.getIdChanga(),
                ch.getTitulo(),
                ch.getDescripcion(),
                ch.getUsuario().getNombreUsuario(),
                ch.getTipoChanga(),
                ch.getRubro().getNombre(),
                ch.getUbicacion(),
                ch.getPresupuesto(),
                ch.getFechaCreacion(),
                ch.getEstado(),
                ch.getUsuario().getIdUsuario()
        );
    }

    public DetalleChangaDTO obtenerDetalleChanga(Long idChanga) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        Usuario cliente = changa.getUsuario();
        Imagen imagenPerfil = cliente.getImagenPerfil();
        String fotoUrl = imagenPerfil != null ? imagenPerfil.getUrl() : null;

        String distancia = changa.getUbicacion() != null
                ? "Distancia aproximada disponible"
                : "Distancia no disponible";

        // 👇 obtenemos el chat
        Chat chat = chatServicio.crearChatSiNoExiste(changa);
        Long idChat = chat != null ? chat.getIdChat() : null;

        return new DetalleChangaDTO(
                changa.getIdChanga(),
                changa.getTitulo(),
                changa.getDescripcion(),
                changa.getRubro().getIdRubro(), // id del rubro
                changa.getRubro().getNombre(), // nombre del rubro
                changa.getUbicacion(),
                changa.getPresupuesto(),
                changa.getTipoChanga(),
                cliente.getIdUsuario(),
                cliente.getNombreUsuario(),
                fotoUrl,
                distancia,
                changa.getEstado(),
                changa.getFechaCreacion(),
                idChat
        );

    }

    public List<ChangaResumenDTO> listarChangasPorUsuario(Long idUsuario) {
        return changaRepositorio.findByUsuarioIdUsuario(idUsuario)
                .stream()
                .map(ch -> new ChangaResumenDTO(
                ch.getIdChanga(),
                ch.getTitulo(),
                ch.getDescripcion(),
                ch.getUsuario().getNombreUsuario(),
                ch.getTipoChanga(),
                ch.getRubro().getNombre(),
                ch.getUbicacion(),
                ch.getPresupuesto(),
                ch.getFechaCreacion(),
                ch.getEstado(),
                ch.getUsuario().getIdUsuario()
        ))
                .collect(Collectors.toList());
    }

    public List<ChangaResumenDTO> listarTodasChangas() {
        return changaRepositorio.findAll()
                .stream()
                .map(ch -> new ChangaResumenDTO(
                ch.getIdChanga(),
                ch.getTitulo(),
                ch.getDescripcion(),
                ch.getUsuario().getNombreUsuario(),
                ch.getTipoChanga(),
                ch.getRubro().getNombre(),
                ch.getUbicacion(),
                ch.getPresupuesto(),
                ch.getFechaCreacion(),
                ch.getEstado(),
                ch.getUsuario().getIdUsuario()
        ))
                .collect(Collectors.toList());
    }

    //Changa EXPRESS - Aceptar Changa
    @Transactional
    public DetalleChangaDTO aceptarChangaExpress(Long idChanga, Long idChanguero) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        if (!"EXPRESS".equalsIgnoreCase(changa.getTipoChanga())) {
            throw new RuntimeException("La changa no es de tipo EXPRESS");
        }

        if (!"ACTIVA".equalsIgnoreCase(changa.getEstado())) {
            throw new RuntimeException("La changa no está disponible para aceptación");
        }

        if (changa.getChangueroAsignado() != null) {
            throw new RuntimeException("La changa ya tiene un changuero asignado");
        }

        Usuario changuero = usuarioRepositorio.findById(idChanguero)
                .orElseThrow(() -> new RuntimeException("Changuero no encontrado"));

        // Asignar changuero y cambiar estado
        changa.setChangueroAsignado(changuero);
        changa.setEstado("PENDIENTE");
        changaRepositorio.save(changa);

        // ✅ Reusar método existente para armar el DTO de detalle
        return obtenerDetalleChanga(idChanga);
    }

    //Changa TRADICIONAL - Postularse a una Changa
    @Transactional
    public void postularChangaTradicional(Long idChanga, Long idUsuario) {
        ChangaTradicional changaTradicional = changaTradicionalRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa tradicional no encontrada"));

        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar si ya se postuló
        boolean yaPostulado = changaTradicional.getPostulaciones().stream()
                .anyMatch(p -> p.getUsuario().getIdUsuario().equals(idUsuario));
        if (yaPostulado) {
            throw new RuntimeException("El usuario ya está postulado en esta changa.");
        }

        Postulacion postulacion = new Postulacion(
                changaTradicional,
                usuario,
                LocalDateTime.now(),
                "PENDIENTE"
        );

        postulacionRepositorio.save(postulacion);
    }

    @Transactional
    public List<PostulacionDTO> listarPostulaciones(Long idChanga) {
        List<Postulacion> postulaciones = postulacionRepositorio.findByChangaTradicional_IdChangaTradicional(idChanga);

        return postulaciones.stream().map(p -> {
            Usuario u = p.getUsuario();
            String foto = (u.getImagenPerfil() != null) ? u.getImagenPerfil().getUrl() : null;
            Double promedio = valoracionServicio.calcularPromedio(u.getIdUsuario());

            // 👇 Si la postulación está aceptada, obtenemos el chat asociado a la changa
            Long idChat = null;
            if ("ACEPTADA".equalsIgnoreCase(p.getEstado())) {
                Chat chat = chatServicio.crearChatSiNoExiste(p.getChangaTradicional().getChanga());
                idChat = chat != null ? chat.getIdChat() : null;
            }

            return new PostulacionDTO(
                    p.getIdPostulacion(),
                    u.getIdUsuario(),
                    u.getNombreUsuario(),
                    foto,
                    promedio,
                    p.getEstado(),
                    idChat // 👈 ahora sí, solo cuando corresponde
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public DetalleChangaDTO asignarPostulante(Long idPostulacion) {
        Postulacion postulacion = postulacionRepositorio.findById(idPostulacion)
                .orElseThrow(() -> new RuntimeException("Postulación no encontrada"));

        ChangaTradicional changaTradicional = postulacion.getChangaTradicional();
        Changa changa = changaTradicional.getChanga();

        if (!"ACTIVA".equalsIgnoreCase(changa.getEstado())) {
            throw new RuntimeException("La changa no está disponible para asignación");
        }

        // Marcar postulante como aceptado
        postulacion.setEstado("ACEPTADA");
        postulacionRepositorio.save(postulacion);

        // Rechazar los demás postulantes
        postulacionRepositorio.findByChangaTradicional_IdChangaTradicional(changaTradicional.getIdChangaTradicional())
                .stream()
                .filter(p -> !p.getIdPostulacion().equals(idPostulacion))
                .forEach(p -> {
                    p.setEstado("RECHAZADA");
                    postulacionRepositorio.save(p);
                });

        // ✅ Ahora la changa queda en estado PENDIENTE (no en curso todavía)
        changa.setChangueroAsignado(postulacion.getUsuario());
        changa.setEstado("PENDIENTE");
        changaRepositorio.save(changa);

// 🔹 Eliminar todos los chats temporales de postulación
        chatPostulacionServicio.eliminarChatsDePostulaciones(changaTradicional.getIdChangaTradicional());
        // Crear el chat automáticamente
        chatServicio.crearChatSiNoExiste(changa);

        return obtenerDetalleChanga(changa.getIdChanga());
    }

    @Transactional
    public void despostularChangaTradicional(Long idChanga, Long idUsuario) {
        Postulacion postulacion = postulacionRepositorio
                .findByChangaTradicional_Changa_IdChanga(idChanga).stream()
                .filter(p -> p.getUsuario().getIdUsuario().equals(idUsuario))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Postulación no encontrada para este usuario"));

        if ("ACEPTADA".equalsIgnoreCase(postulacion.getEstado())) {
            throw new RuntimeException("No puedes despostularte porque ya fuiste aceptado");
        }

        postulacionRepositorio.delete(postulacion);
    }

    @Transactional
    public DetalleChangaDTO iniciarChanga(Long idChanga) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        if (!"PENDIENTE".equalsIgnoreCase(changa.getEstado())) {
            throw new RuntimeException("La changa no está en estado pendiente");
        }

        changa.setEstado("EN CURSO");
        changaRepositorio.save(changa);

        return obtenerDetalleChanga(changa.getIdChanga());
    }

    @Transactional
    public void finalizarChanga(Long idChanga) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        if (!"EN CURSO".equalsIgnoreCase(changa.getEstado())) {
            throw new RuntimeException("Solo se pueden finalizar changas en curso");
        }

        changa.setEstado("FINALIZADA");
        changaRepositorio.save(changa);

        // 👇 Deshabilitar el chat asociado
        chatServicio.deshabilitarChatPorChanga(idChanga);
    }

    @Transactional
    public DetalleChangaDTO editarChanga(Long idChanga, RegistroChangaDTO dto) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        // 🔒 Validar que el usuario que edita sea el propietario
        if (!changa.getUsuario().getIdUsuario().equals(dto.getIdUsuario())) {
            throw new RuntimeException("No autorizado para editar esta changa");
        }

        // 🔹 Actualizar campos editables
        changa.setTitulo(dto.getTitulo());
        changa.setDescripcion(dto.getDescripcion());
        changa.setUbicacion(dto.getUbicacion());
        changa.setPresupuesto(dto.getPresupuesto());
        changa.setObservaciones(dto.getObservaciones());
        changa.setFechaRealizacion(dto.getFechaRealizacion());

        changaRepositorio.save(changa);

        // ✅ Retornar changa actualizada como DetalleChangaDTO
        return obtenerDetalleChanga(idChanga);
    }

    @Transactional
    public void eliminarChanga(Long idChanga) {
        if (!changaRepositorio.existsById(idChanga)) {
            throw new RuntimeException("Changa no encontrada");
        }
        changaRepositorio.deleteById(idChanga);
    }

}
