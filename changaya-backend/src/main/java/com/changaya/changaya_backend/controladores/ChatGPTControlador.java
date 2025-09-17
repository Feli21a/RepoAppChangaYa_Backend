package com.changaya.changaya_backend.controladores;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.IA.RespuestaIA;
import com.changaya.changaya_backend.apis.ChatGPTClient;
import com.changaya.changaya_backend.servicios.ModeracionServicioIA;

@RestController
@RequestMapping("/api/chatgpt")
@CrossOrigin(origins = "*")
public class ChatGPTControlador {

    private final ChatGPTClient chatGPTClient;
    private final ModeracionServicioIA moderacionServicio;

    // Inyectamos ambos servicios
    public ChatGPTControlador(ChatGPTClient chatGPTClient, ModeracionServicioIA moderacionServicio) {
        this.chatGPTClient = chatGPTClient;
        this.moderacionServicio = moderacionServicio;
    }

    // Endpoint de test (puede quedar)
    @GetMapping("/test")
    public ResponseEntity<String> testIA(@RequestParam String prompt) {
        String respuesta = chatGPTClient.enviarPrompt(prompt);
        return ResponseEntity.ok(respuesta);
    }

    // Endpoint de validación de changas
    @GetMapping("/validar-changa")
    public ResponseEntity<RespuestaIA> validarChanga(
            @RequestParam String titulo,
            @RequestParam String descripcion,
            @RequestParam String rubro) {
        RespuestaIA resultado = (RespuestaIA) moderacionServicio.validarChanga(titulo, descripcion, rubro);
        return ResponseEntity.ok(resultado);
    }

}
