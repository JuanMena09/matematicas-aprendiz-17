package co.sena.adso.simulador18capitulos.exception;

import co.sena.adso.simulador18capitulos.dto.SimuladorDtos.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SimuladorException.class)
    public ResponseEntity<ErrorResponse> manejarError(
            SimuladorException ex) {

        ErrorResponse respuesta = new ErrorResponse(
                ex.getCodigo(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(ex.getStatus())
                .body(respuesta);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarSolicitudInvalida(
            HttpMessageNotReadableException ex) {

        ErrorResponse respuesta = new ErrorResponse(
                "SOLICITUD_INVALIDA",
                "La solicitud contiene campos faltantes o tipos incorrectos."
        );

        return ResponseEntity.badRequest().body(respuesta);
    }
}