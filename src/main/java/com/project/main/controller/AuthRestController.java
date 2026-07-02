package com.project.main.controller;

import com.project.main.model.UserRequestBean;
import com.project.main.model.UsuarioBean;
import com.project.main.service.UsuarioService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final UsuarioService usuarioService;

    public AuthRestController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registrar")
    public String registrar(@RequestBody UsuarioBean user) {
        usuarioService.register(user);
        return "Usuário cadastrado com sucesso!";
    }

    @PostMapping("/logar")
    public String logar(@RequestBody UserRequestBean user) {
        return usuarioService.login(user);
    }
}
