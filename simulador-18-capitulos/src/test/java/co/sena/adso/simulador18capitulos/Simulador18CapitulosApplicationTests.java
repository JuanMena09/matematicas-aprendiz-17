
package co.sena.adso.simulador18capitulos;

import co.sena.adso.simulador18capitulos.dto.SimuladorDtos.*;
import co.sena.adso.simulador18capitulos.exception.SimuladorException;
import co.sena.adso.simulador18capitulos.service.SimuladorService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class Simulador18CapitulosApplicationTests {

    private MockRestServiceServer servidorFalso;
    private SimuladorService service;

    @BeforeEach
    void configurar() {

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://localhost");

        servidorFalso = MockRestServiceServer
                .bindTo(builder)
                .build();

        service = new SimuladorService(
                builder.build(),
                new ObjectMapper()
        );
    }

    @AfterEach
    void verificarSolicitudes() {
        servidorFalso.verify();
    }

    // PRUEBA 1: Simulación de varios capítulos
    @Test
    void simularCapitulosCorrectamente() {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"numero\":3}"))
                .andRespond(withSuccess(
                        "{\"romano\":\"III\"}",
                        MediaType.APPLICATION_JSON
                ));

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"numero\":4}"))
                .andRespond(withSuccess(
                        "{\"romano\":\"IV\"}",
                        MediaType.APPLICATION_JSON
                ));

        SimulacionResponse respuesta = service.simular(
                new SimulacionRequest(
                        List.of("El viaje", "La tormenta"),
                        3L
                )
        );

        assertEquals(2, respuesta.capitulos().size());

        assertEquals("III", respuesta.capitulos().get(0).romano());
        assertEquals(
                "Capítulo III: El viaje",
                respuesta.capitulos().get(0).etiqueta()
        );

        assertEquals("IV", respuesta.capitulos().get(1).romano());
    }

    // PRUEBA 2: Inicio predeterminado en 1
    @Test
    void inicioPredeterminado() {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andExpect(content().json("{\"numero\":1}"))
                .andRespond(withSuccess(
                        "{\"romano\":\"I\"}",
                        MediaType.APPLICATION_JSON
                ));

        SimulacionResponse respuesta = service.simular(
                new SimulacionRequest(
                        List.of("Introducción"),
                        null
                )
        );

        assertEquals(1L, respuesta.capitulos().get(0).numero());
        assertEquals("I", respuesta.capitulos().get(0).romano());
    }

    // PRUEBA 3: Rechazar títulos vacíos
    @Test
    void rechazarTitulosVacios() {

        SimuladorException error = assertThrows(
                SimuladorException.class,
                () -> service.simular(
                        new SimulacionRequest(
                                List.of(""),
                                1L
                        )
                )
        );

        assertEquals("SOLICITUD_INVALIDA", error.getCodigo());
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    // PRUEBA 4: El proveedor responde 400
    @Test
    void proveedorRechazaLosDatos() {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                  "codigo": "FUERA_DE_RANGO",
                                  "mensaje": "El número debe estar entre 1 y 3999."
                                }
                                """));

        SimuladorException error = assertThrows(
                SimuladorException.class,
                () -> service.simular(
                        new SimulacionRequest(
                                List.of("Capítulo uno"),
                                4000L
                        )
                )
        );

        assertEquals("DATOS_RECHAZADOS", error.getCodigo());
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, error.getStatus());

        assertEquals(
                "El número debe estar entre 1 y 3999.",
                error.getMessage()
        );
    }

    // PRUEBA 5: El proveedor responde con error 500
    @Test
    void proveedorNoDisponible() {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andRespond(withServerError());

        SimuladorException error = assertThrows(
                SimuladorException.class,
                () -> service.simular(
                        new SimulacionRequest(
                                List.of("Capítulo uno"),
                                1L
                        )
                )
        );

        assertEquals(
                "PROVEEDOR_NO_DISPONIBLE",
                error.getCodigo()
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatus());
    }
}
