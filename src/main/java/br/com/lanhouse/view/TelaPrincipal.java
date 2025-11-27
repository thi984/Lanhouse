package br.com.lanhouse.view;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        super("Sistema Lan House");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JMenuBar menu = new JMenuBar();

        JMenu cadastros = new JMenu("Cadastros");
        JMenuItem clientes = new JMenuItem("Clientes");
        JMenuItem computadores = new JMenuItem("Computadores");
        JMenuItem sessoes = new JMenuItem("Sessões");

        // Abre as telas correspondentes quando o item do menu for clicado
        clientes.addActionListener(e -> new TelaClientes().setVisible(true));
        computadores.addActionListener(e -> new TelaComputadores().setVisible(true));
        sessoes.addActionListener(e -> new TelaSessao().setVisible(true));

        cadastros.add(clientes);
        cadastros.add(computadores);
        cadastros.add(sessoes);

        menu.add(cadastros);
        setJMenuBar(menu);

        // Um painel simples no centro
        JLabel label = new JLabel("Bem-vindo ao sistema da Lan House", SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(18f));
        add(label, BorderLayout.CENTER);
    }

    // NÃO sobrescreva setVisible; use o herdado de JFrame
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TelaPrincipal t = new TelaPrincipal();
            t.setVisible(true);
        });
    }
}
