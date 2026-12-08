package br.com.senai.reservasalas.controller;

import br.com.senai.reservasalas.dto.StatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {

    // GET /status -> 200 {"status":"online"} (público)
    @GetMapping("/status")
    public StatusResponse status() {
        return new StatusResponse("online");
    }
}
