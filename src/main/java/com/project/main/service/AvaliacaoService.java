package com.project.main.service;

import com.project.main.model.AvaliacaoBean;
import com.project.main.repository.AvaliacaoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AvaliacaoService {

    private AvaliacaoRepository repository = new AvaliacaoRepository();

    public void criar(AvaliacaoBean avaliacao) throws Exception {
        if (avaliacao.getNota() == null || avaliacao.getNota() < 1 || avaliacao.getNota() > 5) {
            throw new Exception("A nota da avaliação deve ser entre 1 e 5.");
        }
        if (avaliacao.getTrabalho() == null || avaliacao.getTrabalho().getId() == null) {
            throw new Exception("A avaliação precisa estar vinculada a um trabalho.");
        }
        if (avaliacao.getAvaliador() == null || avaliacao.getAvaliador().getId() == null) {
            throw new Exception("O ID do avaliador é obrigatório.");
        }
        if (avaliacao.getAvaliado() == null || avaliacao.getAvaliado().getId() == null) {
            throw new Exception("O ID do usuário avaliado é obrigatório.");
        }
        
        repository.criar(avaliacao);
    }

    public List<AvaliacaoBean> listarPorAvaliado(Long avaliadoId) throws Exception {
        if (avaliadoId == null) {
            throw new Exception("ID do usuário avaliado é obrigatório para listar as avaliações.");
        }
        return repository.listarPorAvaliado(avaliadoId);
    }
}
