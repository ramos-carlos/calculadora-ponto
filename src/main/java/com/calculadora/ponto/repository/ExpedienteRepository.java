package com.calculadora.ponto.repository;

import com.calculadora.ponto.entities.Expediente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpedienteRepository extends JpaRepository<Expediente, Long> {

    List<Expediente> findByFuncionarioIdAndDataBetweenOrderByData(
            Long funcionarioId,
            LocalDate from,
            LocalDate to
    );

    List<Expediente> findByFuncionarioIdAndData(
            Long funcionarioId,
            LocalDate data
    );
}
