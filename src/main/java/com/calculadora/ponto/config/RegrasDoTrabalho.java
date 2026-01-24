package com.calculadora.ponto.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Component
@ConfigurationProperties(prefix = "regra")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegrasDoTrabalho {

    private int maximoHorasProDia = 8;
    private int maximoHorasPorSemana = 44;
    private int horaExtra = 50;
    private int horaExtraNoturna = 20;
    private int extraNoturna = 70;
    private String noturnoInicio = "22:00";
    private String noturnoFim = "05:00";
    private int tempoIntervalo = 30;

    public LocalTime getNightStartAsTime() {
        return LocalTime.parse(noturnoInicio);
    }

    public LocalTime getNightEndAsTime() {
        return LocalTime.parse(noturnoFim);
    }
}
