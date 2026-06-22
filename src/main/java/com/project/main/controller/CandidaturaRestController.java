package com.project.main.controller;

import com.project.main.model.CandidaturaBean;
import com.project.main.model.UsuarioBean;
import com.project.main.service.CandidaturaService;
import com.project.main.service.TokenService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaRestController {

    private final CandidaturaService service;
    private final TokenService tokenService;

    public CandidaturaRestController(CandidaturaService service, TokenService tokenService) {
        this.service = service;
        this.tokenService = tokenService;
    }

    @PostMapping("/criar")
    public ResponseEntity<String> candidatar(@RequestBody CandidaturaBean candidatura) {
        try {
            service.candidatar(candidatura);
            return ResponseEntity.ok("Candidatura registrada com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/trabalho/{trabalhoId}")
    public ResponseEntity<List<CandidaturaBean>> listarPorTrabalho(@PathVariable Long trabalhoId) {
        try {
            return ResponseEntity.ok(service.listarPorTrabalho(trabalhoId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/minhas")
    public ResponseEntity<List<CandidaturaBean>> listarMinhas(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            UsuarioBean userDoToken = tokenService.extrairClaim(token);
            return ResponseEntity.ok(service.listarMinhasCandidaturas(userDoToken.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }
    }
}
