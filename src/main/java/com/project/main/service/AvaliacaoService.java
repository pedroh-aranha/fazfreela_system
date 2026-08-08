package com.project.main.service;

import com.project.main.model.AvaliacaoBean;
import com.project.main.repository.AvaliacaoRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.project.main.repository.UserRepository;

@Service
public class AvaliacaoService {

    private AvaliacaoRepository repository = new AvaliacaoRepository();
    private UserRepository userRepository = new UserRepository();

    public void criar(AvaliacaoBean avaliacao) {
        if (avaliacao.getNota() == null || avaliacao.getNota() < 1 || avaliacao.getNota() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A nota da avaliação deve ser entre 1 e 5.");
        }
        if (avaliacao.getTrabalho() == null || avaliacao.getTrabalho().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A avaliação precisa estar vinculada a um trabalho.");
        }
        if (avaliacao.getAvaliador() == null || avaliacao.getAvaliador().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ID do avaliador é obrigatório.");
        }
        if (avaliacao.getAvaliado() == null || avaliacao.getAvaliado().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ID do usuário avaliado é obrigatório.");
        }

        repository.criar(avaliacao);
        userRepository.atualizarNotaMedia(avaliacao.getAvaliado().getId());
    }

    public List<AvaliacaoBean> listarPorAvaliado(Long avaliadoId) {
        return repository.listarPorAvaliado(avaliadoId);
    }
}
