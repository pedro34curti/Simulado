package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;

import java.time.LocalDateTime;

// Resposta da listagem: o enunciado mostra a sala só com id e nome.
public record ReservaListagemResponse(
        Long id,
        String responsavel,
        String emailResponsavel,
        Integer quantidadeParticipantes,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String finalidade,
        StatusReserva status,
        SalaNome sala
) {

    public record SalaNome(Long id, String nome) {
    }

    public static ReservaListagemResponse de(Reserva r) {
        return new ReservaListagemResponse(r.getId(), r.getResponsavel(), r.getEmailResponsavel(),
                r.getQuantidadeParticipantes(), r.getDataHoraInicio(), r.getDataHoraFim(),
                r.getFinalidade(), r.getStatus(),
                new SalaNome(r.getSala().getId(), r.getSala().getNome()));
    }
}
