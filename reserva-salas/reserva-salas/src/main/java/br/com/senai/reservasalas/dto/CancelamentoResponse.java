package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.StatusReserva;

public record CancelamentoResponse(Long id, String responsavel, StatusReserva status) {

    public static CancelamentoResponse de(Reserva r) {
        return new CancelamentoResponse(r.getId(), r.getResponsavel(), r.getStatus());
    }
}
