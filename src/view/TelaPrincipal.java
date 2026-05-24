package view;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        setTitle("Sistema de Gestão - Academia");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painelFundo = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(20, 20, 40), getWidth(), getHeight(), new Color(40, 60, 100));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // Cabeçalho
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(30, 40, 20, 40));

        JLabel titulo = new JLabel("ACADEMIA", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial Black", Font.BOLD, 36));
        titulo.setForeground(new Color(255, 200, 50));

        JLabel subtitulo = new JLabel("Sistema de Gestao", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitulo.setForeground(new Color(180, 200, 255));

        cabecalho.add(titulo, BorderLayout.CENTER);
        cabecalho.add(subtitulo, BorderLayout.SOUTH);

        // Grade de botões
        JPanel painelBotoes = new JPanel(new GridLayout(2, 3, 20, 20));
        painelBotoes.setOpaque(false);
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(20, 60, 40, 60));

        painelBotoes.add(criarBotao("Alunos",      new Color(52, 152, 219),  e -> new TelaAluno().setVisible(true)));
        painelBotoes.add(criarBotao("Instrutores",  new Color(46, 204, 113),  e -> new TelaInstrutor().setVisible(true)));
        painelBotoes.add(criarBotao("Planos",       new Color(155, 89, 182),  e -> new TelaPlano().setVisible(true)));
        painelBotoes.add(criarBotao("Treinos",      new Color(231, 76, 60),   e -> new TelaTreino().setVisible(true)));
        painelBotoes.add(criarBotao("Avaliacoes",   new Color(241, 196, 15),  e -> new TelaAvaliacaoFisica().setVisible(true)));
        painelBotoes.add(criarBotao("Sair",         new Color(127, 140, 141), e -> System.exit(0)));

        painelFundo.add(cabecalho, BorderLayout.NORTH);
        painelFundo.add(painelBotoes, BorderLayout.CENTER);

        setContentPane(painelFundo);
    }

    private JButton criarBotao(String texto, Color cor, java.awt.event.ActionListener acao) {
        JButton btn = new JButton(texto);
        btn.setBackground(cor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(acao);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(cor.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(cor); }
        });
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // NimbuLookAndFeel respeita cores customizadas no Windows
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            new TelaPrincipal().setVisible(true);
        });
    }
}