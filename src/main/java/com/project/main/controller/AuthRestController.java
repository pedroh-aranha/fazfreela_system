package com.project.main.controller;

import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import com.project.main.service.TokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UserRepository userRepository;
    private final TokenService tokenService;

    public AuthRestController(UserRepository userRepository, TokenService tokenService) {
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    @PostMapping("/registrar")
    public ResponseEntity<String> registrar(@RequestBody UsuarioBean user) {
        try {
            if (userRepository.emailJaExiste(user.getEmail())) {
                return ResponseEntity.badRequest().body("E-mail já cadastrado.");
            }
            userRepository.register(user);
            return ResponseEntity.ok("Usuário cadastrado com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao cadastrar: " + e.getMessage());
        }
    }

    @PostMapping("/logar")
    public ResponseEntity<String> logar(@RequestBody UsuarioBean user) {
        try {
            UsuarioBean encontrado = userRepository.login(user.getEmail(), user.getSenha());
            if (encontrado == null) {
                return ResponseEntity.status(401).body("E-mail ou senha inválidos.");
            }
            String token = tokenService.gerarToken(encontrado);
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao logar: " + e.getMessage());
        }
    }
}
