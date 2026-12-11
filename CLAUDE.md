# ChangaYa: backend

Spring Boot 3.5 + PostgreSQL, Java 21. El código está en `changaya-backend/`.
El plan de sprints (qué RF es de Felipe y cuál de Juan) está en el repo del
front: `documentacion/plan_sprints_restantes.md`. Lo que cambió respecto de la
documentación oficial, con detalle por RF, está en `CAMBIOS.md` (también en el
repo del front, la entrada más nueva arriba).

## Cómo trabajamos

- Cada RF en una rama `feature/RFxx-nombre`, con el mismo nombre en el back y en el front, que se mergea a `develop`. Nunca directo a `main` ni a `prod`.
- **El usuario sale del JWT**, nunca del path ni del body. Usá `UsuarioDelTokenServicio.idUsuario(authorization)`, que responde 401 sin token. En endpoints públicos que solo cambian algo si saben quién pide, usá `idUsuarioOpcional`.
- **Errores de negocio:** tirá `ReglaNegocioException("mensaje para el usuario")`. `ManejadorReglaNegocio` la responde 400 con `{"mensaje"}` en cualquier controlador.
- **Los módulos se comunican por eventos** (`eventos/`). Para reaccionar a algo de otro módulo, escuchá su evento en vez de modificar su servicio.
- **Esquema:** con `ddl-auto=update`, las columnas nuevas quedan en `null` en las filas viejas, así que usá tipos objeto (`Boolean`, `Double`).
- **Compilar y testear:** `./mvnw -q compile` y `./mvnw -q test`.

## Coordinación Felipe ↔ Juan

Para no pisarnos: cada uno toca sus RF. Si algo de uno necesita algo del otro,
se deja el punto de conexión y se anota acá.

### RF28 (Felipe, en develop) → RF38 (Juan)

- **`utiles/GeoUtil`:**
  - `distanciaKm`, `dentroDelRadio`, `aproximar` y `valida`;
  - el Javadoc de la clase explica cómo usarla para RF38.
- **Coordenadas:**
  - de la changa: `changa.getLatitud()` y `getLongitud()`;
  - del usuario: `usuario.getLatitud()`, `getLongitud()` y `getUbicacionActualizada()`;
  - la del usuario la actualiza la app sola al abrirse, con `PUT /api/usuarios/ubicacion`.
- **El radio:** `ConfiguracionUsuario.radioGeolocalizacion` (km) es de RF38; RF28 no lo toca.
- **`ChangaPublicadaEvent(idChanga)`** no cambió: cargá la changa con el repositorio para leer las coordenadas.
- **Pueden faltar coordenadas** (changas viejas, o usuarios que no dieron permiso de GPS). En ese caso `dentroDelRadio` devuelve `false`; RF38 decide si a esos les avisa igual.
- **La ubicación del usuario es privada:** no va en ningún DTO público.
- **`ChangaResumenDTO`:** conserva el constructor de 11 parámetros, y los campos nuevos (`latitudAproximada`, `longitudAproximada`, `distanciaKm`) se cargan con setters. Si RF49 (búsqueda) arma resúmenes, puede seguir usando el constructor tal cual.

### Puntos de conexión que esperan a Juan

- **RF20 (denuncias):** en la app, la hoja para cancelar una changa (`hoja_cancelar_changa.dart`) tiene "Denunciar a [cliente]" marcado como *Próximamente*; se conecta a `modal_denuncia.dart`. En el back, `ChangaCanceladaPorChangueroEvent` trae el motivo por si sirve.
- **RF21 (bloqueos, rama `feature/RF21-bloqueos`):** ya existe `BloqueoServicio`. Falta llamarlo al postularse, al aceptar una express, al elegir un postulante y al mandar mensajes:
  - `bloqueoServicio.verificarNoBloqueados(idA, idB)` corta con 400 y el mensaje neutro "No podés interactuar con este usuario.";
  - `estaBloqueado(idA, idB)` devuelve `boolean`, si preferís decidir vos qué hacer;
  - mira los dos sentidos, y bloquear no cancela una changa ya asignada.
- **RF40 (premium):** RF43 y RF44 (Felipe, Sprint 11) lo usan.
- **Seguridad (Sprint 13):** hoy `SeguridadConfig` deja `/api/**` en `permitAll`. Cerrarlo afecta los endpoints de los dos, así que se hace coordinado.
