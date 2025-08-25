package com.changaya.changaya_backend.controladores;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RestablecerVistaControlador {

  @GetMapping(value = "/restablecer/{token:.+}", produces = MediaType.TEXT_HTML_VALUE)
  public ResponseEntity<String> vistaPorPath(@PathVariable String token) {
    return render(token);
  }

  @GetMapping(value = "/restablecer", produces = MediaType.TEXT_HTML_VALUE)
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
        "    :root{--vio:#6B2CBF;--cel:#3C9BFF;--gris:#777}\n" +
        "    body{font-family:Arial,Helvetica,sans-serif;background:#f6f7fb;margin:0;padding:24px}\n" +
        "    .card{max-width:520px;margin:0 auto;background:#fff;border-radius:16px;overflow:hidden;box-shadow:0 8px 24px rgba(0,0,0,.08)}\n" +
        "    .head{padding:20px 22px;background:linear-gradient(135deg,var(--vio),var(--cel));color:#fff;text-align:center}\n" +
        "    .head h1{margin:8px 0 6px;font-size:22px}\n" +
        "    .head p{margin:0;font-size:13px;opacity:.95}\n" +
        "    .body{padding:22px}\n" +
        "    label{display:block;margin:12px 0 6px;font-weight:600;color:#333}\n" +
        "    .row{position:relative}\n" +
        "    input[type=password]{width:100%;padding:12px 40px 12px 12px;border:1px solid #ddd;border-radius:10px;font-size:14px;outline:none}\n" +
        "    .toggle{position:absolute;right:10px;top:50%;transform:translateY(-50%);font-size:12px;color:var(--vio);cursor:pointer;user-select:none}\n" +
        "    button{width:100%;margin-top:14px;padding:12px 16px;border:0;border-radius:10px;background:var(--vio);color:#fff;cursor:pointer;font-weight:700}\n" +
        "    button[disabled]{opacity:.6;cursor:not-allowed}\n" +
        "    .muted{color:var(--gris);font-size:12px;margin-top:10px}\n" +
        "    .alert{margin-top:12px;padding:10px 12px;border-radius:10px;font-size:14px}\n" +
        "    .ok{background:#e9f9ef;color:#1b5e20;border:1px solid #a5d6a7}\n" +
        "    .err{background:#ffebee;color:#b71c1c;border:1px solid #ef9a9a}\n" +
        "    /* Medidor de fuerza */\n" +
        "    #meter{height:8px;border-radius:6px;background:#eee;margin-top:8px;overflow:hidden}\n" +
        "    #bar{height:8px;width:0;background:#ef9a9a;transition:width .2s}\n" +
        "  </style>\n" +
        "</head>\n" +
        "<body>\n" +
        "  <div class=\"card\">\n" +
        "    <div class=\"head\">\n" +
        "      <div style=\"font-size:34px\">🔒</div>\n" +
        "      <h1>Restablecer contraseña</h1>\n" +
        "      <p>Elegí una nueva contraseña y repetila para confirmar.</p>\n" +
        "    </div>\n" +
        "    <div class=\"body\">\n" +
        "      <form id=\"form\" action=\"/api/auth/restablecer/__TOKEN__\" method=\"post\">\n" +
        "        <label>Nueva contraseña</label>\n" +
        "        <div class=\"row\">\n" +
        "          <input id=\"p1\" type=\"password\" name=\"nuevaContrasenia\" minlength=\"5\" required>\n" +
        "          <span class=\"toggle\" data-for=\"p1\">mostrar</span>\n" +
        "        </div>\n" +
        "        <!-- Medidor de fuerza -->\n" +
        "        <div id=\"meter\"><div id=\"bar\"></div></div>\n" +
        "        <label>Repetir contraseña</label>\n" +
        "        <div class=\"row\">\n" +
        "          <input id=\"p2\" type=\"password\" minlength=\"5\" required>\n" +
        "          <span class=\"toggle\" data-for=\"p2\">mostrar</span>\n" +
        "        </div>\n" +
        "        <button id=\"btn\" type=\"submit\">Guardar</button>\n" +
        "        <div id=\"msg\" class=\"alert\" style=\"display:none\"></div>\n" +
        "        <p class=\"muted\">El enlace vence a las 24 horas.</p>\n" +
        "      </form>\n" +
        "    </div>\n" +
        "  </div>\n" +
        "  <script>\n" +
        "    const form = document.getElementById('form');\n" +
        "    const btn  = document.getElementById('btn');\n" +
        "    const p1   = document.getElementById('p1');\n" +
        "    const p2   = document.getElementById('p2');\n" +
        "    const msg  = document.getElementById('msg');\n" +
        "    const bar  = document.getElementById('bar');\n" +
        "    document.querySelectorAll('.toggle').forEach(t => t.addEventListener('click', () => {\n" +
        "      const id = t.getAttribute('data-for');\n" +
        "      const inp = document.getElementById(id);\n" +
        "      const isPass = inp.type === 'password';\n" +
        "      inp.type = isPass ? 'text' : 'password';\n" +
        "      t.textContent = isPass ? 'ocultar' : 'mostrar';\n" +
        "    }));\n" +
        "    function show(type, text){\n" +
        "      msg.className = 'alert ' + (type === 'ok' ? 'ok' : 'err');\n" +
        "      msg.textContent = text;\n" +
        "      msg.style.display = 'block';\n" +
        "    }\n" +
        "    // ===== Medidor de fuerza =====\n" +
        "    function strength(s){\n" +
        "      let score = 0;\n" +
        "      if (s.length >= 8) score++;      // longitud\n" +
        "      if (/[A-Z]/.test(s)) score++;    // mayúscula\n" +
        "      if (/[a-z]/.test(s)) score++;    // minúscula\n" +
        "      if (/\\d/.test(s)) score++;      // número\n" +
        "      if (/[^A-Za-z0-9]/.test(s)) score++; // símbolo\n" +
        "      return score; // 0..5\n" +
        "    }\n" +
        "    p1.addEventListener('input', ()=>{\n" +
        "      const sc = strength(p1.value);\n" +
        "      const pct = (sc/5)*100;\n" +
        "      bar.style.width = pct + '%';\n" +
        "      bar.style.background = sc <= 2 ? '#ef9a9a' : (sc == 3 ? '#ffd54f' : '#66bb6a');\n" +
        "    });\n" +
        "    // ===== Envío =====\n" +
        "    form.addEventListener('submit', async (e) => {\n" +
        "      e.preventDefault();\n" +
        "      const v1 = (p1.value||'').trim();\n" +
        "      const v2 = (p2.value||'').trim();\n" +
        "      if(v1.length < 8){ show('err','La contraseña debe tener al menos 5 caracteres.'); return; }\n" +  // <- mantenido tal cual tu mensaje original\n" +
        "      if(v1 !== v2){ show('err','Las contraseñas no coinciden.'); return; }\n" +
        "      btn.disabled = true; show('ok','Actualizando...');\n" +
        "      try{\n" +
        "        const resp = await fetch(form.action, {\n" +
        "          method: 'POST',\n" +
        "          headers: {'Content-Type':'application/x-www-form-urlencoded'},\n" +
        "          body: new URLSearchParams({nuevaContrasenia: v1}).toString()\n" +
        "        });\n" +
        "        const text = await resp.text();\n" +
        "        if(resp.ok && text.toLowerCase().includes('correctamente')){\n" +
        "          show('ok','Contraseña actualizada correctamente. Ya podés iniciar sesión.');\n" +
        "          p1.value=''; p2.value=''; bar.style.width='0%';\n" +
        "        } else {\n" +
        "          show('err', text || 'No se pudo actualizar.');\n" +
        "        }\n" +
        "      } catch(err){\n" +
        "        show('err','Error de red. Intentá de nuevo.');\n" +
        "      } finally {\n" +
        "        btn.disabled = false;\n" +
        "      }\n" +
        "    });\n" +
        "  </script>\n" +
        "</body>\n" +
        "</html>\n";
    html = html.replace("__TOKEN__", token);
    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType("text/html; charset=UTF-8"))
        .body(html);
  }
}
