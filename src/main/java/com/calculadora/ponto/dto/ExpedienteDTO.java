package com.calculadora.ponto.dto;

import jakarta.validation.constraints.NotNull;

public class ExpedienteDTO {

    @NotNull
    public String data; //yyyy-MM-dd
    @NotNull
    public String horaInicioExpediente;
    public String horaIncioIntervalo;
    public String horaFimIntervalo;
    @NotNull
    public String horaFimExpediente;
}
