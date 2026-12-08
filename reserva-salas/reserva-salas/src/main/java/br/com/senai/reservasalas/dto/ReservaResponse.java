package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;

import java.time.LocalDateTime;

// Resposta de cadastro, busca por id e atualização: sala com id, nome e localizacao.
public record ReservaResponse(
        Long id,
        String responsavel,
        String emailResponsavel,
        Integer quantidadeParticipantes,
        LocalDateTime dataHoraInicio,
        LocalDateTime dataHoraFim,
        String finalidade,
        StatusReserva status,
        SalaResumo sala
) {

    public record SalaResumo(Long id, String nome, String localizacao) {
    }

    public static ReservaResponse de(Reserva r) {
        return new ReservaResponse(r.getId(), r.getResponsavel(), r.getEmailResponsavel(),
                r.getQuantidadeParticipantes(), r.getDataHoraInicio(), r.getDataHoraFim(),
                r.getFinalidade(), r.getStatus(),
                new SalaResumo(r.getSala().getId(), r.getSala().getNome(), r.getSala().getLocalizacao()));
    }
}
