package dao;

import conexao.Conexao;
import modelo.Aluno;
import modelo.AvaliacaoFisica;
import modelo.Instrutor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AvaliacaoFisicaDAO {

    public void inserir(AvaliacaoFisica av) {
        String sql = "INSERT INTO avaliacao_fisica (data_avaliacao, peso, altura, imc, percentual_gordura, observacoes, id_aluno, id_instrutor) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDate(1, new java.sql.Date(av.getDataAvaliacao().getTime()));
            ps.setDouble(2, av.getPeso());
            ps.setDouble(3, av.getAltura());
            ps.setDouble(4, av.getImc());
            ps.setDouble(5, av.getPercentualGordura());
            ps.setString(6, av.getObservacoes());
            ps.setInt(7, av.getAluno().getId());
            ps.setInt(8, av.getInstrutor().getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public void deletar(int id) {
        String sql = "DELETE FROM avaliacao_fisica WHERE id=?";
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

    public List<AvaliacaoFisica> listar() {
        List<AvaliacaoFisica> lista = new ArrayList<>();
        String sql = "SELECT av.*, a.nome as aluno_nome, i.nome as instrutor_nome FROM avaliacao_fisica av " +
                     "JOIN aluno a ON av.id_aluno = a.id " +
                     "JOIN instrutor i ON av.id_instrutor = i.id";
        Connection con = Conexao.getConexao();
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                AvaliacaoFisica av = new AvaliacaoFisica();
                av.setId(rs.getInt("id"));
                av.setDataAvaliacao(rs.getDate("data_avaliacao"));
                av.setPeso(rs.getDouble("peso"));
                av.setAltura(rs.getDouble("altura"));
                av.setImc(rs.getDouble("imc"));
                av.setPercentualGordura(rs.getDouble("percentual_gordura"));
                av.setObservacoes(rs.getString("observacoes"));

                Aluno a = new Aluno();
                a.setId(rs.getInt("id_aluno"));
                a.setNome(rs.getString("aluno_nome"));
                av.setAluno(a);

                Instrutor i = new Instrutor();
                i.setId(rs.getInt("id_instrutor"));
                i.setNome(rs.getString("instrutor_nome"));
                av.setInstrutor(i);

                lista.add(av);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
        return lista;
    }
}