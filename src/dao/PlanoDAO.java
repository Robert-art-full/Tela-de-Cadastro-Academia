package dao;

import conexao.Conexao;
import modelo.Plano;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanoDAO {

    public void inserir(Plano plano) {
        String sql = "INSERT INTO plano (nome, descricao, valor, duracao_meses) VALUES (?, ?, ?, ?)";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, plano.getNome());
            ps.setString(2, plano.getDescricao());
            ps.setDouble(3, plano.getValor());
            ps.setInt(4, plano.getDuracaoMeses());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RuntimeException("Ja existe um plano com esse nome.", e);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
    }

    public void atualizar(Plano plano) {
        String sql = "UPDATE plano SET nome=?, descricao=?, valor=?, duracao_meses=? WHERE id=?";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, plano.getNome());
            ps.setString(2, plano.getDescricao());
            ps.setDouble(3, plano.getValor());
            ps.setInt(4, plano.getDuracaoMeses());
            ps.setInt(5, plano.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RuntimeException("Ja existe um plano com esse nome.", e);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
    }

    public boolean deletar(int id) {
        String sql = "DELETE FROM plano WHERE id=?";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false; // FK: plano vinculado a alunos
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
    }

    public List<Plano> listar() {
        List<Plano> planos = new ArrayList<>();
        String sql = "SELECT * FROM plano ORDER BY nome";
        Connection con = Conexao.getConexao();
        Statement st = null;
        try {
            st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Plano p = new Plano();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setDescricao(rs.getString("descricao"));
                p.setValor(rs.getDouble("valor"));
                p.setDuracaoMeses(rs.getInt("duracao_meses"));
                planos.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (st != null) st.close(); } catch (SQLException e) { e.printStackTrace(); }
            Conexao.fecharConexao(con);
        }
        return planos;
    }

    public Plano buscarPorId(int id) {
        String sql = "SELECT * FROM plano WHERE id=?";
        Connection con = Conexao.getConexao();
        PreparedStatement ps = null;
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Plano p = new Plano();
                p.setId(rs.getInt("id"));
                p.setNome(rs.getString("nome"));
                p.setDescricao(rs.getString("descricao"));
                p.setValor(rs.getDouble("valor"));
                p.setDuracaoMeses(rs.getInt("duracao_meses"));
                return p;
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