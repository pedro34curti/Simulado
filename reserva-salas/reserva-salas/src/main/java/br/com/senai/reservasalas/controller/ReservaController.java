package br.com.senai.reservasalas.controller;

import br.com.senai.reservasalas.dto.CancelamentoResponse;
import br.com.senai.reservasalas.dto.ReservaListagemResponse;
import br.com.senai.reservasalas.dto.ReservaRequest;
import br.com.senai.reservasalas.dto.ReservaResponse;
import br.com.senai.reservasalas.entity.StatusReserva;
import br.com.senai.reservasalas.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // POST /reservas -> 201 Created
    @PostMapping
    public ResponseEntity<ReservaResponse> cadastrar(@RequestBody @Valid ReservaRequest dados) {
        ReservaResponse criada = reservaService.cadastrar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    // GET /reservas?salaId=1&status=AGENDADA (ambos opcionais) -> 200
    @GetMapping
    public List<ReservaListagemResponse> listar(@RequestParam(required = false) Long salaId,
                                                @RequestParam(required = false) StatusReserva status) {
        return reservaService.listar(salaId, status);
    }

    // GET /reservas/{id} -> 200 ou 404
    @GetMapping("/{id}")
    public ReservaResponse buscarPorId(@PathVariable Long id) {
        return reservaService.buscarPorId(id);
    }

    // PUT /reservas/{id} -> 200 (substitui os dados editáveis da reserva)
    @PutMapping("/{id}")
    public ReservaResponse atualizar(@PathVariable Long id, @RequestBody @Valid ReservaRequest dados) {
        return reservaService.atualizar(id, dados);
    }

    // PATCH /reservas/{id}/cancelamento -> 200 (alteração PARCIAL: só o status muda)
    @PatchMapping("/{id}/cancelamento")
    public CancelamentoResponse cancelar(@PathVariable Long id) {
        return reservaService.cancelar(id);
    }
}
