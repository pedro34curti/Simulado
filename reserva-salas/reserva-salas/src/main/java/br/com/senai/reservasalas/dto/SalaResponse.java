package br.com.senai.reservasalas.dto;

import br.com.senai.reservasalas.entity.Sala;

// O que a API DEVOLVE. Não expõe a lista de reservas da entidade.
public record SalaResponse(Long id, String nome, String localizacao, Integer capacidade, Boolean ativa) {

    public static SalaResponse de(Sala sala) {
        return new SalaResponse(sala.getId(), sala.getNome(), sala.getLocalizacao(),
                sala.getCapacidade(), sala.getAtiva());
    }
}
