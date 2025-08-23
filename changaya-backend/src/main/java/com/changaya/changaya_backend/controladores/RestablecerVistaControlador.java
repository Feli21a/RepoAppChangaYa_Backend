package com.changaya.changaya_backend.controladores;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RestablecerVistaControlador {

    // Página pública con el formulario (como la de verificación)
    @GetMapping(value = "/restablecer/{token}", produces = MediaType.TEXT_HTML_VALUE)
    public String vistaRestablecer(@PathVariable String token) {
        return """
<!doctype html>
<html lang="es">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>Restablecer contraseña - ChangaYa</title>
  <style>
    body{font-family:Arial,Helvetica,sans-serif;background:#f6f7fb;margin:0;padding:24px;}
    .card{max-width:520px;margin:0 auto;background:#fff;border-radius:12px;padding:24px;
          box-shadow:0 8px 24px rgba(0,0,0,.08);}
    h1{margin-top:0;color:#6B2CBF}
    label{display:block;margin:16px 0 8px}
    input{width:100%;padding:10px;border:1px solid #ccc;border-radius:8px}
    button{margin-top:12px;padding:12px 16px;border:0;border-radius:8px;background:#6B2CBF;color:#fff;cursor:pointer}
    .muted{color:#777;font-size:12px;margin-top:12px}
  </style>
</head>
<body>
  <div class="card">
    <h1>Restablecer contraseña</h1>
    <form method="post" action="/api/auth/restablecer/%s">
      <label>Nueva contraseña</label>
      <input type="password" name="nuevaContrasenia" minlength="8" required>
      <button type="submit">Guardar</button>
      <p class="muted">El enlace vence a las 24 horas.</p>
    </form>
  </div>
</body>
</html>
""".formatted(token);
    }
}
