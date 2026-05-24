package modelo;

import java.util.Date;

public class AvaliacaoFisica {
    private int id;
    private Date dataAvaliacao;
    private double peso;
    private double altura;
    private double imc;
    private double percentualGordura;
    private String observacoes;
    private Aluno aluno;
    private Instrutor instrutor;

    public AvaliacaoFisica() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Date getDataAvaliacao() { return dataAvaliacao; }
    public void setDataAvaliacao(Date dataAvaliacao) { this.dataAvaliacao = dataAvaliacao; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }

    public double getAltura() { return altura; }
    public void setAltura(double altura) { this.altura = altura; }

    public double getImc() { return imc; }
    public void setImc(double imc) { this.imc = imc; }

    public double getPercentualGordura() { return percentualGordura; }
    public void setPercentualGordura(double percentualGordura) { this.percentualGordura = percentualGordura; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }

    public Instrutor getInstrutor() { return instrutor; }
    public void setInstrutor(Instrutor instrutor) { this.instrutor = instrutor; }
}