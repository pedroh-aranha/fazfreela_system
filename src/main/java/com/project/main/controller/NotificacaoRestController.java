package com.project.main.controller;

import com.project.main.model.NotificacaoBean;
import com.project.main.model.UsuarioBean;
import com.project.main.service.NotificacaoService;
import com.project.main.service.TokenService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoRestController {

    private final NotificacaoService service;
    private final TokenService tokenService;

    public NotificacaoRestController(NotificacaoService service, TokenService tokenService) {
        this.service = service;
        this.tokenService = tokenService;
    }

    @GetMapping
    public List<NotificacaoBean> listar(@RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        return service.listarPorUsuario(user.getId());
    }

    @GetMapping("/nao-lidas/count")
    public int contarNaoLidas(@RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        return service.contarNaoLidas(user.getId());
    }

    @PutMapping("/{id}/lida")
    public String marcarComoLida(@PathVariable Long id,
                                 @RequestHeader("Authorization") String authHeader) {
        UsuarioBean user = tokenService.extrairClaim(authHeader.replace("Bearer ", ""));
        service.marcarComoLida(id, user.getId());
        return "Notificação marcada como lida com sucesso!";
    }
}
