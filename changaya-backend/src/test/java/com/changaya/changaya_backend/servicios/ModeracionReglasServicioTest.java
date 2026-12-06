package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.changaya.changaya_backend.DTOs.IA.ErrorIA;
import com.changaya.changaya_backend.DTOs.IA.RespuestaIA;
import com.changaya.changaya_backend.apis.ChatGPTClient;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;

/** Reglas de respaldo para validar una changa sin IA. */
class ModeracionReglasServicioTest {

    private static final List<Rubro> RUBROS = new ArrayList<>();
    static {
        String[] nombres = { "Electricista", "Plomero", "Pintor", "Jardinero", "Carpintero", "Gasista",
                "Albañil", "Cerrajero", "Técnico en electrodomésticos", "Técnico en informática", "Mudanzas",
                "Limpieza", "Niñera", "Cuidado de adultos mayores", "Peluquero/Estilista", "Cocinero", "Otros" };
        long id = 1;
        for (String nombre : nombres) {
            RUBROS.add(new Rubro(id++, nombre, ""));
        }
    }

    private static RespuestaIA validar(String titulo, String descripcion, String rubro) {
        return ModeracionReglasServicio.validar(RUBROS, titulo, descripcion, rubro);
    }

    private static List<String> codigos(RespuestaIA r) {
        return r.getErrores().stream().map(ErrorIA::getCodigo).toList();
    }

    @Test
    void unaChangaCoherenteSePublica() {
        RespuestaIA r = validar("Cortar el pasto", "Jardín de 50 m2 en Pocitos", "Jardinero");
        assertTrue(r.isValido());
        assertTrue(r.getErrores().isEmpty());
    }

    @Test
    void elRubroQueClaramenteNoCorrespondeSeRechaza() {
        RespuestaIA r = validar("Cortar el pasto", "Y podar dos árboles", "Plomero");
        assertFalse(r.isValido());
        assertEquals(List.of("RUBRO_INCORRECTO"), codigos(r));
        assertEquals("rubro", r.getErrores().get(0).getCampo());
        assertTrue(r.getErrores().get(0).getMensaje().contains("Jardinero"));
    }

    @Test
    void siNoEstaClaroNoSeBloquea() {
        // Límite conocido: sin palabras de ningún rubro pasa. Esto solo lo frena la IA.
        assertTrue(validar("Tengo un problema donde lavo los platos", "", "Jardinero").isValido());
        assertTrue(validar("Ayuda en casa", "Es algo rápido", "Jardinero").isValido());
        // El elegido tiene al menos una palabra a favor: no se discute.
        assertTrue(validar("Cambiar la llave de luz", "", "Electricista").isValido());
        // "Otros" es comodín.
        assertTrue(validar("Arreglar canilla", "", "Otros").isValido());
    }

    @Test
    void insultosYVulgaridadesSeRechazan() {
        RespuestaIA r = validar("Necesito un boludo", "que venga a la mierda de casa", "Limpieza");
        assertFalse(r.isValido());
        assertEquals(List.of("VULGARIDAD", "VULGARIDAD"), codigos(r));
        assertFalse(validar("Hacer CACA", "", "Limpieza").isValido());
    }

    @Test
    void tituloMuyCorto() {
        assertEquals(List.of("INVALIDO_CORTO"), codigos(validar("Hola", "Necesito pintar", "Pintor")));
    }

    @Test
    void conLaIaApagadaValidanLasReglas() {
        RubroRepositorio repo = mock(RubroRepositorio.class);
        when(repo.findAll()).thenReturn(RUBROS);
        ChatGPTClient cliente = mock(ChatGPTClient.class);
        ModeracionServicioIA moderacion = new ModeracionServicioIA(cliente, new ModeracionReglasServicio(repo));

        assertFalse(moderacion.validarChanga("Cortar el pasto", "", "Plomero").isValido());
        assertTrue(moderacion.validarChanga("Cortar el pasto", "", "Jardinero").isValido());
        verify(cliente, never()).enviarPrompt(anyString());
    }

    @Test
    void conLaIaPrendidaSiOpenAiFallaQuedanLasReglas() {
        RubroRepositorio repo = mock(RubroRepositorio.class);
        when(repo.findAll()).thenReturn(RUBROS);
        ChatGPTClient cliente = mock(ChatGPTClient.class);
        when(cliente.enviarPrompt(anyString())).thenReturn("Error: Demasiadas peticiones a la API de OpenAI.");
        ModeracionServicioIA moderacion = new ModeracionServicioIA(cliente, new ModeracionReglasServicio(repo));
        ReflectionTestUtils.setField(moderacion, "iaHabilitada", true);

        assertTrue(moderacion.validarChanga("Cortar el pasto", "", "Jardinero").isValido());
        // Lo que frenan las reglas ni siquiera llega a OpenAI.
        assertFalse(moderacion.validarChanga("Cortar el pasto", "", "Plomero").isValido());
        verify(cliente, org.mockito.Mockito.times(1)).enviarPrompt(anyString());
    }
}
