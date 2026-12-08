package br.com.senai.reservasalas.service;

import br.com.senai.reservasalas.dto.CancelamentoResponse;
import br.com.senai.reservasalas.dto.ReservaListagemResponse;
import br.com.senai.reservasalas.dto.ReservaRequest;
import br.com.senai.reservasalas.dto.ReservaResponse;
import br.com.senai.reservasalas.entity.Reserva;
import br.com.senai.reservasalas.entity.Sala;
import br.com.senai.reservasalas.entity.StatusReserva;
import br.com.senai.reservasalas.exception.ConflitoException;
import br.com.senai.reservasalas.exception.RecursoNaoEncontradoException;
import br.com.senai.reservasalas.exception.RegraNegocioException;
import br.com.senai.reservasalas.exception.RequisicaoInvalidaException;
import br.com.senai.reservasalas.repository.ReservaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// TODAS as regras de negócio ficam aqui (não no controller, não no repository).
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaService salaService;

    public ReservaService(ReservaRepository reservaRepository, SalaService salaService) {
        this.reservaRepository = reservaRepository;
        this.salaService = salaService;
    }

    @Transactional
    public ReservaResponse cadastrar(ReservaRequest dados) {
        Sala sala = salaService.buscarEntidade(dados.salaId());      // 404 se não existe
        validarRegras(dados, sala);
        if (reservaRepository.existeConflito(sala.getId(), StatusReserva.AGENDADA,
                dados.dataHoraInicio(), dados.dataHoraFim())) {
            throw new ConflitoException("Já existe reserva agendada para esta sala nesse horário");
        }

        Reserva reserva = new Reserva();
        copiarDados(dados, sala, reserva);
        reserva.setStatus(StatusReserva.AGENDADA);                   // status inicial automático
        return ReservaResponse.de(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaListagemResponse> listar(Long salaId, StatusReserva status) {
        List<Reserva> reservas;
        if (salaId != null && status != null) {
            reservas = reservaRepository.findBySalaIdAndStatusOrderByIdAsc(salaId, status);
        } else if (salaId != null) {
            reservas = reservaRepository.findBySalaIdOrderByIdAsc(salaId);
        } else if (status != null) {
            reservas = reservaRepository.findByStatusOrderByIdAsc(status);
        } else {
            reservas = reservaRepository.findAll(Sort.by("id"));
        }
        return reservas.stream().map(ReservaListagemResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponse buscarPorId(Long id) {
        return ReservaResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ReservaResponse atualizar(Long id, ReservaRequest dados) {
        Reserva reserva = buscarEntidade(id);                        // 404 se a reserva não existe
        Sala sala = salaService.buscarEntidade(dados.salaId());      // 404 se a sala não existe
        validarRegras(dados, sala);
        // ignora a própria reserva para ela não "conflitar consigo mesma"
        if (reservaRepository.existeConflitoIgnorando(sala.getId(), StatusReserva.AGENDADA,
                dados.dataHoraInicio(), dados.dataHoraFim(), reserva.getId())) {
            throw new ConflitoException("Já existe reserva agendada para esta sala nesse horário");
        }

        copiarDados(dados, sala, reserva);                           // id e status preservados
        return ReservaResponse.de(reservaRepository.save(reserva));
    }

    @Transactional
    public CancelamentoResponse cancelar(Long id) {
        Reserva reserva = buscarEntidade(id);
        if (reserva.getStatus() == StatusReserva.CANCELADA) {
            throw new ConflitoException("A reserva já está cancelada");
        }
        if (reserva.getStatus() == StatusReserva.CONCLUIDA) {
            throw new ConflitoException("Uma reserva concluída não pode ser cancelada");
        }
        reserva.setStatus(StatusReserva.CANCELADA);
        return CancelamentoResponse.de(reservaRepository.save(reserva));
    }

    // ---------- auxiliares ----------

    private Reserva buscarEntidade(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada: id " + id));
    }

    private void validarRegras(ReservaRequest dados, Sala sala) {
        if (!dados.dataHoraInicio().isBefore(dados.dataHoraFim())) {
            throw new RequisicaoInvalidaException("dataHoraInicio deve ser anterior a dataHoraFim");
        }
        if (!sala.getAtiva()) {
            throw new RegraNegocioException("A sala está inativa para novas reservas");
        }
        if (dados.quantidadeParticipantes() > sala.getCapacidade()) {
            throw new RegraNegocioException("Quantidade de participantes (" + dados.quantidadeParticipantes()
                    + ") ultrapassa a capacidade da sala (" + sala.getCapacidade() + ")");
        }
    }

    private void copiarDados(ReservaRequest dados, Sala sala, Reserva reserva) {
        reserva.setResponsavel(dados.responsavel());
        reserva.setEmailResponsavel(dados.emailResponsavel());
        reserva.setQuantidadeParticipantes(dados.quantidadeParticipantes());
        reserva.setDataHoraInicio(dados.dataHoraInicio());
        reserva.setDataHoraFim(dados.dataHoraFim());
        reserva.setFinalidade(dados.finalidade());
        reserva.setSala(sala);
    }
}
