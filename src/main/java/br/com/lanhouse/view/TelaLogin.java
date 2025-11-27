package br.com.lanhouse.view;

import br.com.lanhouse.database.DatabaseInitializer;

import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame {
    private JTextField emailField;
    private JPasswordField senhaField;

    public TelaLogin(){
        super("Login - LanHouse");
        setSize(350, 200);                  // forma correta em Java
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 2, 5, 5)); // GridLayout(rows, cols, hgap, vgap)

        // Inicializa DB (cria tabelas se necessário)
        DatabaseInitializer.initialize();

        emailField = new JTextField();
        senhaField = new JPasswordField();

        JButton btnLogin = new JButton("Entrar");
        btnLogin.addActionListener(e -> {
            // demo: qualquer email/senha aceita — aqui você pode validar com tabela usuarios no futuro
            dispose();
            new TelaPrincipal().setVisible(true);
        });

        add(new JLabel("Email:"));
        add(emailField);
        add(new JLabel("Senha:"));
        add(senhaField);
        add(new JLabel()); // célula vazia
        add(btnLogin);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
