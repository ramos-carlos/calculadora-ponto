package com.calculadora.ponto.repository;

import com.calculadora.ponto.entities.Resultado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoRepository extends JpaRepository<Resultado, Long> {
}
