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
        String sql = "INSERT INTO avaliacao (nota, comentario, trabalho_id, avaliador_id, avaliado_id) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, avaliacao.getNota());
            stmt.setString(2, avaliacao.getComentario());
            stmt.setLong(3, avaliacao.getTrabalho().getId());
            stmt.setLong(4, avaliacao.getAvaliador().getId());
            stmt.setLong(5, avaliacao.getAvaliado().getId());

            stmt.executeUpdate();

            // Atualiza a nota média do usuário avaliado
            String sqlUpdateMedia = "UPDATE usuario SET nota_media = (SELECT AVG(nota) FROM avaliacao WHERE avaliado_id = ?) WHERE id = ?";
            PreparedStatement stmtMedia = conn.prepareStatement(sqlUpdateMedia);
            stmtMedia.setLong(1, avaliacao.getAvaliado().getId());
            stmtMedia.setLong(2, avaliacao.getAvaliado().getId());
            stmtMedia.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao criar avaliação: " + e.getMessage(), e);
        }
    }

    public List<AvaliacaoBean> listarPorAvaliado(Long avaliadoId) {
        List<AvaliacaoBean> avaliacoes = new ArrayList<>();
        String sql = "SELECT a.id, a.nota, a.comentario, a.trabalho_id, a.avaliador_id, a.avaliado_id, "
                   + "u.nome AS avaliador_nome, t.titulo AS trabalho_titulo "
                   + "FROM avaliacao a "
                   + "INNER JOIN usuario u ON a.avaliador_id = u.id "
                   + "INNER JOIN trabalho t ON a.trabalho_id = t.id "
                   + "WHERE a.avaliado_id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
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
