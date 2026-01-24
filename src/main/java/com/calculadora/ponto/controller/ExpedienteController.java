package com.calculadora.ponto.controller;

import com.calculadora.ponto.dto.ExpedienteDTO;
import com.calculadora.ponto.entities.Expediente;
import com.calculadora.ponto.services.HoraService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("funcionarios/{funcionarioId}/entrada")
public class ExpedienteController {
    private final HoraService horaService;

    public ExpedienteController(HoraService horaService) {
        this.horaService = horaService;
    }

    @PostMapping
    public ResponseEntity<Expediente> criar (@PathVariable Long funcionarioId, @Valid @RequestBody ExpedienteDTO dto) {
        Expediente salvo = horaService.criarExpediente(funcionarioId, dto);
        return ResponseEntity.status(201).body(salvo);
    }

    @GetMapping
    public List<Expediente> buscar (@PathVariable Long funcionarioId,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return horaService.findEntradas(funcionarioId, from, to);
    }
}
