package com.changaya.changaya_backend.controladores;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class RestablecerVistaControlador {

  @GetMapping(value = "/restablecer/{token:.+}")
  public ResponseEntity<String> vistaPorPath(@PathVariable String token) {
    return render(token);
  }

  @GetMapping(value = "/restablecer")
  public ResponseEntity<String> vistaPorQuery(@RequestParam("token") String token) {
    return render(token);
  }

  private ResponseEntity<String> render(String token) {
    String html =
        "<!doctype html>\n" +
        "<html lang=\"es\">\n" +
        "<head>\n" +
        "  <meta charset=\"utf-8\">\n" +
        "  <meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">\n" +
        "  <title>Restablecer contraseña - ChangaYa</title>\n" +
        "  <style>\n" +
        "    body{font-family:Arial,Helvetica,sans-serif;background:#f6f7fb;margin:0;padding:24px;}\n" +
        "    .card{max-width:520px;margin:0 auto;background:#fff;border-radius:12px;padding:24px;box-shadow:0 8px 24px rgba(0,0,0,.08);}\n" +
        "    h1{margin-top:0;color:#6B2CBF}\n" +
        "    label{display:block;margin:16px 0 8px}\n" +
        "    input{width:100%;padding:10px;border:1px solid #ccc;border-radius:8px}\n" +
        "    button{margin-top:12px;padding:12px 16px;border:0;border-radius:8px;background:#6B2CBF;color:#fff;cursor:pointer}\n" +
        "    .muted{color:#777;font-size:12px;margin-top:12px}\n" +
        "  </style>\n" +
        "</head>\n" +
        "<body>\n" +
        "  <div class=\"card\">\n" +
        "    <h1>Restablecer contraseña</h1>\n" +
        "    <form method=\"post\" action=\"/api/auth/restablecer/__TOKEN__\">\n" +
        "      <label>Nueva contraseña</label>\n" +
        "      <input type=\"password\" name=\"nuevaContrasenia\" minlength=\"8\" required>\n" +
        "      <button type=\"submit\">Guardar</button>\n" +
        "      <p class=\"muted\">El enlace vence a las 24 horas.</p>\n" +
        "    </form>\n" +
        "  </div>\n" +
        "</body>\n" +
        "</html>\n";
    html = html.replace("__TOKEN__", token);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType("text/html; charset=UTF-8"))
        .body(html);
  }
}
