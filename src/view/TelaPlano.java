package view;

import dao.PlanoDAO;
import modelo.Plano;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TelaPlano extends JFrame {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private PlanoDAO planoDAO = new PlanoDAO();

    private JTextField txtNome, txtDescricao, txtValor, txtDuracao;
    private int idSelecionado = -1;

    public TelaPlano() {
        setTitle("Gestao de Planos");
        setSize(800, 500);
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
            BorderFactory.createLineBorder(new Color(155, 89, 182), 2), "Dados do Plano"));
        painelForm.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtNome      = criarCampo(20);
        txtDescricao = criarCampo(30);
        txtValor     = criarCampo(10);
        txtDuracao   = criarCampo(10);

        gbc.gridx = 0; gbc.gridy = 0; painelForm.add(label("Nome:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; painelForm.add(txtNome, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; painelForm.add(label("Descricao:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; painelForm.add(txtDescricao, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; painelForm.add(label("Valor (R$):"), gbc);
        gbc.gridx = 1; painelForm.add(txtValor, gbc);
        gbc.gridx = 2; painelForm.add(label("Duracao (meses):"), gbc);
        gbc.gridx = 3; painelForm.add(txtDuracao, gbc);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.add(criarBotao("Salvar",  new Color(46, 204, 113),  e -> salvar()));
        painelBotoes.add(criarBotao("Editar",  new Color(52, 152, 219),  e -> editar()));
        painelBotoes.add(criarBotao("Deletar", new Color(231, 76, 60),   e -> deletar()));
        painelBotoes.add(criarBotao("Limpar",  new Color(127, 140, 141), e -> limpar()));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(painelForm, BorderLayout.CENTER);
        topPanel.add(painelBotoes, BorderLayout.SOUTH);

        String[] colunas = {"ID", "Nome", "Descricao", "Valor", "Duracao (meses)"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(26);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setBackground(new Color(155, 89, 182));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 30));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setSelectionBackground(new Color(235, 210, 255));
        tabela.getSelectionModel().addListSelectionListener(e -> preencherFormulario());

        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(250);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182)), "Lista de Planos"));

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Plano p : planoDAO.listar()) {
            modeloTabela.addRow(new Object[]{
                p.getId(), p.getNome(), p.getDescricao(),
                // Guardar o double direto, sem formatar — evita problema de parse depois
                p.getValor(),
                p.getDuracaoMeses()
            });
        }
    }

    private void salvar() {
        if (txtNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e obrigatorio!", "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Plano p = new Plano();
            p.setNome(txtNome.getText().trim());
            p.setDescricao(txtDescricao.getText().trim());
            p.setValor(txtValor.getText().isEmpty() ? 0 : Double.parseDouble(txtValor.getText().replace(",", ".")));
            p.setDuracaoMeses(txtDuracao.getText().isEmpty() ? 1 : Integer.parseInt(txtDuracao.getText().trim()));
            planoDAO.inserir(p);
            JOptionPane.showMessageDialog(this, "Plano salvo!");
            limpar();
            carregarTabela();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor ou duracao invalidos!", "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um plano!");
            return;
        }
        try {
            Plano p = new Plano();
            p.setId(idSelecionado);
            p.setNome(txtNome.getText().trim());
            p.setDescricao(txtDescricao.getText().trim());
            p.setValor(txtValor.getText().isEmpty() ? 0 : Double.parseDouble(txtValor.getText().replace(",", ".")));
            p.setDuracaoMeses(txtDuracao.getText().isEmpty() ? 1 : Integer.parseInt(txtDuracao.getText().trim()));
            planoDAO.atualizar(p);
            JOptionPane.showMessageDialog(this, "Plano atualizado!");
            limpar();
            carregarTabela();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Valor ou duracao invalidos!", "Atencao", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletar() {
        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um plano!");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Deseja excluir este plano?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            boolean deletou = planoDAO.deletar(idSelecionado);
            if (deletou) {
                JOptionPane.showMessageDialog(this, "Plano excluido!");
                limpar();
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Nao e possivel excluir este plano.\n" +
                    "Ele esta vinculado a um ou mais alunos.\n" +
                    "Remova os alunos desse plano primeiro.",
                    "Exclusao Bloqueada", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) return;
        idSelecionado = (int) modeloTabela.getValueAt(linha, 0);
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtDescricao.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        // Valor guardado como Double — apenas converter para string sem formatação R$
        txtValor.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        txtDuracao.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
    }

    private void limpar() {
        idSelecionado = -1;
        txtNome.setText(""); txtDescricao.setText("");
        txtValor.setText(""); txtDuracao.setText("");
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