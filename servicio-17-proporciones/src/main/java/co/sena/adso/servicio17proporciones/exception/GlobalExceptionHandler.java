package co.sena.adso.servicio17proporciones.exception;

import co.sena.adso.servicio17proporciones.dto.ProporcionesDto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ContratoException.class)
    public ResponseEntity<ErrorResponse> manejarErrorContrato(
            ContratoException ex) {

        ErrorResponse respuesta = new ErrorResponse(
                ex.getCodigo(),
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarSolicitudInvalida(
            HttpMessageNotReadableException ex) {

        ErrorResponse respuesta = new ErrorResponse(
                "SOLICITUD_INVALIDA",
                "La solicitud contiene campos faltantes o tipos de datos incorrectos."
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuesta);
    }
}