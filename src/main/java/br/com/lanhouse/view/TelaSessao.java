package br.com.lanhouse.view;

import br.com.lanhouse.dao.SessaoDAO;
import br.com.lanhouse.dao.ComputadorDAO;
import br.com.lanhouse.dao.ClienteDAO;
import br.com.lanhouse.model.Sessao;
import br.com.lanhouse.model.Cliente;
import br.com.lanhouse.model.Computador;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class TelaSessao extends JFrame {
    private SessaoDAO sessaoDAO = new SessaoDAO();
    private ClienteDAO clienteDAO = new ClienteDAO();
    private ComputadorDAO computadorDAO = new ComputadorDAO();

    private JComboBox<Cliente> cbCliente;
    private JComboBox<Computador> cbComputador;

    public TelaSessao(){
        setTitle("Gestão de Sessões");
        setSize(450,220);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3,2,8,8));

        cbCliente = new JComboBox<>();
        cbComputador = new JComboBox<>();

        JButton iniciar = new JButton("Iniciar Sessão");
        JButton finalizar = new JButton("Finalizar Sessão (manual)");

        add(new JLabel("Cliente:")); add(cbCliente);
        add(new JLabel("Computador:")); add(cbComputador);
        add(iniciar); add(finalizar);

        // Listener do botão INICIAR (com validações)
        iniciar.addActionListener(e -> {
            Cliente selC = (Cliente) cbCliente.getSelectedItem();
            Computador selPc = (Computador) cbComputador.getSelectedItem();

            if (selC == null || selPc == null) {
                JOptionPane.showMessageDialog(this, "Selecione cliente e computador", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Verifica se o computador já está ocupado
            if ("Ocupado".equalsIgnoreCase(selPc.getStatus())) {
                JOptionPane.showMessageDialog(this, "O computador selecionado já está ocupado.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Verifica se o cliente já possui uma sessão ativa
            if (sessaoDAO.clienteTemSessaoAtiva(selC.getId())) {
                JOptionPane.showMessageDialog(this,
                        "O cliente \"" + selC.getNome() + "\" já possui um computador em uso.",
                        "Sessão ativa",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Inicia a sessão
            try {
                Sessao s = new Sessao();
                s.setIdCliente(selC.getId());
                s.setIdComputador(selPc.getId());
                s.setInicio(LocalDateTime.now().toString());
                s.setFim(null);

                sessaoDAO.salvar(s);
                computadorDAO.atualizarStatus(selPc.getId(), "Ocupado");

                JOptionPane.showMessageDialog(this, "Sessão iniciada com sucesso!");
                carregarListas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao iniciar sessão: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Listener do botão FINALIZAR (simplificação: lista sessões ativas e permite escolher)
        finalizar.addActionListener(e -> {
            List<Sessao> ativas = sessaoDAO.listarAtivas();
            if (ativas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Não há sessões ativas", "Informação", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Monta um array de descrições para escolha
            String[] opcoes = new String[ativas.size()];
            for (int i = 0; i < ativas.size(); i++) {
                Sessao s = ativas.get(i);
                opcoes[i] = "Sessão ID " + s.getId() + " - ClienteID: " + s.getIdCliente() + " - ComputadorID: " + s.getIdComputador();
            }

            String escolha = (String) JOptionPane.showInputDialog(this,
                    "Escolha a sessão para finalizar:",
                    "Finalizar sessão",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opcoes,
                    opcoes[0]);

            if (escolha == null) return; // cancelou

            // Extrai o id da sessão da string escolhida
            try {
                int selIndex = -1;
                for (int i = 0; i < opcoes.length; i++) {
                    if (opcoes[i].equals(escolha)) { selIndex = i; break; }
                }
                if (selIndex == -1) return;

                Sessao s = ativas.get(selIndex);
                sessaoDAO.finalizar(s.getId(), LocalDateTime.now().toString());

                // Atualiza status do computador usado por essa sessão para "Livre"
                computadorDAO.atualizarStatus(s.getIdComputador(), "Livre");

                JOptionPane.showMessageDialog(this, "Sessão finalizada com sucesso!");
                carregarListas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao finalizar sessão: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        carregarListas();
    }

    private void carregarListas(){
        cbCliente.removeAllItems();
        for(Cliente c: clienteDAO.listar()) cbCliente.addItem(c);

        cbComputador.removeAllItems();
        for(Computador p: computadorDAO.listar()) cbComputador.addItem(p);
    }
}
