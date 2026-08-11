package com.project.main.controller;

import com.project.main.model.TrabalhoBean;
import com.project.main.model.UsuarioBean;
import com.project.main.service.CandidaturaService;
import com.project.main.service.TokenService;
import com.project.main.service.TrabalhoService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trabalhos")
public class TrabalhoRestController {

    private final TrabalhoService service;
    private final TokenService tokenService;
    private final CandidaturaService candidaturaService;

    public TrabalhoRestController(TrabalhoService service, TokenService tokenService, CandidaturaService candidaturaService) {
        this.service = service;
        this.tokenService = tokenService;
        this.candidaturaService = candidaturaService;
    }

    @GetMapping
    public List<TrabalhoBean> listar(@RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        return service.listarParaOutros(user.getId());
    }

    @GetMapping("/meus")
    public List<TrabalhoBean> listarMeus(@RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        return service.listarMeusTrabalhos(user.getId());
    }

    @GetMapping("/{id}")
    public TrabalhoBean buscarPorId(@PathVariable Long id,
                                    @RequestHeader("Authorization") String authHeader) {
        tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        return service.buscarPorId(id);
    }

    @PostMapping("/criar")
    public String criar(@RequestBody TrabalhoBean trabalho,
                        @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        trabalho.setContratante(user);
        service.criar(trabalho);
        return "Trabalho criado com sucesso!";
    }

    @PutMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @RequestBody TrabalhoBean trabalho,
                            @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        service.editar(id, trabalho, user.getId());
        return "Trabalho atualizado com sucesso!";
    }

    @DeleteMapping("/{id}")
    public String deletar(@PathVariable Long id,
                          @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        service.deletar(id, user.getId());
        return "Trabalho deletado com sucesso!";
    }

    @PutMapping("/{id}/concluir")
    public String concluir(@PathVariable Long id) {
        service.atualizarStatus(id, "CONCLUIDO");
        candidaturaService.concluirCandidaturaAprovada(id);
        return "Trabalho concluído com sucesso!";
    }

    @PutMapping("/{id}/desistir")
    public String desistir(@PathVariable Long id,
                           @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        service.desistirDoTrabalho(id, user.getId());
        return "Desistência registrada. O trabalho voltou para o status ABERTO e novas candidaturas podem ser aprovadas.";
    }
}
