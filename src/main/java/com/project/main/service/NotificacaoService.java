package com.project.main.service;

import com.project.main.model.CandidaturaBean;
import com.project.main.model.NotificacaoBean;
import com.project.main.repository.CandidaturaRepository;
import com.project.main.repository.NotificacaoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService {

    private final NotificacaoRepository repository = new NotificacaoRepository();
    private final CandidaturaRepository candidaturaRepository = new CandidaturaRepository();

    public List<NotificacaoBean> listarPorUsuario(Long usuarioId) {
        return repository.listarPorUsuario(usuarioId);
    }

    public void marcarComoLida(Long notificacaoId, Long usuarioId) {
        repository.marcarComoLida(notificacaoId, usuarioId);
    }

    public int contarNaoLidas(Long usuarioId) {
        return repository.contarNaoLidas(usuarioId);
    }

    public void notificarEdicaoTrabalho(Long trabalhoId, String tituloTrabalho) {
        List<CandidaturaBean> candidaturas = candidaturaRepository.listarPorTrabalho(trabalhoId);
        for (CandidaturaBean c : candidaturas) {
            if (c.getTrabalhador() != null && c.getTrabalhador().getId() != null) {
                NotificacaoBean notificacao = new NotificacaoBean();
                notificacao.setUsuarioId(c.getTrabalhador().getId());
                notificacao.setTrabalhoId(trabalhoId);
                notificacao.setTituloTrabalho(tituloTrabalho);
                notificacao.setMensagem("O serviço '" + tituloTrabalho + "' no qual você se candidatou foi atualizado pelo contratante. Confira os novos detalhes.");
                notificacao.setLida(false);
                notificacao.setDataCriacao(LocalDateTime.now());
                repository.salvar(notificacao);
            }
        }
    }
}
