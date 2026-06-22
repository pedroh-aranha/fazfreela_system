package com.project.main.service;

import com.project.main.model.TrabalhoBean;
import com.project.main.repository.TrabalhoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TrabalhoService {

    private TrabalhoRepository repository = new TrabalhoRepository();

    public void criar(TrabalhoBean trabalho) throws Exception {
        if (trabalho.getTitulo() == null || trabalho.getTitulo().trim().isEmpty()) {
            throw new Exception("O título do trabalho é obrigatório.");
        }
        if (trabalho.getContratante() == null || trabalho.getContratante().getId() == null) {
            throw new Exception("O trabalho precisa estar vinculado a um contratante (usuário).");
        }
        if (trabalho.getValor() == null || trabalho.getValor().doubleValue() <= 0) {
            throw new Exception("O valor deve ser maior que zero.");
        }
        if (trabalho.getDataServico() != null && trabalho.getDataServico().isBefore(LocalDateTime.now())) {
            throw new Exception("A data do serviço não pode ser no passado.");
        }
        
        repository.criar(trabalho);
    }

    public List<TrabalhoBean> listar() {
        return repository.listar();
    }

    public List<TrabalhoBean> listarMeusTrabalhos(Long idContratante) {
        return repository.listarPorContratante(idContratante);
    }

    public void editar(TrabalhoBean trabalho) throws Exception {
        if (trabalho.getId() == null) {
            throw new Exception("ID do trabalho é obrigatório para edição.");
        }
        repository.editar(trabalho);
    }

    public void deletar(Long id) throws Exception {
        if (id == null) {
            throw new Exception("ID do trabalho é obrigatório para deletar.");
        }
        
        TrabalhoBean trabalho = repository.buscarPorId(id);
        if (trabalho == null) {
            throw new Exception("Trabalho não encontrado.");
        }
        
        if (trabalho.getDataServico() != null) {
            LocalDateTime dataLimiteParaDeletar = trabalho.getDataServico().minusDays(2);
            if (LocalDateTime.now().isAfter(dataLimiteParaDeletar)) {
                throw new Exception("O serviço só pode ser deletado com pelo menos 2 dias de antecedência.");
            }
        }
        
        repository.deletar(id);
    }
}
