package view;

import dao.AlunoDAO;
import dao.InstrutorDAO;
import dao.TreinoDAO;
import modelo.Aluno;
import modelo.Instrutor;
import modelo.Treino;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaTreino extends JFrame {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private TreinoDAO treinoDAO = new TreinoDAO();
    private AlunoDAO alunoDAO = new AlunoDAO();
    private InstrutorDAO instrutorDAO = new InstrutorDAO();

    private JTextField txtDescricao, txtFrequencia, txtDuracao;
    private JComboBox<Aluno> cbAluno;
    private JComboBox<Instrutor> cbInstrutor;
    private int idSelecionado = -1;

    public TelaTreino() {
        setTitle("Gestao de Treinos");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        inicializarComponentes();
        carregarTabela();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(231, 76, 60), 2), "Dados do Treino"));
        painelForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtDescricao = criarCampo(25);
        txtFrequencia = criarCampo(8);
        txtDuracao = criarCampo(8);
        cbAluno = new JComboBox<>();
        cbAluno.setFont(new Font("Arial", Font.PLAIN, 13));
        cbInstrutor = new JComboBox<>();
        cbInstrutor.setFont(new Font("Arial", Font.PLAIN, 13));

        for (Aluno a : alunoDAO.listar()) cbAluno.addItem(a);
        for (Instrutor i : instrutorDAO.listar()) cbInstrutor.addItem(i);

        gbc.gridx = 0; gbc.gridy = 0; painelForm.add(label("Descricao:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; painelForm.add(txtDescricao, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; painelForm.add(label("Frequencia/semana:"), gbc);
        gbc.gridx = 1; painelForm.add(txtFrequencia, gbc);
        gbc.gridx = 2; painelForm.add(label("Duracao (min):"), gbc);
        gbc.gridx = 3; painelForm.add(txtDuracao, gbc);

        gbc.gridx = 0; gbc.gridy = 2; painelForm.add(label("Aluno:"), gbc);
        gbc.gridx = 1; painelForm.add(cbAluno, gbc);
        gbc.gridx = 2; painelForm.add(label("Instrutor:"), gbc);
        gbc.gridx = 3; painelForm.add(cbInstrutor, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.add(criarBotao("Salvar",  new Color(46, 204, 113),  e -> salvar()));
        painelBotoes.add(criarBotao("Editar",  new Color(52, 152, 219),  e -> editar()));
        painelBotoes.add(criarBotao("Deletar", new Color(231, 76, 60),   e -> deletar()));
        painelBotoes.add(criarBotao("Limpar",  new Color(127, 140, 141), e -> limpar()));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(painelForm, BorderLayout.CENTER);
        topPanel.add(painelBotoes, BorderLayout.SOUTH);

        String[] colunas = {"ID", "Descricao", "Freq./semana", "Duracao (min)", "Aluno", "Instrutor", "Data"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setBackground(new Color(231, 76, 60));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setSelectionBackground(new Color(255, 220, 215));
        tabela.getSelectionModel().addListSelectionListener(e -> preencherFormulario());

        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(231, 76, 60)), "Lista de Treinos"));

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Treino t : treinoDAO.listar()) {
            modeloTabela.addRow(new Object[]{
                t.getId(), t.getDescricao(), t.getFrequenciaSemanal(), t.getDuracaoMinutos(),
                t.getAluno().getNome(), t.getInstrutor().getNome(), t.getDataCriacao()
            });
        }
    }

    private Integer lerInteiro(JTextField campo, String nomeCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) return 0;
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Campo \"" + nomeCampo + "\" aceita apenas numeros inteiros.\nExemplo: 5",
                "Valor invalido", JOptionPane.WARNING_MESSAGE);
            campo.requestFocus();
            return null;
        }
    }

    private void salvar() {
        if (txtDescricao.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Descricao e obrigatoria!", "Atencao", JOptionPane.WARNING_MESSAGE); return;
        }
        if (cbAluno.getItemCount() == 0 || cbInstrutor.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cadastre alunos e instrutores primeiro!", "Atencao", JOptionPane.WARNING_MESSAGE); return;
        }
        Integer freq = lerInteiro(txtFrequencia, "Frequencia/semana");
        if (freq == null) return;
        Integer dur = lerInteiro(txtDuracao, "Duracao (min)");
        if (dur == null) return;

        Treino t = new Treino();
        t.setDescricao(txtDescricao.getText().trim());
        t.setFrequenciaSemanal(freq);
        t.setDuracaoMinutos(dur);
        t.setAluno((Aluno) cbAluno.getSelectedItem());
        t.setInstrutor((Instrutor) cbInstrutor.getSelectedItem());
        treinoDAO.inserir(t);
        JOptionPane.showMessageDialog(this, "Treino salvo!");
        limpar(); carregarTabela();
    }

    private void editar() {
        if (idSelecionado == -1) { JOptionPane.showMessageDialog(this, "Selecione um treino!"); return; }
        Integer freq = lerInteiro(txtFrequencia, "Frequencia/semana");
        if (freq == null) return;
        Integer dur = lerInteiro(txtDuracao, "Duracao (min)");
        if (dur == null) return;

        Treino t = new Treino();
        t.setId(idSelecionado);
        t.setDescricao(txtDescricao.getText().trim());
        t.setFrequenciaSemanal(freq);
        t.setDuracaoMinutos(dur);
        t.setAluno((Aluno) cbAluno.getSelectedItem());
        t.setInstrutor((Instrutor) cbInstrutor.getSelectedItem());
        treinoDAO.atualizar(t);
        JOptionPane.showMessageDialog(this, "Treino atualizado!");
        limpar(); carregarTabela();
    }

    private void deletar() {
        if (idSelecionado == -1) { JOptionPane.showMessageDialog(this, "Selecione um treino!"); return; }
        int c = JOptionPane.showConfirmDialog(this, "Deseja excluir?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) { treinoDAO.deletar(idSelecionado); JOptionPane.showMessageDialog(this, "Treino excluido!"); limpar(); carregarTabela(); }
    }

    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) return;
        idSelecionado = (int) modeloTabela.getValueAt(linha, 0);
        txtDescricao.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtFrequencia.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtDuracao.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        String alunoNome = String.valueOf(modeloTabela.getValueAt(linha, 4));
        String instNome  = String.valueOf(modeloTabela.getValueAt(linha, 5));
        for (int i = 0; i < cbAluno.getItemCount(); i++)
            if (cbAluno.getItemAt(i).getNome().equals(alunoNome)) { cbAluno.setSelectedIndex(i); break; }
        for (int i = 0; i < cbInstrutor.getItemCount(); i++)
            if (cbInstrutor.getItemAt(i).getNome().equals(instNome)) { cbInstrutor.setSelectedIndex(i); break; }
    }

    private void limpar() {
        idSelecionado = -1;
        txtDescricao.setText(""); txtFrequencia.setText(""); txtDuracao.setText("");
        if (cbAluno.getItemCount() > 0) cbAluno.setSelectedIndex(0);
        if (cbInstrutor.getItemCount() > 0) cbInstrutor.setSelectedIndex(0);
        tabela.clearSelection();
    }

    private JTextField criarCampo(int colunas) {
        JTextField tf = new JTextField(colunas);
        tf.setFont(new Font("Arial", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(tf.getPreferredSize().width, 28));
        return tf;
    }

    private JLabel label(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        return lbl;
    }

    private JButton criarBotao(String texto, Color cor, java.awt.event.ActionListener acao) {
        JButton btn = new JButton(texto);
        btn.setBackground(cor); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false); btn.setOpaque(true); btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(110, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(acao);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(cor.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(cor); }
        });
        return btn;
    }
}