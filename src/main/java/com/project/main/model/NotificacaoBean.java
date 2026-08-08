package com.project.main.model;

import java.time.LocalDateTime;

public class NotificacaoBean {

    private Long id;
    private Long usuarioId;
    private Long trabalhoId;
    private String tituloTrabalho;
    private String mensagem;
    private Boolean lida = false;
    private LocalDateTime dataCriacao;

    public NotificacaoBean() {
    }

    public NotificacaoBean(Long id, Long usuarioId, Long trabalhoId, String tituloTrabalho, String mensagem, Boolean lida, LocalDateTime dataCriacao) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.trabalhoId = trabalhoId;
        this.tituloTrabalho = tituloTrabalho;
        this.mensagem = mensagem;
        this.lida = lida;
        this.dataCriacao = dataCriacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Long getTrabalhoId() {
        return trabalhoId;
    }

    public void setTrabalhoId(Long trabalhoId) {
        this.trabalhoId = trabalhoId;
    }

    public String getTituloTrabalho() {
        return tituloTrabalho;
    }

    public void setTituloTrabalho(String tituloTrabalho) {
        this.tituloTrabalho = tituloTrabalho;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public Boolean getLida() {
        return lida;
    }

    public void setLida(Boolean lida) {
        this.lida = lida;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
