package br.com.lanhouse.dao;

import br.com.lanhouse.model.Cliente;
import br.com.lanhouse.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public void salvar(Cliente c) {
        String sql = "INSERT INTO cliente(nome,cpf,telefone,email) VALUES(?,?,?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1,c.getNome());
            ps.setString(2,c.getCpf());
            ps.setString(3,c.getTelefone());
            ps.setString(4,c.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Cliente> listar() {
        String sql="SELECT * FROM cliente";
        List<Cliente> res=new ArrayList<>();
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()) {
            while(rs.next()){
                res.add(new Cliente(rs.getInt("id"),rs.getString("nome"),rs.getString("cpf"),rs.getString("telefone"),rs.getString("email")));
            }
        } catch(SQLException e){ throw new RuntimeException(e); }
        return res;
    }

    public void excluir(int id){
        String sql="DELETE FROM cliente WHERE id=?";
        try (Connection conn=ConnectionFactory.getConnection();
             PreparedStatement ps=conn.prepareStatement(sql)) {
            ps.setInt(1,id); ps.executeUpdate();
        } catch(SQLException e){ throw new RuntimeException(e); }
    }
}
