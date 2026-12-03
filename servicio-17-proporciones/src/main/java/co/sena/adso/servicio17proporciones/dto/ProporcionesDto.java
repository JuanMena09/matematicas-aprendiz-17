package co.sena.adso.servicio17proporciones.dto;

import java.math.BigDecimal;
import java.util.List;

public final class ProporcionesDto {

    private ProporcionesDto() {
    }

    // Datos que recibe la regla de tres
    public record ReglaDeTresRequest(
            BigDecimal a,
            BigDecimal b,
            BigDecimal c,
            String tipo
    ) {}

    // Resultado de la regla de tres
    public record ReglaDeTresResponse(
            BigDecimal resultado
    ) {}

    // Datos que recibe el reparto
    public record RepartoRequest(
            Long total,
            List<BigDecimal> partes
    ) {}

    // Resultado del reparto
    public record RepartoResponse(
            List<Long> montos
    ) {}

    // Estructura de los errores
    public record ErrorResponse(
            String codigo,
            String mensaje
    ) {}
}