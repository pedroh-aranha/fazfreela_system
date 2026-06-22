package com.project.main.controller;

import com.project.main.model.TrabalhoBean;
import com.project.main.service.TrabalhoService;
import com.project.main.model.UsuarioBean;
import com.project.main.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trabalhos")
public class TrabalhoRestController {

    private final TrabalhoService service;
    private final TokenService tokenService;

    public TrabalhoRestController(TrabalhoService service, TokenService tokenService) {
        this.service = service;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<List<TrabalhoBean>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/meus")
    public ResponseEntity<List<TrabalhoBean>> listarMeus(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            UsuarioBean userDoToken = tokenService.extrairClaim(token);
            return ResponseEntity.ok(service.listarMeusTrabalhos(userDoToken.getId()));
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }
    }

    @PostMapping("/criar")
    public ResponseEntity<String> criar(@RequestBody TrabalhoBean trabalho) {
        try {
            service.criar(trabalho);
            return ResponseEntity.ok("Trabalho criado com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletar(@PathVariable Long id) {
        try {
            service.deletar(id);
            return ResponseEntity.ok("Trabalho deletado com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
