package br.com.senai.reservasalas.controller;

import br.com.senai.reservasalas.dto.SalaRequest;
import br.com.senai.reservasalas.dto.SalaResponse;
import br.com.senai.reservasalas.service.SalaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// Controller só recebe HTTP, chama o service e devolve a resposta. Nenhuma regra aqui.
@RestController
@RequestMapping("/salas")
public class SalaController {

    private final SalaService salaService;

    public SalaController(SalaService salaService) {
        this.salaService = salaService;
    }

    // POST /salas -> 201 Created + header Location: /salas/{id}
    @PostMapping
    public ResponseEntity<SalaResponse> cadastrar(@RequestBody @Valid SalaRequest dados) {
        SalaResponse criada = salaService.cadastrar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    // GET /salas -> 200 (lista vazia [] se não houver)
    @GetMapping
    public List<SalaResponse> listar() {
        return salaService.listar();
    }

    // GET /salas/{id} -> 200 ou 404
    @GetMapping("/{id}")
    public SalaResponse buscarPorId(@PathVariable Long id) {
        return salaService.buscarPorId(id);
    }
}
