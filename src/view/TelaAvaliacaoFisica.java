package view;

import dao.AlunoDAO;
import dao.AvaliacaoFisicaDAO;
import dao.InstrutorDAO;
import modelo.Aluno;
import modelo.AvaliacaoFisica;
import modelo.Instrutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;

public class TelaAvaliacaoFisica extends JFrame {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private AvaliacaoFisicaDAO avaliacaoDAO = new AvaliacaoFisicaDAO();
    private AlunoDAO alunoDAO = new AlunoDAO();
    private InstrutorDAO instrutorDAO = new InstrutorDAO();

    private JTextField txtPeso, txtAltura, txtImc, txtGordura, txtObservacoes;
    private JComboBox<Aluno> cbAluno;
    private JComboBox<Instrutor> cbInstrutor;
    private int idSelecionado = -1;

    public TelaAvaliacaoFisica() {
        setTitle("Avaliacoes Fisicas");
        setSize(950, 580);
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
            BorderFactory.createLineBorder(new Color(241, 196, 15), 2), "Dados da Avaliacao Fisica"));
        painelForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtPeso        = criarCampo(10);
        txtAltura      = criarCampo(10);
        txtImc         = criarCampo(10);
        txtImc.setEditable(false);
        txtImc.setBackground(new Color(235, 235, 235));
        txtGordura     = criarCampo(10);
        txtObservacoes = criarCampo(30);
        cbAluno        = new JComboBox<>();
        cbAluno.setFont(new Font("Arial", Font.PLAIN, 13));
        cbInstrutor    = new JComboBox<>();
        cbInstrutor.setFont(new Font("Arial", Font.PLAIN, 13));

        for (Aluno a : alunoDAO.listar()) cbAluno.addItem(a);
        for (Instrutor i : instrutorDAO.listar()) cbInstrutor.addItem(i);

        // Calcular IMC automaticamente
        txtPeso.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) { calcularIMC(); }
        });
        txtAltura.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) { calcularIMC(); }
        });

        gbc.gridx = 0; gbc.gridy = 0; painelForm.add(label("Aluno:"), gbc);
        gbc.gridx = 1; painelForm.add(cbAluno, gbc);
        gbc.gridx = 2; painelForm.add(label("Instrutor:"), gbc);
        gbc.gridx = 3; painelForm.add(cbInstrutor, gbc);

        gbc.gridx = 0; gbc.gridy = 1; painelForm.add(label("Peso (kg):"), gbc);
        gbc.gridx = 1; painelForm.add(txtPeso, gbc);
        gbc.gridx = 2; painelForm.add(label("Altura (m):"), gbc);
        gbc.gridx = 3; painelForm.add(txtAltura, gbc);

        gbc.gridx = 0; gbc.gridy = 2; painelForm.add(label("IMC (auto):"), gbc);
        gbc.gridx = 1; painelForm.add(txtImc, gbc);
        gbc.gridx = 2; painelForm.add(label("% Gordura:"), gbc);
        gbc.gridx = 3; painelForm.add(txtGordura, gbc);

        gbc.gridx = 0; gbc.gridy = 3; painelForm.add(label("Observacoes:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; painelForm.add(txtObservacoes, gbc);
        gbc.gridwidth = 1;

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.add(criarBotao("Salvar",  new Color(46, 204, 113),  e -> salvar()));
        painelBotoes.add(criarBotao("Deletar", new Color(231, 76, 60),   e -> deletar()));
        painelBotoes.add(criarBotao("Limpar",  new Color(127, 140, 141), e -> limpar()));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(painelForm, BorderLayout.CENTER);
        topPanel.add(painelBotoes, BorderLayout.SOUTH);

        String[] colunas = {"ID", "Data", "Aluno", "Instrutor", "Peso", "Altura", "IMC", "% Gordura"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setBackground(new Color(241, 196, 15));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setSelectionBackground(new Color(255, 245, 200));
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha != -1) idSelecionado = (int) modeloTabela.getValueAt(linha, 0);
        });

        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(170);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(70);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(70);
        tabela.getColumnModel().getColumn(6).setPreferredWidth(70);
        tabela.getColumnModel().getColumn(7).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(241, 196, 15)), "Historico de Avaliacoes"));

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void calcularIMC() {
        try {
            double peso   = Double.parseDouble(txtPeso.getText().replace(",", "."));
            double altura = Double.parseDouble(txtAltura.getText().replace(",", "."));
            if (altura > 0) txtImc.setText(String.format("%.2f", peso / (altura * altura)));
        } catch (NumberFormatException e) {
            txtImc.setText("");
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (AvaliacaoFisica av : avaliacaoDAO.listar()) {
            modeloTabela.addRow(new Object[]{
                av.getId(), av.getDataAvaliacao(), av.getAluno().getNome(),
                av.getInstrutor().getNome(), av.getPeso(), av.getAltura(),
                av.getImc(), av.getPercentualGordura()
            });
        }
    }

    private void salvar() {
        if (cbAluno.getItemCount() == 0 || cbInstrutor.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cadastre alunos e instrutores primeiro!", "Atencao", JOptionPane.WARNING_MESSAGE); return;
        }
        AvaliacaoFisica av = new AvaliacaoFisica();
        av.setDataAvaliacao(new Date());
        av.setPeso(txtPeso.getText().isEmpty()    ? 0 : Double.parseDouble(txtPeso.getText().replace(",", ".")));
        av.setAltura(txtAltura.getText().isEmpty() ? 0 : Double.parseDouble(txtAltura.getText().replace(",", ".")));
        av.setImc(txtImc.getText().isEmpty()       ? 0 : Double.parseDouble(txtImc.getText().replace(",", ".")));
        av.setPercentualGordura(txtGordura.getText().isEmpty() ? 0 : Double.parseDouble(txtGordura.getText().replace(",", ".")));
        av.setObservacoes(txtObservacoes.getText().trim());
        av.setAluno((Aluno) cbAluno.getSelectedItem());
        av.setInstrutor((Instrutor) cbInstrutor.getSelectedItem());
        avaliacaoDAO.inserir(av);
        JOptionPane.showMessageDialog(this, "Avaliacao salva!");
        limpar(); carregarTabela();
    }

    private void deletar() {
        if (idSelecionado == -1) { JOptionPane.showMessageDialog(this, "Selecione uma avaliacao!"); return; }
        int c = JOptionPane.showConfirmDialog(this, "Deseja excluir?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) { avaliacaoDAO.deletar(idSelecionado); JOptionPane.showMessageDialog(this, "Avaliacao excluida!"); limpar(); carregarTabela(); }
    }

    private void limpar() {
        idSelecionado = -1;
        txtPeso.setText(""); txtAltura.setText(""); txtImc.setText("");
        txtGordura.setText(""); txtObservacoes.setText("");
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