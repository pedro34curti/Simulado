package br.com.senai.reservasalas.service;

import br.com.senai.reservasalas.dto.SalaRequest;
import br.com.senai.reservasalas.dto.SalaResponse;
import br.com.senai.reservasalas.entity.Sala;
import br.com.senai.reservasalas.exception.RecursoNaoEncontradoException;
import br.com.senai.reservasalas.repository.SalaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalaService {

    private final SalaRepository salaRepository;

    public SalaService(SalaRepository salaRepository) {
        this.salaRepository = salaRepository;
    }

    @Transactional
    public SalaResponse cadastrar(SalaRequest dados) {
        Sala sala = new Sala(dados.nome(), dados.localizacao(), dados.capacidade(), dados.ativa());
        return SalaResponse.de(salaRepository.save(sala));
    }

    @Transactional(readOnly = true)
    public List<SalaResponse> listar() {
        return salaRepository.findAll(Sort.by("id")).stream()
                .map(SalaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalaResponse buscarPorId(Long id) {
        return SalaResponse.de(buscarEntidade(id));
    }

    // Reaproveitado pelo ReservaService
    public Sala buscarEntidade(Long id) {
        return salaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada: id " + id));
    }
}
