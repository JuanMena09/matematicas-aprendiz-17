
package co.sena.adso.simulador18capitulos;

import co.sena.adso.simulador18capitulos.controller.SimuladorController;
import co.sena.adso.simulador18capitulos.exception.GlobalExceptionHandler;
import co.sena.adso.simulador18capitulos.service.SimuladorService;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;

import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SimuladorApiTests {

    private MockRestServiceServer servidorFalso;
    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://localhost");

        servidorFalso = MockRestServiceServer
                .bindTo(builder)
                .build();

        SimuladorService service = new SimuladorService(
                builder.build(),
                new ObjectMapper()
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(new SimuladorController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void verificarSolicitudes() {
        servidorFalso.verify();
    }

    // PRUEBA 1: Respuesta HTTP 200
    @Test
    void responde200CuandoLaSimulacionEsCorrecta() throws Exception {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"numero\":3}"))
                .andRespond(withSuccess(
                        "{\"romano\":\"III\"}",
                        MediaType.APPLICATION_JSON
                ));

        mockMvc.perform(post("/api/simulador/capitulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulos": ["El viaje"],
                                    "inicio": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.capitulos[0].numero").value(3))
                .andExpect(jsonPath("$.capitulos[0].romano").value("III"))
                .andExpect(jsonPath("$.capitulos[0].etiqueta")
                        .value("Capítulo III: El viaje"));
    }

    // PRUEBA 2: Respuesta HTTP 400
    @Test
    void responde400SinLlamarAlProveedor() throws Exception {

        mockMvc.perform(post("/api/simulador/capitulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulos": [""],
                                    "inicio": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo")
                        .value("SOLICITUD_INVALIDA"));
    }

    // PRUEBA 3: Respuesta HTTP 422
    @Test
    void responde422CuandoElProveedorRechazaLosDatos() throws Exception {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                    "codigo": "FUERA_DE_RANGO",
                                    "mensaje": "El número está fuera del rango."
                                }
                                """));

        mockMvc.perform(post("/api/simulador/capitulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulos": ["Capítulo especial"],
                                    "inicio": 4000
                                }
                                """))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.codigo")
                        .value("DATOS_RECHAZADOS"))
                .andExpect(jsonPath("$.mensaje")
                        .value("El número está fuera del rango."));
    }

    // PRUEBA 4: Respuesta HTTP 503
    @Test
    void responde503CuandoElProveedorFalla() throws Exception {

        servidorFalso.expect(requestTo(
                        "http://localhost/api/romanos/a-romano"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        mockMvc.perform(post("/api/simulador/capitulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulos": ["Capítulo uno"],
                                    "inicio": 1
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo")
                        .value("PROVEEDOR_NO_DISPONIBLE"));
    }
}
