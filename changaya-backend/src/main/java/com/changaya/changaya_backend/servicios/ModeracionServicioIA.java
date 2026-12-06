package com.changaya.changaya_backend.servicios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.IA.RespuestaIA;
import com.changaya.changaya_backend.apis.ChatGPTClient;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ModeracionServicioIA {

    private final ChatGPTClient chatGPTClient;
    private final ModeracionReglasServicio reglas;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${ia.habilitada:false}")
    private boolean iaHabilitada;

    public ModeracionServicioIA(ChatGPTClient chatGPTClient, ModeracionReglasServicio reglas) {
        this.chatGPTClient = chatGPTClient;
        this.reglas = reglas;
    }

    public RespuestaIA validarChanga(String titulo, String descripcion, String rubro) {
        // Primero las reglas de respaldo (gratis): insultos, título corto y rubro
        // que claramente no corresponde. Si fallan, no hace falta llamar a la IA.
        // Con la IA apagada son la única validación (antes se aprobaba todo).
        RespuestaIA porReglas = reglas.validar(titulo, descripcion, rubro);
        if (!porReglas.isValido() || !iaHabilitada) {
            return porReglas;
        }

        String prompt = """
            Actúa como moderador de contenido de una aplicación de "changa" (trabajos y servicios del hogar).

            ### Rubros válidos:
            - Electricista
            - Plomero
            - Pintor
            - Jardinero
            - Carpintero
            - Gasista
            - Albañil
            - Cerrajero
            - Técnico en electrodomésticos
            - Técnico en informática
            - Mudanzas
            - Limpieza
            - Niñera
            - Cuidado de adultos mayores
            - Peluquero/Estilista
            - Cocinero
            - Transporte
            - Mecánico
            - Tapicero
            - Otros (⚠️ SOLO si corresponde a un servicio doméstico/laboral real y no encaja en las categorías anteriores).

            ### Reglas de validación:
            1. El título y la descripción deben representar una necesidad real de servicio relacionado con los rubros listados.  
               - Ejemplo válido en "Otros": "Necesito alguien que me ayude a instalar un ventilador de techo".  
               - Ejemplo inválido en "Otros": "Necesito novia", "Quiero hacer caca".  
               - Otros NO puede usarse para necesidades personales, emocionales, médicas, sexuales o fisiológicas.  
            2. El título debe ser coherente, con al menos 5 caracteres y sin palabras absurdas.  
            3. La descripción debe dar contexto claro y estar alineada al título.  
            4. El rubro debe coincidir con la necesidad descrita.  
            5. Está prohibido: insultos, vulgaridades, contenido sexual, solicitudes personales, pedidos fuera del ámbito laboral o doméstico.  

            ### Formato de respuesta:
            Responde SIEMPRE en JSON con la siguiente estructura:

            {
              "valido": true|false,
              "errores": [
                {
                  "campo": "titulo|descripcion|rubro|general",
                  "codigo": "INVALIDO_CORTO|RUBRO_INCORRECTO|IRRELEVANTE|VULGARIDAD|FUERA_DE_DOMINIO",
                  "mensaje": "Explicación clara del error"
                }
              ]
            }

            ### Ejemplos:
            - Título: "Necesito novia", Descripción: "Quiero alguien que tenga hijos" → 
              {"valido": false, "errores": [{"campo": "general", "codigo": "FUERA_DE_DOMINIO", "mensaje": "La solicitud es personal y no corresponde a un servicio doméstico"}]}

            - Título: "Quiero hacer caca", Descripción: "Necesito alguien que venga a limpiar la casa" → 
              {"valido": false, "errores": [{"campo": "titulo", "codigo": "IRRELEVANTE", "mensaje": "El título no corresponde a un servicio válido"}]}

            - Título: "Ayuda con armado de mueble", Descripción: "Necesito alguien que arme un ropero nuevo", Rubro: "Otros" → 
              {"valido": true, "errores": []}

            ### Datos a validar:
            - Título: %s
            - Descripción: %s
            - Rubro: %s
            """.formatted(titulo, descripcion, rubro);

        String rawResponse = chatGPTClient.enviarPrompt(prompt);

        try {
            return mapper.readValue(rawResponse, RespuestaIA.class);
        } catch (Exception e) {
            // OpenAI falló (sin crédito, demasiados pedidos, caído) o no devolvió
            // JSON: quedan las reglas, que ya pasaron. Antes se bloqueaba la
            // publicación con "Error procesando la respuesta de la IA".
            return porReglas;
        }

    }
}
