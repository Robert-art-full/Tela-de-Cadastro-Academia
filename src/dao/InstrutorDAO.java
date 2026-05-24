package dao;

import conexao.Conexao;
import modelo.Instrutor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstrutorDAO {

    public void inserir(Instrutor instrutor) {
        String sql = "INSERT INTO instrutor (nome, cpf, telefone, email, especialidade) VALUES (?, ?, ?, ?, ?)";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, instrutor.getNome());
            ps.setString(2, instrutor.getCpf());
            ps.setString(3, instrutor.getTelefone());
            ps.setString(4, instrutor.getEmail());
            ps.setString(5, instrutor.getEspecialidade());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RuntimeException("CPF ja cadastrado para outro instrutor.", e);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
    }

    public void atualizar(Instrutor instrutor) {
        String sql = "UPDATE instrutor SET nome=?, cpf=?, telefone=?, email=?, especialidade=? WHERE id=?";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, instrutor.getNome());
            ps.setString(2, instrutor.getCpf());
            ps.setString(3, instrutor.getTelefone());
            ps.setString(4, instrutor.getEmail());
            ps.setString(5, instrutor.getEspecialidade());
            ps.setInt(6, instrutor.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RuntimeException("CPF ja cadastrado para outro instrutor.", e);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
    }

    /**
     * Retorna true se deletou com sucesso.
     * Retorna false se o instrutor possui registros vinculados (treinos ou avaliacoes).
     */
    public boolean deletar(int id) {
        String sql = "DELETE FROM instrutor WHERE id=?";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            // FK violation: instrutor tem treinos ou avaliacoes vinculados
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
    }

    public List<Instrutor> listar() {
        List<Instrutor> instrutores = new ArrayList<>();
        String sql = "SELECT * FROM instrutor ORDER BY nome";
        Connection con = Conexao.getConexao();
        Statement st = null;
        try {
            st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Instrutor i = new Instrutor();
                i.setId(rs.getInt("id"));
                i.setNome(rs.getString("nome"));
                i.setCpf(rs.getString("cpf"));
                i.setTelefone(rs.getString("telefone"));
                i.setEmail(rs.getString("email"));
                i.setEspecialidade(rs.getString("especialidade"));
                instrutores.add(i);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (st != null) st.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
        return instrutores;
    }

    public Instrutor buscarPorId(int id) {
        String sql = "SELECT * FROM instrutor WHERE id=?";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Instrutor i = new Instrutor();
                i.setId(rs.getInt("id"));
                i.setNome(rs.getString("nome"));
                i.setCpf(rs.getString("cpf"));
                i.setTelefone(rs.getString("telefone"));
                i.setEmail(rs.getString("email"));
                i.setEspecialidade(rs.getString("especialidade"));
                return i;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
        return null;
    }
}