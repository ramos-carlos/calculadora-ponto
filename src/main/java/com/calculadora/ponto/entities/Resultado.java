package com.calculadora.ponto.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "tb_resultado")
public class Resultado implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long funcionarioId;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private Long totalHorasTrabalhadas;
    private Long totalHorasExtras;
    private Long totalHorasExtrasNoturnas;
    private Instant criadoQuando;

    @PrePersist
    public void prePersistir() {
        this.criadoQuando = Instant.now();
    }
}
