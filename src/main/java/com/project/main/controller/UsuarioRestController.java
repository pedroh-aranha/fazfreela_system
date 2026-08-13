package com.project.main.controller;

import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import com.project.main.service.AvaliacaoService;
import com.project.main.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final AvaliacaoService avaliacaoService;

    public UsuarioRestController(UserRepository userRepository, TokenService tokenService, AvaliacaoService avaliacaoService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.avaliacaoService = avaliacaoService;
    }

    @GetMapping("/perfil")
    public UsuarioBean meuPerfil(@RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        UsuarioBean perfil = userRepository.buscarPorId(user.getId());
        if (perfil == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        perfil.setSenha(null);
        perfil.setAvaliacoes(avaliacaoService.listarPorAvaliado(user.getId()));
        return perfil;
    }

    @GetMapping("/{id}")
    public UsuarioBean perfilPublico(@PathVariable Long id, @RequestHeader("Authorization") String authHeader) {
        tokenService.extrairClaim(authHeader.replace("Bearer ", "")); // apenas valida o token
        UsuarioBean perfil = userRepository.buscarPorId(id);
        if (perfil == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }
        perfil.setSenha(null);
        perfil.setAvaliacoes(avaliacaoService.listarPorAvaliado(id));
        return perfil;
    }

    @PutMapping("/perfil")
    public String atualizarPerfil(@RequestHeader("Authorization") String authHeader,
                                  @RequestBody UsuarioBean updateReq) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        UsuarioBean perfilAtual = userRepository.buscarPorId(user.getId());
        if (perfilAtual == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuário não encontrado.");
        }

        perfilAtual.setCidade(updateReq.getCidade());
        perfilAtual.setEstado(updateReq.getEstado());
        
        validarHabilidadesDuplicadas(updateReq.getHabilidades());
        perfilAtual.setHabilidades(updateReq.getHabilidades());
        
        perfilAtual.setPretensaoValorHora(updateReq.getPretensaoValorHora());

        userRepository.atualizarPerfil(perfilAtual);
        return "Perfil atualizado com sucesso";
    }

    private void validarHabilidadesDuplicadas(String habilidades) {
        if (habilidades == null || habilidades.isBlank()) {
            return;
        }
        String[] habs = habilidades.split(",");
        java.util.Set<String> set = new java.util.HashSet<>();
        for (String h : habs) {
            String clean = h.trim().toLowerCase();
            if (!clean.isEmpty()) {
                if (!set.add(clean)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A habilidade '" + h.trim() + "' foi inserida mais de uma vez. Não é permitido adicionar habilidades duplicadas.");
                }
            }
        }
    }
}
