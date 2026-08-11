package com.project.main.repository;

import com.project.main.model.AvaliacaoBean;
import com.project.main.model.TrabalhoBean;
import com.project.main.model.UsuarioBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class AvaliacaoRepository {

    public void criar(AvaliacaoBean avaliacao) {
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO avaliacao (nota, comentario, trabalho_id, avaliador_id, avaliado_id) VALUES (?, ?, ?, ?, ?)");
            stmt.setInt(1, avaliacao.getNota());
            stmt.setString(2, avaliacao.getComentario());
            stmt.setLong(3, avaliacao.getTrabalho().getId());
            stmt.setLong(4, avaliacao.getAvaliador().getId());
            stmt.setLong(5, avaliacao.getAvaliado().getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao criar avaliação: " + e.getMessage(), e);
        }
    }

    public List<AvaliacaoBean> listarPorAvaliado(Long avaliadoId) {
        List<AvaliacaoBean> avaliacoes = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement("SELECT a.*, t.titulo AS trabalho_titulo, u.nome AS avaliador_nome " +
                     "FROM avaliacao a " +
                     "LEFT JOIN trabalho t ON a.trabalho_id = t.id " +
                     "LEFT JOIN usuario u ON a.avaliador_id = u.id " +
                     "WHERE a.avaliado_id = ?")) {

            stmt.setLong(1, avaliadoId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                AvaliacaoBean avaliacao = new AvaliacaoBean();
                avaliacao.setId(rs.getLong("id"));
                avaliacao.setNota(rs.getInt("nota"));
                avaliacao.setComentario(rs.getString("comentario"));

                TrabalhoBean trabalho = new TrabalhoBean();
                trabalho.setId(rs.getLong("trabalho_id"));
                trabalho.setTitulo(rs.getString("trabalho_titulo"));
                avaliacao.setTrabalho(trabalho);

                UsuarioBean avaliador = new UsuarioBean();
                avaliador.setId(rs.getLong("avaliador_id"));
                avaliador.setNome(rs.getString("avaliador_nome"));
                avaliacao.setAvaliador(avaliador);

                UsuarioBean avaliado = new UsuarioBean();
                avaliado.setId(rs.getLong("avaliado_id"));
                avaliacao.setAvaliado(avaliado);

                avaliacoes.add(avaliacao);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar avaliações do usuário: " + e.getMessage(), e);
        }
        return avaliacoes;
    }
}
