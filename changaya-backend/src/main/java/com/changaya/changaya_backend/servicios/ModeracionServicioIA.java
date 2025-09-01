package com.changaya.changaya_backend.servicios;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.apis.ChatGPTClient;

@Service
public class ModeracionServicioIA {

    private final ChatGPTClient chatGPTClient;

    public ModeracionServicioIA(ChatGPTClient chatGPTClient) {
        this.chatGPTClient = chatGPTClient;
    }

    public String validarChanga(String titulo, String descripcion, String rubro) {
        String prompt = """
            Actúa como moderador de contenido para una aplicación de changas (trabajos domésticos y servicios).

            Verifica lo siguiente:
            1. Que el título y la descripción sean coherentes, respetuosos y representen una necesidad real (ej: cortar pasto, arreglar una canilla).
            2. Que el rubro seleccionado corresponda a la necesidad (ej: si el usuario pide cortar pasto, el rubro debe ser 'Jardinero').
            3. No se permiten insultos, contenido irrelevante o estilo de redes sociales.

            Si todo está correcto responde SOLO con: 
            'VALIDO'

            Si no, responde SOLO con un mensaje de error explicando qué está mal (ej: "El rubro no coincide con la solicitud", "El contenido no es coherente", etc.).

            Datos a validar:
            - Título: %s
            - Descripción: %s
            - Rubro: %s
            """.formatted(titulo, descripcion, rubro);

        return chatGPTClient.enviarPrompt(prompt);
    }
}
