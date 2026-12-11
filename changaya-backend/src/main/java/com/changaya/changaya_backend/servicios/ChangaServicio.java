package com.changaya.changaya_backend.servicios;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.DTOs.PostulacionDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.MotivoCancelacion;
import com.changaya.changaya_backend.eventos.ChangaAsignadaEvent;
import com.changaya.changaya_backend.eventos.ChangaCanceladaPorChangueroEvent;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.eventos.ChangaExpiradaEvent;
import com.changaya.changaya_backend.eventos.ChangaPublicadaEvent;
import com.changaya.changaya_backend.eventos.ChangaRepublicadaEvent;
import com.changaya.changaya_backend.eventos.FinalizacionAutomaticaEvent;
import com.changaya.changaya_backend.eventos.RecordatorioConfirmacionEvent;
import com.changaya.changaya_backend.eventos.ValoracionesHabilitadasEvent;
import com.changaya.changaya_backend.eventos.PostulacionCreadaEvent;
import com.changaya.changaya_backend.eventos.PostulacionRetiradaEvent;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.CancelacionChanga;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.ChangaExpress;
import com.changaya.changaya_backend.modelos.ChangaTradicional;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.Imagen;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.repositorios.CancelacionChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaExpressRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaTradicionalRepositorio;
import com.changaya.changaya_backend.repositorios.PostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;
import com.changaya.changaya_backend.utiles.GeoUtil;

import jakarta.transaction.Transactional;

@Service
public class ChangaServicio {

    private final ChangaRepositorio changaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final RubroRepositorio rubroRepositorio;
    private final ChangaTradicionalRepositorio changaTradicionalRepositorio;
    private final ChangaExpressRepositorio changaExpressRepositorio;
    private final PostulacionRepositorio postulacionRepositorio;
    private final UsuarioRubroRepositorio usuarioRubroRepositorio;

    private final ValoracionServicio valoracionServicio;
    private final ChatServicio chatServicio;
    private final ChatPostulacionServicio chatPostulacionServicio;
    private final ImagenServicio imagenServicio;
    private final CancelacionChangaRepositorio cancelacionRepositorio;

    // Eventos del ciclo de vida (paquete eventos/): los escucha el módulo de
    // notificaciones, estados y auditoría.
    private final ApplicationEventPublisher eventos;

    // RF21 (módulo de Juan): entre usuarios bloqueados no se puede postular,
    // aceptar ni elegir. Por campo para que los tests armen el servicio sin
    // Spring; si queda en null, no se verifica.
    @Autowired
    private BloqueoServicio bloqueoServicio;

    // RF55: horas que tiene el cliente para confirmar antes de que se cierre
    // sola, y a las cuántas horas se manda el recordatorio. Por campo (no por
    // constructor) para que los tests armen el servicio sin Spring.
    @Value("${changaya.confirmacion-automatica.horas:48}")
    private long horasConfirmacionAutomatica = 48;

    @Value("${changaya.confirmacion-automatica.recordatorio-horas:24}")
    private long horasRecordatorioConfirmacion = 24;

    // RF54: horas que una changa puede estar ACTIVA sin que nadie la tome.
    @Value("${changaya.expiracion.horas-express:24}")
    private long horasExpiracionExpress = 24;

    @Value("${changaya.expiracion.horas-tradicional:72}")
    private long horasExpiracionTradicional = 72;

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
            ChatPostulacionServicio chatPostulacionServicio,
            ImagenServicio imagenServicio,
            CancelacionChangaRepositorio cancelacionRepositorio,
            ApplicationEventPublisher eventos
    ) {
        this.cancelacionRepositorio = cancelacionRepositorio;
        this.imagenServicio = imagenServicio;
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
        this.eventos = eventos;
    }

    /**
     * Único lugar donde cambia el estado de una changa en este servicio:
     * guarda y publica ChangaEstadoCambiadoEvent.
     */
    private void cambiarEstado(Changa changa, EstadoChanga nuevo) {
        EstadoChanga anterior = changa.getEstado();
        changa.setEstado(nuevo);
        changaRepositorio.save(changa);
        if (anterior != nuevo) {
            eventos.publishEvent(new ChangaEstadoCambiadoEvent(changa.getIdChanga(), anterior, nuevo));
        }
    }

    /**
     * RF52: solo un changuero que tenga el rubro de la changa en su perfil
     * puede aceptarla (express) o postularse (tradicional).
     */
    void validarPuedeTomarChanga(Usuario usuario, Changa changa) {
        boolean esChanguero = usuario.getRol() != null
                && "CHANGUERO".equalsIgnoreCase(usuario.getRol().getNombre());
        if (!esChanguero) {
            throw new ReglaNegocioException("Solo los changueros pueden tomar changas.");
        }

        if (usuario.getIdUsuario().equals(changa.getUsuario().getIdUsuario())) {
            throw new ReglaNegocioException("No podés tomar una changa que publicaste vos.");
        }

        // RF13: quien la canceló no la puede volver a tomar.
        if (changa.getIdChanga() != null && cancelacionRepositorio.existsByChanga_IdChangaAndChanguero_IdUsuario(
                changa.getIdChanga(), usuario.getIdUsuario())) {
            throw new ReglaNegocioException("Cancelaste esta changa antes: no la podés volver a tomar.");
        }

        Long idRubro = changa.getRubro().getIdRubro();
        boolean tieneRubro = usuarioRubroRepositorio.findByIdUsuario_IdUsuario(usuario.getIdUsuario())
                .stream()
                .anyMatch(ur -> ur.getRubro() != null && idRubro.equals(ur.getRubro().getIdRubro()));
        if (!tieneRubro) {
            throw new ReglaNegocioException("Para tomar esta changa tenés que tener el rubro "
                    + changa.getRubro().getNombre() + " en tu perfil.");
        }
    }

    private ChangaResumenDTO aResumen(Changa ch) {
        ChangaResumenDTO dto = new ChangaResumenDTO(
                ch.getIdChanga(),
                ch.getTitulo(),
                ch.getDescripcion(),
                ch.getUsuario().getNombreUsuario(),
                ch.getTipoChanga(),
                ch.getRubro().getNombre(),
                ch.getUbicacion(),
                ch.getPresupuesto(),
                ch.getFechaCreacion(),
                ch.getEstado().getValor(),
                ch.getUsuario().getIdUsuario()
        );
        // RF28: en los listados, siempre aproximada.
        dto.setLatitudAproximada(GeoUtil.aproximar(ch.getLatitud()));
        dto.setLongitudAproximada(GeoUtil.aproximar(ch.getLongitud()));
        return dto;
    }

    /**
     * RF28: resumen con la ubicación aproximada y, si se sabe dónde está quien
     * pide (ref = {lat, lon}), la distancia en km. Nunca lleva la exacta.
     */
    private ChangaResumenDTO aResumen(Changa ch, double[] ref) {
        ChangaResumenDTO dto = aResumen(ch);
        if (ref != null) {
            dto.setDistanciaKm(GeoUtil.distanciaKm(ref[0], ref[1], ch.getLatitud(), ch.getLongitud()));
        }
        return dto;
    }

    /**
     * RF28: punto desde el que se miden las distancias. Primero el que manda la
     * app (GPS de este momento); si no vino, la última ubicación guardada del
     * usuario del token. Devuelve null si no hay ninguna.
     */
    public double[] puntoDeReferencia(Double lat, Double lon, Long idUsuario) {
        if (GeoUtil.valida(lat, lon)) {
            return new double[] { lat, lon };
        }
        if (idUsuario == null) {
            return null;
        }
        return usuarioRepositorio.findById(idUsuario)
                .filter(u -> GeoUtil.valida(u.getLatitud(), u.getLongitud()))
                .map(u -> new double[] { u.getLatitud(), u.getLongitud() })
                .orElse(null);
    }

    /** RF28: copia las coordenadas del DTO a la changa (si vinieron). */
    private static void aplicarUbicacion(Changa changa, RegistroChangaDTO dto) {
        if (dto.getLatitud() == null && dto.getLongitud() == null) {
            return; // Cliente viejo: se deja como estaba.
        }
        if (!GeoUtil.valida(dto.getLatitud(), dto.getLongitud())) {
            throw new ReglaNegocioException("La ubicación marcada en el mapa no es válida.");
        }
        changa.setLatitud(dto.getLatitud());
        changa.setLongitud(dto.getLongitud());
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
        changa.setEstado(EstadoChanga.ACTIVA);
        changa.setTipoChanga(dto.getTipoChanga());
        changa.setTitulo(dto.getTitulo());
        changa.setDescripcion(dto.getDescripcion());
        changa.setUbicacion(dto.getUbicacion());
        changa.setObservaciones(dto.getObservaciones());
        aplicarUbicacion(changa, dto);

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
            ce.setFechaRealizacion(dto.getFechaRealizacion());
            changaExpressRepositorio.save(ce);

        } else {
            throw new RuntimeException("Tipo de changa no válido: " + dto.getTipoChanga());
        }

        eventos.publishEvent(new ChangaPublicadaEvent(changaGuardada.getIdChanga()));
        eventos.publishEvent(new ChangaEstadoCambiadoEvent(
                changaGuardada.getIdChanga(), null, EstadoChanga.ACTIVA));
    }

    public List<ChangaResumenDTO> listarChangasParaExploracion(String rubro, String tipo) {
        return listarChangasParaExploracion(rubro, tipo, null);
    }

    /**
     * RF28: Explorar. Con punto de referencia ({lat, lon}) se ordena de la más
     * cercana a la más lejana; las que no tienen ubicación van al final, en el
     * orden de siempre (tipo y fecha). Sin referencia, queda el orden de siempre.
     */
    public List<ChangaResumenDTO> listarChangasParaExploracion(String rubro, String tipo, double[] ref) {
        return listarChangasParaExploracion(rubro, null, tipo, ref);
    }

    /**
     * RF18: además de un [rubro] (búsqueda parcial, como siempre) se puede pedir
     * una lista de [rubros] exactos: queda la changa si su rubro es cualquiera
     * de ellos. Vacía o null = sin filtro de rubros.
     */
    public List<ChangaResumenDTO> listarChangasParaExploracion(String rubro, List<String> rubros,
            String tipo, double[] ref) {
        List<String> elegidos = rubros == null ? List.of()
                : rubros.stream().filter(r -> r != null && !r.isBlank()).map(String::trim).toList();
        boolean hayRubro = rubro != null && !rubro.isBlank();
        boolean hayTipo = tipo != null && !tipo.isBlank();

        // Sin filtros se manda "" para que el "Containing" no filtre.
        List<Changa> changasActivas = changaRepositorio
                .findDistinctByEstadoInAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
                        List.of(EstadoChanga.ACTIVA, EstadoChanga.EN_CURSO),
                        hayRubro ? rubro : "",
                        hayTipo ? tipo : ""
                );

        List<ChangaResumenDTO> resumenes = changasActivas.stream()
                .filter(ch -> elegidos.isEmpty() || elegidos.stream()
                        .anyMatch(r -> r.equalsIgnoreCase(ch.getRubro().getNombre())))
                .map(ch -> aResumen(ch, ref))
                .collect(Collectors.toCollection(ArrayList::new));
        if (ref != null) {
            // sort es estable: a igual distancia (o sin distancia) queda el orden previo.
            resumenes.sort(Comparator.comparing(ChangaResumenDTO::getDistanciaKm,
                    Comparator.nullsLast(Comparator.naturalOrder())));
        }
        return resumenes;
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
                        List.of(EstadoChanga.ACTIVA),
                        nombresRubros,
                        idUsuario
                );

        // RF28: distancia desde la última ubicación del changuero (el orden por
        // cercanía + rubro es RF62).
        double[] ref = GeoUtil.valida(changuero.getLatitud(), changuero.getLongitud())
                ? new double[] { changuero.getLatitud(), changuero.getLongitud() }
                : null;
        return changas.stream()
                .map(ch -> aResumen(ch, ref))
                .toList();
    }

    public ChangaResumenDTO obtenerChangaEnCurso(Long idUsuario) {
        List<Changa> changas = changaRepositorio.findChangasActivasPorUsuario(idUsuario);

        // La más reciente.
        return changas.stream()
                .sorted((a, b) -> b.getFechaCreacion().compareTo(a.getFechaCreacion()))
                .findFirst()
                .map(this::aResumen)
                .orElse(null);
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

        Chat chat = chatServicio.crearChatSiNoExiste(changa);
        Long idChat = chat != null ? chat.getIdChat() : null;

        DetalleChangaDTO detalle = new DetalleChangaDTO(
                changa.getIdChanga(),
                changa.getTitulo(),
                changa.getDescripcion(),
                changa.getRubro().getIdRubro(),
                changa.getRubro().getNombre(),
                changa.getUbicacion(),
                changa.getPresupuesto(),
                changa.getTipoChanga(),
                cliente.getIdUsuario(),
                cliente.getNombreUsuario(),
                fotoUrl,
                distancia,
                changa.getEstado().getValor(),
                changa.getFechaCreacion(),
                idChat
        );

        // Panel de changa en curso (RF60) y finalización (RF35).
        Usuario changuero = changa.getChangueroAsignado();
        if (changuero != null) {
            detalle.setIdChangueroAsignado(changuero.getIdUsuario());
            detalle.setNombreChangueroAsignado(changuero.getNombreUsuario());
            detalle.setFotoChangueroAsignadoUrl(
                    changuero.getImagenPerfil() != null ? changuero.getImagenPerfil().getUrl() : null);
        }
        if (changa.getImagenEvidencia() != null) {
            detalle.setUrlEvidencia(changa.getImagenEvidencia().getUrl());
        }
        detalle.setComentarioFinalizacion(changa.getComentarioFinalizacion());
        detalle.setFechaSolicitudFinalizacion(changa.getFechaSolicitudFinalizacion());
        if (changa.getEstado() == EstadoChanga.PENDIENTE_CONFIRMACION
                && changa.getFechaSolicitudFinalizacion() != null) {
            detalle.setFechaLimiteConfirmacion(
                    changa.getFechaSolicitudFinalizacion().plusHours(horasConfirmacionAutomatica));
        }
        detalle.setFinalizadaAutomaticamente(changa.isFinalizadaAutomaticamente());

        // RF28: este método lo usan las acciones (aceptar, asignar, finalizar…),
        // que siempre responden al cliente o al changuero asignado: va la exacta.
        // El GET público pasa por obtenerDetalleChangaPara, que la oculta.
        detalle.setLatitud(changa.getLatitud());
        detalle.setLongitud(changa.getLongitud());
        detalle.setUbicacionExacta(true);

        return detalle;
    }

    /**
     * RF28: detalle visto por {@code idUsuario} (null si no mandó token). La
     * ubicación exacta solo la ven el cliente y el changuero asignado; el resto
     * ve la aproximada. Con {@code ref} ({lat, lon}) se suma la distancia.
     */
    public DetalleChangaDTO obtenerDetalleChangaPara(Long idChanga, Long idUsuario, double[] ref) {
        DetalleChangaDTO detalle = obtenerDetalleChanga(idChanga);
        Double lat = detalle.getLatitud();
        Double lon = detalle.getLongitud();
        if (ref != null) {
            detalle.setDistanciaKm(GeoUtil.distanciaKm(ref[0], ref[1], lat, lon));
        }
        boolean participa = idUsuario != null
                && (idUsuario.equals(detalle.getIdUsuario())
                        || idUsuario.equals(detalle.getIdChangueroAsignado()));
        if (!participa) {
            detalle.setLatitud(GeoUtil.aproximar(lat));
            detalle.setLongitud(GeoUtil.aproximar(lon));
            detalle.setUbicacionExacta(false);
        }
        return detalle;
    }

    public List<ChangaResumenDTO> listarChangasPorUsuario(Long idUsuario) {
        return changaRepositorio.findByUsuarioIdUsuario(idUsuario)
                .stream()
                .map(this::aResumen)
                .collect(Collectors.toList());
    }

    public List<ChangaResumenDTO> listarTodasChangas() {
        return changaRepositorio.findAll()
                .stream()
                .map(this::aResumen)
                .collect(Collectors.toList());
    }

    /** RF21: corta con el mensaje neutro si alguno de los dos bloqueó al otro. */
    private void verificarNoBloqueados(Long idA, Long idB) {
        if (bloqueoServicio != null) {
            bloqueoServicio.verificarNoBloqueados(idA, idB);
        }
    }

    //Changa EXPRESS - Aceptar Changa
    @Transactional
    public DetalleChangaDTO aceptarChangaExpress(Long idChanga, Long idChanguero) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        if (!"EXPRESS".equalsIgnoreCase(changa.getTipoChanga())) {
            throw new RuntimeException("La changa no es de tipo EXPRESS");
        }

        if (changa.getEstado() != EstadoChanga.ACTIVA) {
            throw new RuntimeException("La changa no está disponible para aceptación");
        }

        if (changa.getChangueroAsignado() != null) {
            throw new RuntimeException("La changa ya tiene un changuero asignado");
        }

        Usuario changuero = usuarioRepositorio.findById(idChanguero)
                .orElseThrow(() -> new RuntimeException("Changuero no encontrado"));

        validarPuedeTomarChanga(changuero, changa);
        verificarNoBloqueados(changa.getUsuario().getIdUsuario(), idChanguero);

        // Asignar changuero y cambiar estado
        changa.setChangueroAsignado(changuero);
        cambiarEstado(changa, EstadoChanga.PENDIENTE);
        eventos.publishEvent(new ChangaAsignadaEvent(
                idChanga, changa.getUsuario().getIdUsuario(), idChanguero));

        return obtenerDetalleChanga(idChanga);
    }

    //Changa TRADICIONAL - Postularse a una Changa
    @Transactional
    public void postularChangaTradicional(Long idChanga, Long idUsuario) {
        ChangaTradicional changaTradicional = changaTradicionalRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa tradicional no encontrada"));

        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Changa changa = changaTradicional.getChanga();
        if (changa.getEstado() != EstadoChanga.ACTIVA) {
            throw new ReglaNegocioException("Esta changa ya no recibe postulaciones.");
        }
        validarPuedeTomarChanga(usuario, changa);
        verificarNoBloqueados(changa.getUsuario().getIdUsuario(), idUsuario);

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
        eventos.publishEvent(new PostulacionCreadaEvent(idChanga, idUsuario));
    }

    @Transactional
    public List<PostulacionDTO> listarPostulaciones(Long idChanga) {
        List<Postulacion> postulaciones = postulacionRepositorio.findByChangaTradicional_IdChangaTradicional(idChanga);

        return postulaciones.stream().map(p -> {
            Usuario u = p.getUsuario();
            String foto = (u.getImagenPerfil() != null) ? u.getImagenPerfil().getUrl() : null;
            Double promedio = valoracionServicio.calcularPromedio(u.getIdUsuario());

            //Si la postulación está aceptada, obtenemos el chat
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
                    idChat
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public DetalleChangaDTO asignarPostulante(Long idPostulacion) {
        Postulacion postulacion = postulacionRepositorio.findById(idPostulacion)
                .orElseThrow(() -> new RuntimeException("Postulación no encontrada"));

        ChangaTradicional changaTradicional = postulacion.getChangaTradicional();
        Changa changa = changaTradicional.getChanga();

        if (changa.getEstado() != EstadoChanga.ACTIVA) {
            throw new RuntimeException("La changa no está disponible para asignación");
        }
        verificarNoBloqueados(changa.getUsuario().getIdUsuario(), postulacion.getUsuario().getIdUsuario());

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

        //changa queda en estado PENDIENTE (no en curso todavía)
        changa.setChangueroAsignado(postulacion.getUsuario());
        cambiarEstado(changa, EstadoChanga.PENDIENTE);
        eventos.publishEvent(new ChangaAsignadaEvent(
                changa.getIdChanga(),
                changa.getUsuario().getIdUsuario(),
                postulacion.getUsuario().getIdUsuario()));

        //Eliminar todos los chats temporales de postulación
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
        eventos.publishEvent(new PostulacionRetiradaEvent(idChanga, idUsuario));
    }

    @Transactional
    public DetalleChangaDTO iniciarChanga(Long idChanga) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        if (changa.getEstado() != EstadoChanga.PENDIENTE) {
            throw new RuntimeException("La changa no está en estado pendiente");
        }

        cambiarEstado(changa, EstadoChanga.EN_CURSO);

        return obtenerDetalleChanga(changa.getIdChanga());
    }

    // ---------- Finalización con evidencia (RF35) ----------

    /**
     * El changuero asignado da la changa por terminada con una foto. Queda
     * PENDIENTE_CONFIRMACION hasta que el cliente confirme (o la rechace).
     */
    @Transactional
    public DetalleChangaDTO solicitarFinalizacion(Long idChanga, Long idUsuario,
            MultipartFile evidencia, String comentario) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        Usuario changuero = changa.getChangueroAsignado();
        if (changuero == null || !changuero.getIdUsuario().equals(idUsuario)) {
            throw new ReglaNegocioException("Solo el changuero asignado puede dar por terminada la changa.");
        }
        if (changa.getEstado() != EstadoChanga.EN_CURSO) {
            throw new ReglaNegocioException("Solo se puede dar por terminada una changa en curso.");
        }
        if (evidencia == null || evidencia.isEmpty()) {
            throw new ReglaNegocioException("Mandá una foto del trabajo terminado.");
        }
        String tipoArchivo = evidencia.getContentType();
        if (tipoArchivo != null && !tipoArchivo.startsWith("image/")) {
            throw new ReglaNegocioException("La evidencia tiene que ser una foto.");
        }

        String comentarioLimpio = comentario != null && !comentario.isBlank() ? comentario.trim() : null;
        Imagen imagen;
        try {
            imagen = imagenServicio.subirImagenEvidencia(changuero, evidencia, comentarioLimpio);
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo subir la foto. Probá de nuevo.");
        }

        changa.setImagenEvidencia(imagen);
        changa.setComentarioFinalizacion(comentarioLimpio);
        changa.setFechaSolicitudFinalizacion(LocalDateTime.now());
        changa.setRecordatorioConfirmacionEnviado(false);
        cambiarEstado(changa, EstadoChanga.PENDIENTE_CONFIRMACION);

        return obtenerDetalleChanga(idChanga);
    }

    /** El cliente confirma que la changa se hizo: queda FINALIZADA y se cierra el chat. */
    @Transactional
    public DetalleChangaDTO confirmarFinalizacion(Long idChanga, Long idUsuario) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        validarEsCliente(changa, idUsuario, "Solo quien publicó la changa puede confirmar que terminó.");
        if (changa.getEstado() != EstadoChanga.PENDIENTE_CONFIRMACION) {
            throw new ReglaNegocioException("El changuero todavía no dio por terminada esta changa.");
        }

        changa.setFechaFinalizacion(LocalDateTime.now());
        changa.setFinalizadaAutomaticamente(false);
        cambiarEstado(changa, EstadoChanga.FINALIZADA);
        chatServicio.deshabilitarChatPorChanga(idChanga);
        publicarValoracionesHabilitadas(changa);

        return obtenerDetalleChanga(idChanga);
    }

    // ---------- Cancelación por parte del changuero (RF13) ----------

    /**
     * El changuero asignado cancela una changa que tomó (todavía no la dio por
     * terminada). Motivo predefinido obligatorio; con OTRO, detalle también.
     *
     * La changa se reabre (ACTIVA, sin changuero, con el plazo de expiración
     * de nuevo desde ahora) para que la tome otro. El chat con este changuero
     * queda cerrado como historial y él no la puede volver a tomar. En una
     * tradicional, los demás postulantes vuelven a quedar PENDIENTE para que
     * el cliente elija a otro.
     */
    @Transactional
    public DetalleChangaDTO cancelarPorChanguero(Long idChanga, Long idUsuario, String motivo, String detalle) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        Usuario changuero = changa.getChangueroAsignado();
        if (changuero == null || !changuero.getIdUsuario().equals(idUsuario)) {
            throw new ReglaNegocioException("Solo el changuero asignado puede cancelar esta changa.");
        }
        EstadoChanga anterior = changa.getEstado();
        if (anterior != EstadoChanga.PENDIENTE && anterior != EstadoChanga.EN_CURSO) {
            throw new ReglaNegocioException(anterior == EstadoChanga.PENDIENTE_CONFIRMACION
                    ? "Ya la diste por terminada: esperá la respuesta del cliente."
                    : "Esta changa ya no se puede cancelar.");
        }

        MotivoCancelacion motivoElegido = motivoDesdeTexto(motivo);
        String detalleLimpio = detalle != null && !detalle.isBlank() ? detalle.trim() : null;
        if (motivoElegido == MotivoCancelacion.OTRO && detalleLimpio == null) {
            throw new ReglaNegocioException("Contanos el motivo de la cancelación.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        cancelacionRepositorio.save(new CancelacionChanga(
                changa, changuero, motivoElegido, detalleLimpio, anterior, ahora));

        // Cerrar el chat con este changuero (queda como historial).
        chatServicio.deshabilitarChatPorChanga(idChanga);

        // Postulaciones de la tradicional: la suya se marca CANCELADA y las
        // demás vuelven a PENDIENTE para que el cliente pueda elegir otra.
        if ("TRADICIONAL".equalsIgnoreCase(changa.getTipoChanga())) {
            postulacionRepositorio.findByChangaTradicional_Changa_IdChanga(idChanga).forEach(p -> {
                boolean esSuya = p.getUsuario().getIdUsuario().equals(idUsuario);
                p.setEstado(esSuya ? "CANCELADA" : "PENDIENTE");
                postulacionRepositorio.save(p);
            });
        }

        // Reabrir la changa.
        changa.setChangueroAsignado(null);
        changa.setImagenEvidencia(null);
        changa.setComentarioFinalizacion(null);
        changa.setFechaSolicitudFinalizacion(null);
        changa.setRecordatorioConfirmacionEnviado(false);
        changa.setFechaCreacion(ahora);
        cambiarEstado(changa, EstadoChanga.ACTIVA);

        eventos.publishEvent(new ChangaCanceladaPorChangueroEvent(
                idChanga, idCliente(changa), idUsuario, motivoElegido));

        // Ya no participa: ve la ubicación aproximada, como cualquiera.
        return obtenerDetalleChangaPara(idChanga, idUsuario, null);
    }

    private static MotivoCancelacion motivoDesdeTexto(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Elegí un motivo para cancelar.");
        }
        try {
            return MotivoCancelacion.valueOf(motivo.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("El motivo elegido no es válido.");
        }
    }

    // ---------- Confirmación automática (RF55) ----------

    /**
     * Da por finalizadas las changas que esperan la confirmación del cliente
     * desde hace más de las horas configuradas (48 por defecto). La llama la
     * tarea programada. Devuelve cuántas cerró.
     */
    @Transactional
    public int confirmarFinalizacionesVencidas(LocalDateTime ahora) {
        LocalDateTime limite = ahora.minusHours(horasConfirmacionAutomatica);
        List<Changa> vencidas = changaRepositorio.findByEstadoAndFechaSolicitudFinalizacionBefore(
                EstadoChanga.PENDIENTE_CONFIRMACION, limite);

        for (Changa changa : vencidas) {
            changa.setFechaFinalizacion(ahora);
            changa.setFinalizadaAutomaticamente(true);
            cambiarEstado(changa, EstadoChanga.FINALIZADA);
            chatServicio.deshabilitarChatPorChanga(changa.getIdChanga());
            publicarValoracionesHabilitadas(changa);
            eventos.publishEvent(new FinalizacionAutomaticaEvent(
                    changa.getIdChanga(), idCliente(changa), idChanguero(changa)));
        }
        return vencidas.size();
    }

    /**
     * Publica un recordatorio (una sola vez por solicitud) para las changas que
     * llevan más de las horas de recordatorio (24 por defecto) sin respuesta.
     */
    @Transactional
    public int enviarRecordatoriosConfirmacion(LocalDateTime ahora) {
        LocalDateTime limite = ahora.minusHours(horasRecordatorioConfirmacion);
        List<Changa> pendientes = changaRepositorio.findByEstadoAndFechaSolicitudFinalizacionBefore(
                EstadoChanga.PENDIENTE_CONFIRMACION, limite);

        int enviados = 0;
        for (Changa changa : pendientes) {
            if (changa.isRecordatorioConfirmacionEnviado()) continue;
            changa.setRecordatorioConfirmacionEnviado(true);
            changaRepositorio.save(changa);
            eventos.publishEvent(new RecordatorioConfirmacionEvent(
                    changa.getIdChanga(), idCliente(changa), idChanguero(changa),
                    changa.getFechaSolicitudFinalizacion().plusHours(horasConfirmacionAutomatica)));
            enviados++;
        }
        return enviados;
    }

    // ---------- Expiración automática (RF54) ----------

    /**
     * Pasa a EXPIRADA las changas ACTIVA que nadie tomó a tiempo: Express sin
     * aceptar a las 24 h y Tradicionales sin asignar a las 72 h. La llama la
     * tarea programada. Devuelve cuántas expiró.
     */
    @Transactional
    public int expirarChangasVencidas(LocalDateTime ahora) {
        List<Changa> vencidas = new ArrayList<>();
        vencidas.addAll(changaRepositorio.findByEstadoAndTipoChangaIgnoreCaseAndFechaCreacionBefore(
                EstadoChanga.ACTIVA, "EXPRESS", ahora.minusHours(horasExpiracionExpress)));
        vencidas.addAll(changaRepositorio.findByEstadoAndTipoChangaIgnoreCaseAndFechaCreacionBefore(
                EstadoChanga.ACTIVA, "TRADICIONAL", ahora.minusHours(horasExpiracionTradicional)));

        for (Changa changa : vencidas) {
            cambiarEstado(changa, EstadoChanga.EXPIRADA);
            eventos.publishEvent(new ChangaExpiradaEvent(
                    changa.getIdChanga(), idCliente(changa), changa.getTipoChanga()));
        }
        return vencidas.size();
    }

    /**
     * El dueño vuelve a publicar una changa EXPIRADA: queda ACTIVA con fecha
     * de publicación nueva (así sube en explorar y el plazo vuelve a correr).
     * Las postulaciones que tenía (tradicional) se mantienen.
     */
    @Transactional
    public DetalleChangaDTO republicarChanga(Long idChanga, Long idUsuario) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        validarEsCliente(changa, idUsuario, "Solo quien publicó la changa puede volver a publicarla.");
        if (changa.getEstado() != EstadoChanga.EXPIRADA) {
            throw new ReglaNegocioException("Solo se pueden volver a publicar las changas expiradas.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        changa.setFechaCreacion(ahora);
        changa.setFechaLimite(ahora.plusDays(20));
        cambiarEstado(changa, EstadoChanga.ACTIVA);
        eventos.publishEvent(new ChangaPublicadaEvent(idChanga));
        eventos.publishEvent(new ChangaRepublicadaEvent(idChanga, idUsuario));

        return obtenerDetalleChanga(idChanga);
    }

    // RF51: al finalizar, cliente y changuero se pueden valorar entre sí.
    private void publicarValoracionesHabilitadas(Changa changa) {
        eventos.publishEvent(new ValoracionesHabilitadasEvent(
                changa.getIdChanga(), idCliente(changa), idChanguero(changa)));
    }

    private static Long idCliente(Changa changa) {
        return changa.getUsuario() != null ? changa.getUsuario().getIdUsuario() : null;
    }

    private static Long idChanguero(Changa changa) {
        return changa.getChangueroAsignado() != null ? changa.getChangueroAsignado().getIdUsuario() : null;
    }

    /**
     * El cliente dice que todavía no terminó: vuelve a EN_CURSO para que el
     * changuero la termine y mande otra evidencia. La foto anterior queda
     * guardada como imagen, pero deja de estar asociada.
     */
    @Transactional
    public DetalleChangaDTO rechazarFinalizacion(Long idChanga, Long idUsuario) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        validarEsCliente(changa, idUsuario, "Solo quien publicó la changa puede responder.");
        if (changa.getEstado() != EstadoChanga.PENDIENTE_CONFIRMACION) {
            throw new ReglaNegocioException("Esta changa no está esperando tu confirmación.");
        }

        changa.setImagenEvidencia(null);
        changa.setComentarioFinalizacion(null);
        changa.setFechaSolicitudFinalizacion(null);
        changa.setRecordatorioConfirmacionEnviado(false);
        cambiarEstado(changa, EstadoChanga.EN_CURSO);

        return obtenerDetalleChanga(idChanga);
    }

    private void validarEsCliente(Changa changa, Long idUsuario, String mensaje) {
        if (!changa.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new ReglaNegocioException(mensaje);
        }
    }

    @Transactional
    public DetalleChangaDTO editarChanga(Long idChanga, RegistroChangaDTO dto) {
        Changa changa = changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        if (!changa.getUsuario().getIdUsuario().equals(dto.getIdUsuario())) {
            throw new RuntimeException("No autorizado para editar esta changa");
        }

        //Actualizar campos
        changa.setTitulo(dto.getTitulo());
        changa.setDescripcion(dto.getDescripcion());
        changa.setUbicacion(dto.getUbicacion());
        changa.setPresupuesto(dto.getPresupuesto());
        changa.setObservaciones(dto.getObservaciones());
        changa.setFechaRealizacion(dto.getFechaRealizacion());
        aplicarUbicacion(changa, dto);

        changaRepositorio.save(changa);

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
