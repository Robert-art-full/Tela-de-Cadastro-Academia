package view;

import dao.AlunoDAO;
import dao.PlanoDAO;
import modelo.Aluno;
import modelo.Plano;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaAluno extends JFrame {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private AlunoDAO alunoDAO = new AlunoDAO();
    private PlanoDAO planoDAO = new PlanoDAO();

    private JTextField txtNome, txtCpf, txtTelefone, txtEmail, txtPeso, txtAltura, txtObjetivo;
    private JComboBox<Plano> cbPlano;
    private int idSelecionado = -1;

    public TelaAluno() {
        setTitle("Gestao de Alunos");
        setSize(950, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        inicializarComponentes();
        carregarTabela();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 247, 250));

        // --- FORMULARIO ---
        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2), "Dados do Aluno"));
        painelForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome      = criarCampo(20);
        txtCpf       = criarCampo(15);
        txtTelefone  = criarCampo(15);
        txtEmail     = criarCampo(25);
        txtPeso      = criarCampo(10);
        txtAltura    = criarCampo(10);
        txtObjetivo  = criarCampo(25);
        cbPlano      = new JComboBox<>();
        cbPlano.setFont(new Font("Arial", Font.PLAIN, 13));

        for (Plano p : planoDAO.listar()) cbPlano.addItem(p);

        // Linha 0 - Nome
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; painelForm.add(label("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; painelForm.add(txtNome, gbc);

        // Linha 1 - CPF e Telefone
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; painelForm.add(label("CPF:"), gbc);
        gbc.gridx = 1; painelForm.add(txtCpf, gbc);
        gbc.gridx = 2; painelForm.add(label("Telefone:"), gbc);
        gbc.gridx = 3; painelForm.add(txtTelefone, gbc);

        // Linha 2 - Email
        gbc.gridx = 0; gbc.gridy = 2; painelForm.add(label("Email:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; painelForm.add(txtEmail, gbc);

        // Linha 3 - Peso e Altura
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 3; painelForm.add(label("Peso (kg):"), gbc);
        gbc.gridx = 1; painelForm.add(txtPeso, gbc);
        gbc.gridx = 2; painelForm.add(label("Altura (m):"), gbc);
        gbc.gridx = 3; painelForm.add(txtAltura, gbc);

        // Linha 4 - Objetivo e Plano
        gbc.gridx = 0; gbc.gridy = 4; painelForm.add(label("Objetivo:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; painelForm.add(txtObjetivo, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 3; painelForm.add(label("Plano:"), gbc);
        gbc.gridx = 4; painelForm.add(cbPlano, gbc);

        // --- BOTOES ---
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.add(criarBotao("Salvar",  new Color(46, 204, 113),  e -> salvar()));
        painelBotoes.add(criarBotao("Editar",  new Color(52, 152, 219),  e -> editar()));
        painelBotoes.add(criarBotao("Deletar", new Color(231, 76, 60),   e -> deletar()));
        painelBotoes.add(criarBotao("Limpar",  new Color(127, 140, 141), e -> limpar()));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(painelForm, BorderLayout.CENTER);
        topPanel.add(painelBotoes, BorderLayout.SOUTH);

        // --- TABELA ---
        String[] colunas = {"ID", "Nome", "CPF", "Telefone", "Email", "Peso", "Altura", "Objetivo", "Plano"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(26);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setBackground(new Color(52, 152, 219));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setSelectionBackground(new Color(210, 230, 255));
        tabela.getSelectionModel().addListSelectionListener(e -> preencherFormulario());

        // Ajustar largura das colunas
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);  // ID
        tabela.getColumnModel().getColumn(1).setPreferredWidth(150); // Nome
        tabela.getColumnModel().getColumn(2).setPreferredWidth(100); // CPF
        tabela.getColumnModel().getColumn(3).setPreferredWidth(90);  // Telefone
        tabela.getColumnModel().getColumn(4).setPreferredWidth(150); // Email
        tabela.getColumnModel().getColumn(5).setPreferredWidth(60);  // Peso
        tabela.getColumnModel().getColumn(6).setPreferredWidth(60);  // Altura
        tabela.getColumnModel().getColumn(7).setPreferredWidth(120); // Objetivo
        tabela.getColumnModel().getColumn(8).setPreferredWidth(80);  // Plano

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219)), "Lista de Alunos"));

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Aluno a : alunoDAO.listar()) {
            modeloTabela.addRow(new Object[]{
                a.getId(), a.getNome(), a.getCpf(), a.getTelefone(), a.getEmail(),
                a.getPeso(), a.getAltura(), a.getObjetivo(),
                a.getPlano() != null ? a.getPlano().getNome() : ""
            });
        }
    }

    private Double lerDouble(JTextField campo, String nomeCampo) {
        String texto = campo.getText().trim().replace(",", ".");
        if (texto.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Valor invalido no campo \"" + nomeCampo + "\". Use apenas numeros (ex: 1.75 ou 75.5).",
                "Atencao", JOptionPane.WARNING_MESSAGE);
            campo.requestFocus();
            return null;
        }
    }

    private void salvar() {
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e obrigatorio!", "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double peso = lerDouble(txtPeso, "Peso (kg)");
        if (peso == null) return;
        Double altura = lerDouble(txtAltura, "Altura (m)");
        if (altura == null) return;

        Aluno a = new Aluno();
        a.setNome(txtNome.getText().trim());
        a.setCpf(txtCpf.getText().trim());
        a.setTelefone(txtTelefone.getText().trim());
        a.setEmail(txtEmail.getText().trim());
        a.setPeso(peso);
        a.setAltura(altura);
        a.setObjetivo(txtObjetivo.getText().trim());
        a.setPlano((Plano) cbPlano.getSelectedItem());
        alunoDAO.inserir(a);
        JOptionPane.showMessageDialog(this, "Aluno salvo com sucesso!");
        limpar();
        carregarTabela();
    }

    private void editar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela!", "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Double peso = lerDouble(txtPeso, "Peso (kg)");
        if (peso == null) return;
        Double altura = lerDouble(txtAltura, "Altura (m)");
        if (altura == null) return;

        Aluno a = new Aluno();
        a.setId(idSelecionado);
        a.setNome(txtNome.getText().trim());
        a.setCpf(txtCpf.getText().trim());
        a.setTelefone(txtTelefone.getText().trim());
        a.setEmail(txtEmail.getText().trim());
        a.setPeso(peso);
        a.setAltura(altura);
        a.setObjetivo(txtObjetivo.getText().trim());
        a.setPlano((Plano) cbPlano.getSelectedItem());
        alunoDAO.atualizar(a);
        JOptionPane.showMessageDialog(this, "Aluno atualizado com sucesso!");
        limpar();
        carregarTabela();
    }

    private void deletar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela!", "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Deseja excluir este aluno?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            alunoDAO.deletar(idSelecionado);
            JOptionPane.showMessageDialog(this, "Aluno excluido!");
            limpar();
            carregarTabela();
        }
    }

    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) return;
        idSelecionado = (int) modeloTabela.getValueAt(linha, 0);
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtCpf.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtTelefone.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        txtEmail.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
        txtPeso.setText(String.valueOf(modeloTabela.getValueAt(linha, 5)));
        txtAltura.setText(String.valueOf(modeloTabela.getValueAt(linha, 6)));
        txtObjetivo.setText(String.valueOf(modeloTabela.getValueAt(linha, 7)));
        String planoNome = String.valueOf(modeloTabela.getValueAt(linha, 8));
        for (int i = 0; i < cbPlano.getItemCount(); i++) {
            if (cbPlano.getItemAt(i).getNome().equals(planoNome)) { cbPlano.setSelectedIndex(i); break; }
        }
    }

    private void limpar() {
        idSelecionado = -1;
        txtNome.setText(""); txtCpf.setText(""); txtTelefone.setText("");
        txtEmail.setText(""); txtPeso.setText(""); txtAltura.setText(""); txtObjetivo.setText("");
        if (cbPlano.getItemCount() > 0) cbPlano.setSelectedIndex(0);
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
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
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