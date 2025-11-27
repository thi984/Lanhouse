package br.com.lanhouse.dao;

import br.com.lanhouse.model.Sessao;
import br.com.lanhouse.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SessaoDAO {
    public void salvar(Sessao s){
        String sql="INSERT INTO sessao(id_cliente,id_computador,inicio,fim) VALUES(?,?,?,?)";
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setInt(1,s.getIdCliente());
            ps.setInt(2,s.getIdComputador());
            ps.setString(3,s.getInicio());
            ps.setString(4,s.getFim());
            ps.executeUpdate();
        } catch(SQLException e){ throw new RuntimeException(e); }
    }

    public void finalizar(int id, String fim){
        String sql="UPDATE sessao SET fim=? WHERE id=?";
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setString(1,fim); ps.setInt(2,id); ps.executeUpdate();
        } catch(SQLException e){ throw new RuntimeException(e); }
    }

    public List<Sessao> listarAtivas(){
        String sql="SELECT * FROM sessao WHERE fim IS NULL";
        List<Sessao> res=new ArrayList<>();
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                res.add(new Sessao(rs.getInt("id"), rs.getInt("id_cliente"), rs.getInt("id_computador"), rs.getString("inicio"), rs.getString("fim")));
            }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return res;
    }

    // -------------------------
    // Novo método: verifica se cliente já tem sessão ativa
    // -------------------------
    public boolean clienteTemSessaoAtiva(int idCliente) {
        String sql = "SELECT COUNT(1) AS qt FROM sessao WHERE id_cliente = ? AND fim IS NULL";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("qt") > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro verificando sessão ativa do cliente: " + e.getMessage(), e);
        }
        return false;
    }

    public Sessao getSessaoAtivaByComputadorId(int id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getSessaoAtivaByComputadorId'");
    }

    public List<Sessao> tickDecrementaUmSegundoERetornaExpiradas() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'tickDecrementaUmSegundoERetornaExpiradas'");
    }
}
