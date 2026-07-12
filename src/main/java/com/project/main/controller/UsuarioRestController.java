package com.project.main.controller;

import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import com.project.main.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UserRepository userRepository;
    private final TokenService tokenService;

    public UsuarioRestController(UserRepository userRepository, TokenService tokenService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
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
        perfilAtual.setHabilidades(updateReq.getHabilidades());
        perfilAtual.setPretensaoValorHora(updateReq.getPretensaoValorHora());

        userRepository.atualizarPerfil(perfilAtual);
        return "Perfil atualizado com sucesso";
    }
}
