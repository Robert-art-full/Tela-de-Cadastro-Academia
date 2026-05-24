package dao;

import conexao.Conexao;
import modelo.Aluno;
import modelo.Plano;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlunoDAO {

    public void inserir(Aluno aluno) {
        String sql = "INSERT INTO aluno (nome, cpf, data_nascimento, telefone, email, peso, altura, objetivo, id_plano) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, aluno.getNome());
            ps.setString(2, aluno.getCpf());
            ps.setDate(3, aluno.getDataNascimento() != null ? new java.sql.Date(aluno.getDataNascimento().getTime()) : null);
            ps.setString(4, aluno.getTelefone());
            ps.setString(5, aluno.getEmail());
            ps.setDouble(6, aluno.getPeso());
            ps.setDouble(7, aluno.getAltura());
            ps.setString(8, aluno.getObjetivo());
            ps.setInt(9, aluno.getPlano() != null ? aluno.getPlano().getId() : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public void atualizar(Aluno aluno) {
        String sql = "UPDATE aluno SET nome=?, cpf=?, data_nascimento=?, telefone=?, email=?, peso=?, altura=?, objetivo=?, id_plano=? WHERE id=?";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, aluno.getNome());
            ps.setString(2, aluno.getCpf());
            ps.setDate(3, aluno.getDataNascimento() != null ? new java.sql.Date(aluno.getDataNascimento().getTime()) : null);
            ps.setString(4, aluno.getTelefone());
            ps.setString(5, aluno.getEmail());
            ps.setDouble(6, aluno.getPeso());
            ps.setDouble(7, aluno.getAltura());
            ps.setString(8, aluno.getObjetivo());
            ps.setInt(9, aluno.getPlano() != null ? aluno.getPlano().getId() : 0);
            ps.setInt(10, aluno.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
    }

    public void deletar(int id) {
        String sql = "DELETE FROM aluno WHERE id=?";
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

    public List<Aluno> listar() {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT a.*, p.nome as plano_nome, p.valor as plano_valor, p.duracao_meses FROM aluno a LEFT JOIN plano p ON a.id_plano = p.id";
        Connection con = Conexao.getConexao();
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Aluno a = new Aluno();
                a.setId(rs.getInt("id"));
                a.setNome(rs.getString("nome"));
                a.setCpf(rs.getString("cpf"));
                a.setDataNascimento(rs.getDate("data_nascimento"));
                a.setTelefone(rs.getString("telefone"));
                a.setEmail(rs.getString("email"));
                a.setPeso(rs.getDouble("peso"));
                a.setAltura(rs.getDouble("altura"));
                a.setObjetivo(rs.getString("objetivo"));
                a.setDataMatricula(rs.getDate("data_matricula"));

                Plano p = new Plano();
                p.setId(rs.getInt("id_plano"));
                p.setNome(rs.getString("plano_nome"));
                p.setValor(rs.getDouble("plano_valor"));
                p.setDuracaoMeses(rs.getInt("duracao_meses"));
                a.setPlano(p);

                alunos.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
        return alunos;
    }

    public Aluno buscarPorId(int id) {
        String sql = "SELECT a.*, p.nome as plano_nome, p.valor as plano_valor, p.duracao_meses FROM aluno a LEFT JOIN plano p ON a.id_plano = p.id WHERE a.id=?";
        Connection con = Conexao.getConexao();
        try {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Aluno a = new Aluno();
                a.setId(rs.getInt("id"));
                a.setNome(rs.getString("nome"));
                a.setCpf(rs.getString("cpf"));
                a.setDataNascimento(rs.getDate("data_nascimento"));
                a.setTelefone(rs.getString("telefone"));
                a.setEmail(rs.getString("email"));
                a.setPeso(rs.getDouble("peso"));
                a.setAltura(rs.getDouble("altura"));
                a.setObjetivo(rs.getString("objetivo"));
                a.setDataMatricula(rs.getDate("data_matricula"));

                Plano p = new Plano();
                p.setId(rs.getInt("id_plano"));
                p.setNome(rs.getString("plano_nome"));
                p.setValor(rs.getDouble("plano_valor"));
                p.setDuracaoMeses(rs.getInt("duracao_meses"));
                a.setPlano(p);

                return a;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(con);
        }
        return null;
    }
}