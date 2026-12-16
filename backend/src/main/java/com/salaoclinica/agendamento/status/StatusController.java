package com.salaoclinica.agendamento.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StatusController {

    private final String timezone;
    private final String version;

    public StatusController(
            @Value("${app.timezone:America/Sao_Paulo}") String timezone,
            @Value("${app.version:1.0.0}") String version) {
        this.timezone = timezone;
        this.version = version;
    }

    @GetMapping("/status")
    public StatusResponse status() {
        return new StatusResponse("UP", timezone, version);
    }
}
