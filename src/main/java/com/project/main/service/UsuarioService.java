package com.project.main.service;

import com.project.main.model.UserRequestBean;
import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UserRepository repository;
    private final TokenService tservice;

    public UsuarioService(UserRepository repository, TokenService tservice) {
        this.repository = repository;
        this.tservice = tservice;
    }

    public void register(UsuarioBean user) {
        if (user.getNome() == null || user.getNome().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome não preenchido.");
        }
        if (user.getNome().matches(".*\\d.*")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome não pode conter números.");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail não preenchido.");
        }
        if (!user.getEmail().matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail inválido.");
        }
        if (user.getSenha() == null || user.getSenha().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha não preenchida.");
        }
        if (user.getSenha().trim().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve ter no mínimo 6 caracteres.");
        }
        if (repository.emailJaExiste(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail já cadastrado.");
        }
        if (isDominioInvalido(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Domínio de e-mail inválido. Verifique se você digitou corretamente.");
        }

        repository.register(user);
    }

    private boolean isDominioInvalido(String email) {
        if (email == null || !email.contains("@")) return true;
        
        String dominio = email.substring(email.indexOf('@') + 1).toLowerCase();
        
        java.util.Set<String> dominiosBloqueados = java.util.Set.of(
            "gmmail.com", "gamil.com", "gmal.com", "gmai.com", "gmil.com", 
            "hotmal.com", "hormail.com", "hotmai.com", "hotmil.com",
            "outlok.com", "outloo.com", "oulook.com",
            "yaho.com", "yahoo.com.b", "bol.com.b", "uol.com.b"
        );
        
        return dominiosBloqueados.contains(dominio);
    }

    public String login(UserRequestBean user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail não preenchido.");
        }
        if (user.getSenha() == null || user.getSenha().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha não preenchida.");
        }

        UsuarioBean usuarioLogado = repository.login(user.getEmail(), user.getSenha());
        if (usuarioLogado == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }

        return tservice.gerarToken(usuarioLogado);
    }
}