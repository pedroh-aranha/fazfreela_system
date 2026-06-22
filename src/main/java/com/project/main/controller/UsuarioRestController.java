package com.project.main.controller;

import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import com.project.main.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UserRepository userRepository;
    private final TokenService tokenService;

    public UsuarioRestController(UserRepository userRepository, TokenService tokenService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    // Retorna o perfil do usuário logado com base no token JWT
    @GetMapping("/perfil")
    public ResponseEntity<UsuarioBean> meuPerfil(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            UsuarioBean userDoToken = tokenService.extrairClaim(token);
            UsuarioBean perfil = userRepository.buscarPorId(userDoToken.getId());
            if (perfil == null) {
                return ResponseEntity.notFound().build();
            }
            perfil.setSenha(null); // nunca retorna a senha
            return ResponseEntity.ok(perfil);
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }
    }

    // Atualiza o perfil do usuário logado
    @PutMapping("/perfil")
    public ResponseEntity<String> atualizarPerfil(@RequestHeader("Authorization") String authHeader, @RequestBody UsuarioBean updateReq) {
        try {
            String token = authHeader.replace("Bearer ", "");
            UsuarioBean userDoToken = tokenService.extrairClaim(token);
            
            UsuarioBean perfilAtual = userRepository.buscarPorId(userDoToken.getId());
            if (perfilAtual == null) {
                return ResponseEntity.notFound().build();
            }
            
            // Atualiza os dados permitidos
            perfilAtual.setCidade(updateReq.getCidade());
            perfilAtual.setEstado(updateReq.getEstado());
            
            userRepository.atualizarPerfil(perfilAtual);
            
            return ResponseEntity.ok("Perfil atualizado com sucesso");
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Erro ao atualizar perfil: " + e.getMessage());
        }
    }
}
