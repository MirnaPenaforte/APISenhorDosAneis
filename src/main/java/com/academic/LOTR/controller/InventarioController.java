package com.academic.LOTR.controller;

import com.academic.LOTR.service.InventarioService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventario")
public class InventarioController {
    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @PostMapping("/{id}/transferencias")
    public InventarioService.TransferenciaResultado transferir(@PathVariable long id,
                                                                @RequestBody TransferenciaRequest request) {
        return service.transferir(id, request.destinoId(), request.quantidade());
    }

    public record TransferenciaRequest(long destinoId, int quantidade) {}
}
