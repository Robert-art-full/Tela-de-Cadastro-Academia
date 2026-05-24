package view;

import dao.InstrutorDAO;
import modelo.Instrutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaInstrutor extends JFrame {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private InstrutorDAO instrutorDAO = new InstrutorDAO();

    private JTextField txtNome, txtCpf, txtTelefone, txtEmail, txtEspecialidade;
    private int idSelecionado = -1;

    public TelaInstrutor() {
        setTitle("Gestao de Instrutores");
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
            BorderFactory.createLineBorder(new Color(46, 204, 113), 2), "Dados do Instrutor"));
        painelForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome          = criarCampo(20);
        txtCpf           = criarCampo(15);
        txtTelefone      = criarCampo(15);
        txtEmail         = criarCampo(25);
        txtEspecialidade = criarCampo(20);

        gbc.gridx = 0; gbc.gridy = 0; painelForm.add(label("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; painelForm.add(txtNome, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; painelForm.add(label("CPF:"), gbc);
        gbc.gridx = 1; painelForm.add(txtCpf, gbc);
        gbc.gridx = 2; painelForm.add(label("Telefone:"), gbc);
        gbc.gridx = 3; painelForm.add(txtTelefone, gbc);

        gbc.gridx = 0; gbc.gridy = 2; painelForm.add(label("Email:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; painelForm.add(txtEmail, gbc);
        gbc.gridwidth = 1;
        gbc.gridx = 3; painelForm.add(label("Especialidade:"), gbc);
        gbc.gridx = 4; painelForm.add(txtEspecialidade, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.add(criarBotao("Salvar",  new Color(46, 204, 113),  e -> salvar()));
        painelBotoes.add(criarBotao("Editar",  new Color(52, 152, 219),  e -> editar()));
        painelBotoes.add(criarBotao("Deletar", new Color(231, 76, 60),   e -> deletar()));
        painelBotoes.add(criarBotao("Limpar",  new Color(127, 140, 141), e -> limpar()));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(painelForm, BorderLayout.CENTER);
        topPanel.add(painelBotoes, BorderLayout.SOUTH);

        String[] colunas = {"ID", "Nome", "CPF", "Telefone", "Email", "Especialidade"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setBackground(new Color(46, 204, 113));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setSelectionBackground(new Color(210, 245, 220));
        tabela.getSelectionModel().addListSelectionListener(e -> preencherFormulario());

        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(130);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(46, 204, 113)), "Lista de Instrutores"));

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Instrutor i : instrutorDAO.listar()) {
            modeloTabela.addRow(new Object[]{i.getId(), i.getNome(), i.getCpf(),
                i.getTelefone(), i.getEmail(), i.getEspecialidade()});
        }
    }

    private void salvar() {
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e obrigatorio!", "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Instrutor i = new Instrutor();
            i.setNome(txtNome.getText().trim());
            i.setCpf(txtCpf.getText().trim());
            i.setTelefone(txtTelefone.getText().trim());
            i.setEmail(txtEmail.getText().trim());
            i.setEspecialidade(txtEspecialidade.getText().trim());
            instrutorDAO.inserir(i);
            JOptionPane.showMessageDialog(this, "Instrutor salvo!");
            limpar();
            carregarTabela();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "CPF Duplicado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um instrutor!");
            return;
        }
        try {
            Instrutor i = new Instrutor();
            i.setId(idSelecionado);
            i.setNome(txtNome.getText().trim());
            i.setCpf(txtCpf.getText().trim());
            i.setTelefone(txtTelefone.getText().trim());
            i.setEmail(txtEmail.getText().trim());
            i.setEspecialidade(txtEspecialidade.getText().trim());
            instrutorDAO.atualizar(i);
            JOptionPane.showMessageDialog(this, "Instrutor atualizado!");
            limpar();
            carregarTabela();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "CPF Duplicado", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um instrutor!");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Deseja excluir este instrutor?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            boolean deletou = instrutorDAO.deletar(idSelecionado);
            if (deletou) {
                JOptionPane.showMessageDialog(this, "Instrutor excluido!");
                limpar();
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Nao e possivel excluir este instrutor.\n" +
                    "Ele possui treinos ou avaliacoes vinculadas.\n" +
                    "Remova os registros relacionados primeiro.",
                    "Exclusao Bloqueada", JOptionPane.WARNING_MESSAGE);
            }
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
        txtEspecialidade.setText(String.valueOf(modeloTabela.getValueAt(linha, 5)));
    }

    private void limpar() {
        idSelecionado = -1;
        txtNome.setText(""); txtCpf.setText(""); txtTelefone.setText("");
        txtEmail.setText(""); txtEspecialidade.setText("");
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