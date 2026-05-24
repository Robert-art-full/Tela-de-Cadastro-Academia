package dao;

import conexao.Conexao;
import modelo.Aluno;
import modelo.Instrutor;
import modelo.Treino;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TreinoDAO {

    public void inserir(Treino treino) {
        String sql = "INSERT INTO treino (descricao, frequencia_semanal, duracao_minutos, id_aluno, id_instrutor) VALUES (?, ?, ?, ?, ?)";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, treino.getDescricao());
            ps.setInt(2, treino.getFrequenciaSemanal());
            ps.setInt(3, treino.getDuracaoMinutos());
            ps.setInt(4, treino.getAluno().getId());
            ps.setInt(5, treino.getInstrutor().getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public void atualizar(Treino treino) {
        String sql = "UPDATE treino SET descricao=?, frequencia_semanal=?, duracao_minutos=?, id_aluno=?, id_instrutor=? WHERE id=?";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, treino.getDescricao());
            ps.setInt(2, treino.getFrequenciaSemanal());
            ps.setInt(3, treino.getDuracaoMinutos());
            ps.setInt(4, treino.getAluno().getId());
            ps.setInt(5, treino.getInstrutor().getId());
            ps.setInt(6, treino.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public void deletar(int id) {
        String sql = "DELETE FROM treino WHERE id=?";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public List<Treino> listar() {
        List<Treino> treinos = new ArrayList<>();
        String sql = "SELECT t.*, a.nome as aluno_nome, i.nome as instrutor_nome FROM treino t " +
                     "JOIN aluno a ON t.id_aluno = a.id " +
                     "JOIN instrutor i ON t.id_instrutor = i.id";
        Connection con = Conexao.getConexao();
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Treino t = new Treino();
                t.setId(rs.getInt("id"));
                t.setDescricao(rs.getString("descricao"));
                t.setFrequenciaSemanal(rs.getInt("frequencia_semanal"));
                t.setDuracaoMinutos(rs.getInt("duracao_minutos"));
                t.setDataCriacao(rs.getDate("data_criacao"));

                Aluno a = new Aluno();
                a.setId(rs.getInt("id_aluno"));
                a.setNome(rs.getString("aluno_nome"));
                t.setAluno(a);

                Instrutor i = new Instrutor();
                i.setId(rs.getInt("id_instrutor"));
                i.setNome(rs.getString("instrutor_nome"));
                t.setInstrutor(i);

                treinos.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
        return treinos;
    }
}