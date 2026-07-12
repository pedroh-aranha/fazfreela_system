package com.project.main.controller;

import com.project.main.model.AvaliacaoBean;
import com.project.main.model.UsuarioBean;
import com.project.main.repository.CandidaturaRepository;
import com.project.main.service.AvaliacaoService;
import com.project.main.service.TokenService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/avaliacoes")
public class AvaliacaoRestController {

    private final AvaliacaoService service;
    private final TokenService tokenService;
    private final CandidaturaRepository candidaturaRepository = new CandidaturaRepository();

    public AvaliacaoRestController(AvaliacaoService service, TokenService tokenService) {
        this.service = service;
        this.tokenService = tokenService;
    }

    @PostMapping("/criar")
    public String criar(@RequestBody AvaliacaoBean avaliacao, @RequestHeader("Authorization") String authHeader) {
        UsuarioBean avaliador = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        avaliacao.setAvaliador(avaliador);

        if (avaliacao.getTrabalho() != null && avaliacao.getTrabalho().getId() != null) {
            UsuarioBean avaliado = candidaturaRepository.buscarTrabalhadorAprovado(avaliacao.getTrabalho().getId());
            if (avaliado == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trabalhador aprovado não encontrado para este trabalho.");
            }
            avaliacao.setAvaliado(avaliado);
        }

        service.criar(avaliacao);
        return "Avaliação criada com sucesso!";
    }

    @GetMapping("/usuario/{id}")
    public List<AvaliacaoBean> listarPorAvaliado(@PathVariable Long id) {
        return service.listarPorAvaliado(id);
    }
}
