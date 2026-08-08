package com.project.main.repository;

import com.project.main.model.NotificacaoBean;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class NotificacaoRepository {

    public NotificacaoRepository() {
        inicializarTabela();
    }

    private void inicializarTabela() {
        String sql = "CREATE TABLE IF NOT EXISTS notificacao ("
                + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "usuario_id BIGINT NOT NULL, "
                + "trabalho_id BIGINT DEFAULT NULL, "
                + "titulo_trabalho VARCHAR(150), "
                + "mensagem TEXT NOT NULL, "
                + "lida BOOLEAN DEFAULT FALSE, "
                + "data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE"
                + ")";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void salvar(NotificacaoBean notificacao) {
        String sql = "INSERT INTO notificacao (usuario_id, trabalho_id, titulo_trabalho, mensagem, lida, data_criacao) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, notificacao.getUsuarioId());
            if (notificacao.getTrabalhoId() != null) {
                stmt.setLong(2, notificacao.getTrabalhoId());
            } else {
                stmt.setNull(2, java.sql.Types.BIGINT);
            }
            stmt.setString(3, notificacao.getTituloTrabalho());
            stmt.setString(4, notificacao.getMensagem());
            stmt.setBoolean(5, notificacao.getLida() != null ? notificacao.getLida() : false);
            stmt.setTimestamp(6, Timestamp.valueOf(notificacao.getDataCriacao() != null ? notificacao.getDataCriacao() : LocalDateTime.now()));

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao salvar notificação: " + e.getMessage(), e);
        }
    }

    public List<NotificacaoBean> listarPorUsuario(Long usuarioId) {
        List<NotificacaoBean> notificacoes = new ArrayList<>();
        String sql = "SELECT * FROM notificacao WHERE usuario_id = ? ORDER BY data_criacao DESC";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, usuarioId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                NotificacaoBean n = new NotificacaoBean();
                n.setId(rs.getLong("id"));
                n.setUsuarioId(rs.getLong("usuario_id"));
                long trabalhoId = rs.getLong("trabalho_id");
                if (!rs.wasNull()) {
                    n.setTrabalhoId(trabalhoId);
                }
                n.setTituloTrabalho(rs.getString("titulo_trabalho"));
                n.setMensagem(rs.getString("mensagem"));
                n.setLida(rs.getBoolean("lida"));
                if (rs.getTimestamp("data_criacao") != null) {
                    n.setDataCriacao(rs.getTimestamp("data_criacao").toLocalDateTime());
                }
                notificacoes.add(n);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao listar notificações: " + e.getMessage(), e);
        }
        return notificacoes;
    }

    public void marcarComoLida(Long notificacaoId, Long usuarioId) {
        String sql = "UPDATE notificacao SET lida = TRUE WHERE id = ? AND usuario_id = ?";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, notificacaoId);
            stmt.setLong(2, usuarioId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao marcar notificação como lida: " + e.getMessage(), e);
        }
    }

    public int contarNaoLidas(Long usuarioId) {
        String sql = "SELECT COUNT(*) FROM notificacao WHERE usuario_id = ? AND lida = FALSE";
        try {
            Connection conn = Conexao.conectar();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setLong(1, usuarioId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erro ao contar notificações não lidas: " + e.getMessage(), e);
        }
    }
}
