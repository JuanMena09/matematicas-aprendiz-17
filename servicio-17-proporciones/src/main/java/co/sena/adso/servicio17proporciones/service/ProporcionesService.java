package co.sena.adso.servicio17proporciones.service;

import co.sena.adso.servicio17proporciones.dto.ProporcionesDto.ReglaDeTresRequest;
import co.sena.adso.servicio17proporciones.dto.ProporcionesDto.RepartoRequest;
import co.sena.adso.servicio17proporciones.exception.ContratoException;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class ProporcionesService {

    // REGLA DE TRES
    public BigDecimal calcularReglaDeTres(ReglaDeTresRequest request) {

        if (request == null ||
                request.a() == null ||
                request.b() == null ||
                request.c() == null ||
                request.tipo() == null) {

            throw new ContratoException(
                    "SOLICITUD_INVALIDA",
                    "Todos los campos son obligatorios."
            );
        }

        if (!request.tipo().equals("DIRECTA") &&
                !request.tipo().equals("INVERSA")) {

            throw new ContratoException(
                    "TIPO_INVALIDO",
                    "El tipo debe ser DIRECTA o INVERSA."
            );
        }

        BigDecimal divisor = request.tipo().equals("DIRECTA")
                ? request.a()
                : request.c();

        if (divisor.compareTo(BigDecimal.ZERO) == 0) {
            throw new ContratoException(
                    "DIVISION_POR_CERO",
                    "No se puede dividir entre cero."
            );
        }

        BigDecimal resultado;

        if (request.tipo().equals("DIRECTA")) {

            resultado = request.b()
                    .multiply(request.c())
                    .divide(divisor, 4, RoundingMode.HALF_UP);

        } else {

            resultado = request.a()
                    .multiply(request.b())
                    .divide(divisor, 4, RoundingMode.HALF_UP);
        }

        return resultado;
    }

    // REPARTO PROPORCIONAL
    public List<Long> calcularReparto(RepartoRequest request) {

        if (request == null ||
                request.total() == null ||
                request.partes() == null) {

            throw new ContratoException(
                    "SOLICITUD_INVALIDA",
                    "Los campos total y partes son obligatorios."
            );
        }

        long total = request.total();

        if (total < 0 || total > 1_000_000_000_000L) {
            throw new ContratoException(
                    "FUERA_DE_RANGO",
                    "El total debe estar entre 0 y 1000000000000."
            );
        }

        List<BigDecimal> partes = request.partes();

        if (partes.isEmpty() || partes.size() > 50) {
            throw new ContratoException(
                    "PARTE_INVALIDA",
                    "Debe haber entre 1 y 50 partes."
            );
        }

        if (partes.stream().anyMatch(p -> p == null)) {
            throw new ContratoException(
                    "SOLICITUD_INVALIDA",
                    "Todas las partes deben ser números."
            );
        }

        if (partes.stream().anyMatch(
                p -> p.compareTo(BigDecimal.ZERO) <= 0)) {

            throw new ContratoException(
                    "PARTE_INVALIDA",
                    "Todas las partes deben ser mayores que cero."
            );
        }

        BigDecimal sumaPartes = partes.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Long> montos = new ArrayList<>();
        List<Residuo> residuos = new ArrayList<>();

        long sumaMontos = 0;

        for (int i = 0; i < partes.size(); i++) {

            BigDecimal numerador = BigDecimal.valueOf(total)
                    .multiply(partes.get(i));

            BigDecimal montoBase = numerador
                    .divideToIntegralValue(sumaPartes);

            long monto = montoBase.longValueExact();

            BigDecimal residuo = numerador.remainder(sumaPartes);

            montos.add(monto);
            sumaMontos += monto;

            residuos.add(new Residuo(i, residuo));
        }

        // Ordenar residuos de mayor a menor.
        // En caso de empate, gana la posición anterior.
        residuos.sort(
                Comparator.comparing(
                        Residuo::valor,
                        Comparator.reverseOrder()
                ).thenComparingInt(Residuo::indice)
        );

        // Distribuir los pesos que sobraron.
        long sobrante = total - sumaMontos;

        for (int i = 0; i < sobrante; i++) {

            int posicion = residuos.get(i).indice();

            montos.set(
                    posicion,
                    montos.get(posicion) + 1
            );
        }

        return montos;
    }

    // Representa el residuo de cada participante.
    private record Residuo(
            int indice,
            BigDecimal valor
    ) {}
}