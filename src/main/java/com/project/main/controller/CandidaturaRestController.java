package com.project.main.controller;

import com.project.main.model.CandidaturaBean;
import com.project.main.model.TrabalhoBean;
import com.project.main.model.UsuarioBean;
import com.project.main.service.CandidaturaService;
import com.project.main.service.TokenService;
import com.project.main.service.TrabalhoService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaRestController {

    private final CandidaturaService service;
    private final TokenService tokenService;
    private final TrabalhoService trabalhoService;

    public CandidaturaRestController(CandidaturaService service, TokenService tokenService, TrabalhoService trabalhoService) {
        this.service = service;
        this.tokenService = tokenService;
        this.trabalhoService = trabalhoService;
    }

    @PostMapping("/criar/{trabalhoId}")
    public String candidatar(@PathVariable Long trabalhoId,
                             @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));

        TrabalhoBean trabalho = trabalhoService.buscarPorId(trabalhoId);

        CandidaturaBean candidatura = new CandidaturaBean();
        candidatura.setTrabalho(trabalho);
        candidatura.setTrabalhador(user);

        service.candidatar(candidatura);
        return "Candidatura registrada com sucesso!";
    }

    @GetMapping("/trabalho/{trabalhoId}")
    public List<CandidaturaBean> listarPorTrabalho(@PathVariable Long trabalhoId) {
        return service.listarPorTrabalho(trabalhoId);
    }

    @GetMapping("/minhas")
    public List<CandidaturaBean> listarMinhas(@RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        return service.listarMinhasCandidaturas(user.getId());
    }

    @PutMapping("/{id}/aprovar/{trabalhoId}")
    public String aprovar(@PathVariable Long id, @PathVariable Long trabalhoId,
                          @RequestHeader("Authorization") String authHeader) {
        tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        service.aprovarCandidatura(id, trabalhoId);
        trabalhoService.atualizarStatus(trabalhoId, "EM_ANDAMENTO");
        return "Candidatura aprovada com sucesso!";
    }

    @DeleteMapping("/{id}")
    public String deletar(@PathVariable Long id, @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        service.deletar(id, user.getId());
        return "Candidatura cancelada com sucesso!";
    }
}
