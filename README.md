# RepoChangaYa_Backend

## Versiones

| Herramienta | Versión |
|---|---|
| Java (JDK) | 21 |
| Spring Boot | 3.5.16 |
| Maven | 3.9.16 (incluido con `mvnw`, no hace falta instalarlo) |
| PostgreSQL | 18 |

## Levantar el backend

1. Crear la base `changaya_db` en PostgreSQL. El usuario y la contraseña son los de `application.properties`; las tablas las crea Hibernate solo.
2. Definir la variable de entorno `OPENAI_API_KEY` (sin ella el backend no arranca).
3. Desde `changaya-backend`:

```
./mvnw spring-boot:run
```

Queda escuchando en `http://<IP-de-tu-PC>:8080`. Para que el celular llegue, el puerto 8080 tiene que estar abierto en el firewall (red privada).

## Ramas

`feature/...` → `develop` → `main` → `prod`

- Cada tarea se hace en su propia rama, creada desde `develop`.
- `develop` integra el trabajo del sprint.
- `main` es la versión estable.
- `prod` es la versión de entrega.
