package br.com.lanhouse.view;

import br.com.lanhouse.dao.ClienteDAO;
import br.com.lanhouse.model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class TelaClientes extends JFrame {

    private JTextField nomeField, cpfField, telefoneField, emailField;
    private JTable tabela;
    private ClienteDAO dao = new ClienteDAO();

    public TelaClientes() {
        setTitle("Cadastro de Clientes");
        setSize(700, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Formulário ---
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        nomeField = new JTextField();
        cpfField = new JTextField();
        telefoneField = new JTextField();
        emailField = new JTextField();

        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        form.add(new JLabel("Nome:"));
        form.add(nomeField);

        form.add(new JLabel("CPF:"));
        form.add(cpfField);

        form.add(new JLabel("Telefone:"));
        form.add(telefoneField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        // Painel de botões (Salvar, Excluir)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton salvarBtn = new JButton("Salvar");
        JButton excluirBtn = new JButton("Excluir selecionado");
        btnPanel.add(salvarBtn);
        btnPanel.add(excluirBtn);

        form.add(new JLabel()); // espaço
        form.add(btnPanel);

        add(form, BorderLayout.NORTH);

        // --- Tabela ---
        tabela = new JTable();
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        // Ações dos botões
        salvarBtn.addActionListener(e -> salvarCliente());
        excluirBtn.addActionListener(e -> excluirClienteSelecionado());

        // Atualiza a tabela ao abrir
        atualizarTabela();
    }

    private void salvarCliente() {
        String nome = nomeField.getText().trim();
        String cpf = cpfField.getText().trim();
        String telefone = telefoneField.getText().trim();
        String email = emailField.getText().trim();

        // Validações simples
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O nome é obrigatório.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O CPF é obrigatório.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente c = new Cliente();
        c.setNome(nome);
        c.setCpf(cpf);
        c.setTelefone(telefone);
        c.setEmail(email);

        try {
            dao.salvar(c);
            JOptionPane.showMessageDialog(this, "Cliente salvo com sucesso!");
            limparFormulario();
            atualizarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirClienteSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir.", "Atenção", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Id está na primeira coluna (conforme model criado em atualizarTabela)
        Object idObj = tabela.getModel().getValueAt(linha, 0);
        if (idObj == null) {
            JOptionPane.showMessageDialog(this, "Não foi possível obter o id do cliente selecionado.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = Integer.parseInt(idObj.toString());

        int opc = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir o cliente selecionado?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opc != JOptionPane.YES_OPTION) return;

        try {
            dao.excluir(id);
            JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!");
            atualizarTabela();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limparFormulario() {
        nomeField.setText("");
        cpfField.setText("");
        telefoneField.setText("");
        emailField.setText("");
    }

    private void atualizarTabela() {
        ArrayList<Cliente> lista = (ArrayList<Cliente>) dao.listar();

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Nome", "CPF", "Telefone", "Email"},
                0
        );

        for (Cliente c : lista) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getNome(),
                    c.getCpf(),
                    c.getTelefone(),
                    c.getEmail()
            });
        }

        tabela.setModel(model);

        // Ajustes estéticos / colunas
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40); // ID
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200); // Nome
    }
}
