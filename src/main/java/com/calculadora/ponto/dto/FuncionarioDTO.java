package com.calculadora.ponto.dto;

import jakarta.validation.constraints.NotBlank;

public class FuncionarioDTO {

    @NotBlank
    public String nome;
}
