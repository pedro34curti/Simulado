package br.com.senai.reservasalas.dto;

import java.time.LocalDateTime;
import java.util.List;

// Formato simples e único para todos os erros da API.
public record ErroResponse(int status, String erro, String mensagem, List<String> detalhes, LocalDateTime dataHora) {

    public ErroResponse(int status, String erro, String mensagem) {
        this(status, erro, mensagem, List.of(), LocalDateTime.now());
    }

    public ErroResponse(int status, String erro, String mensagem, List<String> detalhes) {
        this(status, erro, mensagem, detalhes, LocalDateTime.now());
    }
}
