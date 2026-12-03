package co.sena.adso.servicio17proporciones.controller;

import co.sena.adso.servicio17proporciones.dto.ProporcionesDto.*;
import co.sena.adso.servicio17proporciones.service.ProporcionesService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proporciones")
public class ProporcionesController {

    private final ProporcionesService service;

    public ProporcionesController(ProporcionesService service) {
        this.service = service;
    }

    // Endpoint para regla de tres
    @PostMapping("/regla-de-tres")
    public ReglaDeTresResponse reglaDeTres(
            @RequestBody ReglaDeTresRequest request) {

        return new ReglaDeTresResponse(
                service.calcularReglaDeTres(request)
        );
    }

    // Endpoint para reparto proporcional
    @PostMapping("/reparto")
    public RepartoResponse reparto(
            @RequestBody RepartoRequest request) {

        List<Long> montos = service.calcularReparto(request);

        return new RepartoResponse(montos);
    }
}