/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project.main.service;

import com.project.main.model.UserRequestBean;
import com.project.main.model.UsuarioBean;
import com.project.main.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

/**
 *
 * @author pedro
 */
public class UsuarioService {
    
    @Autowired
    private UserRepository repository;
    
    @Autowired
    private TokenService tservice;
    
    public void register(UsuarioBean user) {
        String mensagem = "";
        if(user.getNome().equals("")) {
            mensagem = "Nome nao preenchido";
        } else if (user.getEmail().equals("")) {
            mensagem = "Email não preenchida";
        } else if(user.getSenha().equals("")) {
            mensagem = "Senha não preenchida";
        }
        
        if(!mensagem.equals("")) {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400), mensagem);
        }
        
        if (repository.emailJaExiste(user.getEmail())) {
        throw new ResponseStatusException(HttpStatusCode.valueOf(400), "E-mail já cadastrado");
        }
        
        repository.register(user);
    }
    
    public String login(UserRequestBean user){
        String mensagem = "";
        if(user.getEmail().equals("")) {
            mensagem = "Email não preenchido";
        }else if(user.getSenha().equals("")) {
            mensagem = "Senha não preenchida";
        }
        
        if(!mensagem.equals("")) {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400), mensagem);        
        }
        
         UsuarioBean usuarioLogado = repository.login(user.getEmail(), user.getSenha());

        if (usuarioLogado == null) {
            throw new ResponseStatusException(HttpStatusCode.valueOf(401), "E-mail ou senha inválidos");
        }

        return tservice.gerarToken(usuarioLogado);
    }
}