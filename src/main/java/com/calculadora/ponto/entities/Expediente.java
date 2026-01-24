package com.calculadora.ponto.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Expediente implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    private LocalDate data;
    private LocalTime horaInicioExpediente;
    private LocalTime horaIncioIntervalo;
    private LocalTime horaFimIntervalo;
    private LocalTime horaFimExpediente;

    private Instant criadoQuando;

    @PrePersist
    public void prePersistir() {
        this.criadoQuando = Instant.now();
    }

}
