package co.sena.adso.simulador18capitulos.controller;

import co.sena.adso.simulador18capitulos.dto.SimuladorDtos.SimulacionRequest;
import co.sena.adso.simulador18capitulos.dto.SimuladorDtos.SimulacionResponse;
import co.sena.adso.simulador18capitulos.service.SimuladorService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulador")
public class SimuladorController {

    private final SimuladorService service;

    public SimuladorController(SimuladorService service) {
        this.service = service;
    }

    @PostMapping("/capitulos")
    public SimulacionResponse simular(
            @RequestBody SimulacionRequest request) {

        return service.simular(request);
    }
}