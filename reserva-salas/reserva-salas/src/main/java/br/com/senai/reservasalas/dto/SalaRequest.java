package br.com.senai.reservasalas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// O que o cliente ENVIA. Não tem id: quem gera é o banco.
public record SalaRequest(
        @NotBlank(message = "nome é obrigatório")
        String nome,

        @NotBlank(message = "localizacao é obrigatória")
        String localizacao,

        @NotNull(message = "capacidade é obrigatória")
        @Positive(message = "capacidade deve ser maior que zero")
        Integer capacidade,

        @NotNull(message = "ativa é obrigatório")
        Boolean ativa
) {
}
