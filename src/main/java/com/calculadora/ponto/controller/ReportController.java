package com.calculadora.ponto.controller;

import com.calculadora.ponto.dto.ReportDTO;
import com.calculadora.ponto.services.HoraService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("funcionarios/{funcionarioId}/report")
public class ReportController {
    private final HoraService horaService;

    public ReportController(HoraService horaService) {
        this.horaService = horaService;
    }

    @GetMapping
    public ReportDTO report(@PathVariable Long funcionarioId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate from,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return horaService.calcularPeriodo(funcionarioId, from, to);
    }
}
