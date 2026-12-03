package co.sena.adso.simulador18capitulos.dto;

import java.util.List;

public final class SimuladorDtos {

    private SimuladorDtos() {
    }

    public record SimulacionRequest(
            List<String> titulos,
            Long inicio
    ) {}

    public record NumeroRomanoRequest(Long numero) {}

    public record NumeroRomanoResponse(String romano) {}

    public record CapituloResponse(
            Long numero,
            String romano,
            String etiqueta
    ) {}

    public record SimulacionResponse(
            List<CapituloResponse> capitulos
    ) {}

    public record ErrorProveedor(
            String codigo,
            String mensaje
    ) {}

    public record ErrorResponse(
            String codigo,
            String mensaje
    ) {}
}