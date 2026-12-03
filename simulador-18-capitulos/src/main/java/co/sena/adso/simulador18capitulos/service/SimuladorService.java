package co.sena.adso.simulador18capitulos.service;

import co.sena.adso.simulador18capitulos.dto.SimuladorDtos.*;
import co.sena.adso.simulador18capitulos.exception.SimuladorException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class SimuladorService {

    private final RestClient romanoRestClient;
    private final ObjectMapper objectMapper;

    public SimuladorService(
            RestClient romanoRestClient,
            ObjectMapper objectMapper) {

        this.romanoRestClient = romanoRestClient;
        this.objectMapper = objectMapper;
    }

    public SimulacionResponse simular(SimulacionRequest request) {

        validarSolicitud(request);

        long inicio = request.inicio() == null ? 1L : request.inicio();

        List<CapituloResponse> capitulos = new ArrayList<>();

        for (int i = 0; i < request.titulos().size(); i++) {

            long numero;

            try {
                numero = Math.addExact(inicio, i);
            } catch (ArithmeticException ex) {
                throw new SimuladorException(
                        HttpStatus.BAD_REQUEST,
                        "SOLICITUD_INVALIDA",
                        "El número del capítulo está fuera del rango permitido."
                );
            }

            String romano = convertirARomano(numero);
            String titulo = request.titulos().get(i);

            String etiqueta = "Capítulo " + romano + ": " + titulo;

            capitulos.add(
                    new CapituloResponse(numero, romano, etiqueta)
            );
        }

        return new SimulacionResponse(capitulos);
    }

    private void validarSolicitud(SimulacionRequest request) {

        if (request == null || request.titulos() == null) {
            throw solicitudInvalida();
        }

        List<String> titulos = request.titulos();

        if (titulos.isEmpty() || titulos.size() > 50) {
            throw solicitudInvalida();
        }

        for (String titulo : titulos) {

            if (titulo == null || titulo.isBlank()) {
                throw solicitudInvalida();
            }
        }
    }

    private String convertirARomano(long numero) {

        try {

            NumeroRomanoResponse respuesta = romanoRestClient.post()
                    .uri("/api/romanos/a-romano")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new NumeroRomanoRequest(numero))
                    .retrieve()

                    // El proveedor rechazó los datos.
                    .onStatus(
                            status -> status.value() == 400,
                            (request, response) -> {

                                try {
                                    ErrorProveedor error = objectMapper.readValue(
                                            response.getBody(),
                                            ErrorProveedor.class
                                    );

                                    String mensaje = error.mensaje() == null
                                            ? "El proveedor rechazó los datos."
                                            : error.mensaje();

                                    throw new SimuladorException(
                                            HttpStatus.UNPROCESSABLE_ENTITY,
                                            "DATOS_RECHAZADOS",
                                            mensaje
                                    );

                                } catch (IOException ex) {

                                    throw proveedorNoDisponible();
                                }
                            }
                    )

                    // El proveedor respondió con error 5xx.
                    .onStatus(
                            HttpStatusCode::is5xxServerError,
                            (request, response) -> {
                                throw proveedorNoDisponible();
                            }
                    )

                    // Cualquier otro error HTTP no definido.
                    .onStatus(
                            HttpStatusCode::isError,
                            (request, response) -> {
                                throw proveedorNoDisponible();
                            }
                    )

                    .body(NumeroRomanoResponse.class);

            if (respuesta == null ||
                    respuesta.romano() == null ||
                    respuesta.romano().isBlank()) {

                throw proveedorNoDisponible();
            }

            return respuesta.romano();

        } catch (SimuladorException ex) {
            throw ex;

        } catch (RestClientException ex) {

            throw proveedorNoDisponible();
        }
    }

    private SimuladorException solicitudInvalida() {

        return new SimuladorException(
                HttpStatus.BAD_REQUEST,
                "SOLICITUD_INVALIDA",
                "Debe enviar entre 1 y 50 títulos no vacíos."
        );
    }

    private SimuladorException proveedorNoDisponible() {

        return new SimuladorException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "PROVEEDOR_NO_DISPONIBLE",
                "El servicio de matemáticas no respondió."
        );
    }
}