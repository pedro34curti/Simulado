package br.com.senai.reservasalas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

// Usado no POST e no PUT. A sala chega só pelo id (salaId).
// Status NÃO vem do cliente: no cadastro é sempre AGENDADA, na atualização é preservado.
public record ReservaRequest(
        @NotBlank(message = "responsavel é obrigatório")
        String responsavel,

        @NotBlank(message = "emailResponsavel é obrigatório")
        @Email(message = "emailResponsavel deve ser um e-mail válido")
        String emailResponsavel,

        @NotNull(message = "quantidadeParticipantes é obrigatória")
        @Positive(message = "quantidadeParticipantes deve ser maior que zero")
        Integer quantidadeParticipantes,

        @NotNull(message = "dataHoraInicio é obrigatória")
        LocalDateTime dataHoraInicio,

        @NotNull(message = "dataHoraFim é obrigatória")
        LocalDateTime dataHoraFim,

        @NotBlank(message = "finalidade é obrigatória")
        String finalidade,

        @NotNull(message = "salaId é obrigatório")
        Long salaId
) {
}
