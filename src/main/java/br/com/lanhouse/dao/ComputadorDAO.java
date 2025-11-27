package br.com.lanhouse.dao;

import br.com.lanhouse.model.Computador;
import br.com.lanhouse.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComputadorDAO {

    public void salvar(Computador c) {
        String sql = "INSERT INTO computador(numero,status) VALUES(?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getNumero());
            ps.setString(2, c.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Computador> listar(){
        String sql="SELECT * FROM computador";
        List<Computador> res=new ArrayList<>();
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                res.add(new Computador(rs.getInt("id"), rs.getInt("numero"), rs.getString("status")));
            }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return res;
    }

    public void atualizarStatus(int id, String status){
        String sql="UPDATE computador SET status=? WHERE id=?";
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setString(1,status); ps.setInt(2,id); ps.executeUpdate();
        } catch(SQLException e){ throw new RuntimeException(e); }
    }

    /**
     * Exclui um computador. Antes de excluir, finaliza quaisquer sessões ativas neste computador
     * e garante que o computador fique livre (atualiza status) dentro da mesma transação.
     */
    public void excluir(int id) {
        String selectAtivas = "SELECT id FROM sessao WHERE id_computador = ? AND fim IS NULL";
        String finalizarSessao = "UPDATE sessao SET fim = ? WHERE id = ?";
        String deleteComputador = "DELETE FROM computador WHERE id = ?";

        Connection conn = null;
        PreparedStatement psSelect = null;
        PreparedStatement psFinal = null;
        PreparedStatement psDelete = null;
        ResultSet rs = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false); // inicia transação

            // 1) Buscar sessões ativas neste computador
            psSelect = conn.prepareStatement(selectAtivas);
            psSelect.setInt(1, id);
            rs = psSelect.executeQuery();

            // Preparar statement de finalização de sessão
            psFinal = conn.prepareStatement(finalizarSessao);

            String agora = java.time.LocalDateTime.now().toString();

            while (rs.next()) {
                int sessaoId = rs.getInt("id");

                // Finaliza sessão
                psFinal.setString(1, agora);
                psFinal.setInt(2, sessaoId);
                psFinal.executeUpdate();
            }

            // 2) Apaga o computador
            psDelete = conn.prepareStatement(deleteComputador);
            psDelete.setInt(1, id);
            psDelete.executeUpdate();

            conn.commit();
        } catch (SQLException e) {
            // tenta rollback se algo falhar
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                // ignora
            }
            throw new RuntimeException("Erro ao excluir computador: " + e.getMessage(), e);
        } finally {
            // fecha tudo
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (psSelect != null) psSelect.close(); } catch (Exception ignored) {}
            try { if (psFinal != null) psFinal.close(); } catch (Exception ignored) {}
            try { if (psDelete != null) psDelete.close(); } catch (Exception ignored) {}
            try { if (conn != null) conn.setAutoCommit(true); } catch (Exception ignored) {}
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }
    }
}
