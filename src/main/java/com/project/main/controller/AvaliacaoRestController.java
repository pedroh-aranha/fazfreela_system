package com.project.main.controller;

import com.project.main.model.AvaliacaoBean;
import com.project.main.service.AvaliacaoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/avaliacoes")
public class AvaliacaoRestController {

    private final AvaliacaoService service;

    public AvaliacaoRestController(AvaliacaoService service) {
        this.service = service;
    }

    @PostMapping("/criar")
    public ResponseEntity<String> criar(@RequestBody AvaliacaoBean avaliacao) {
        try {
            service.criar(avaliacao);
            return ResponseEntity.ok("Avaliação criada com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/usuario/{id}")
    public ResponseEntity<List<AvaliacaoBean>> listarPorAvaliado(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.listarPorAvaliado(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
