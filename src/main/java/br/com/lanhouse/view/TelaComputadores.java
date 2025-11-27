package br.com.lanhouse.view;

import br.com.lanhouse.dao.ComputadorDAO;
import br.com.lanhouse.dao.SessaoDAO;
import br.com.lanhouse.model.Computador;
import br.com.lanhouse.model.Sessao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class TelaComputadores extends JFrame {
    private JTextField numeroField;
    private JTable tabela;
    private ComputadorDAO computadorDAO = new ComputadorDAO();
    private SessaoDAO sessaoDAO = new SessaoDAO();

    private javax.swing.Timer swingTimer; // Swing timer

    public TelaComputadores() {
        setTitle("Computadores");
        setSize(700, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel top = new JPanel(new FlowLayout());
        numeroField = new JTextField(5);
        JButton addBtn = new JButton("Adicionar");
        JButton excluirBtn = new JButton("Excluir selecionado");
        top.add(new JLabel("Número:"));
        top.add(numeroField);
        top.add(addBtn);
        top.add(excluirBtn);
        add(top, BorderLayout.NORTH);

        tabela = new JTable();
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        addBtn.addActionListener(e -> {
            try {
                int numero = Integer.parseInt(numeroField.getText().trim());
                Computador c = new Computador(numero, "Livre");
                computadorDAO.salvar(c);
                atualizar();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Número inválido", "Erro", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao adicionar computador: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Ação do botão EXCLUIR selecionado
        excluirBtn.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione um computador na tabela para excluir.", "Atenção", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Object idObj = tabela.getModel().getValueAt(linha, 0);
            if (idObj == null) {
                JOptionPane.showMessageDialog(this, "Não foi possível obter o id do computador selecionado.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int id = Integer.parseInt(idObj.toString());

            int opc = JOptionPane.showConfirmDialog(this,
                    "Tem certeza que deseja excluir o computador selecionado? Isso finalizará sessões ativas deste computador.",
                    "Confirmar exclusão",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (opc != JOptionPane.YES_OPTION) return;

            try {
                computadorDAO.excluir(id);
                JOptionPane.showMessageDialog(this, "Computador excluído e sessões ativas finalizadas (se houver).");
                atualizar();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir computador: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Timer Swing: dispara a cada 1s para decrementar tempos e liberar PCs expirados
        swingTimer = new javax.swing.Timer(1000, e -> {
            try {
                List<Sessao> expiradas = sessaoDAO.tickDecrementaUmSegundoERetornaExpiradas();
                if (expiradas != null && !expiradas.isEmpty()) {
                    for (Sessao s : expiradas) {
                        try {
                            // finalizar no DB e liberar computador
                            sessaoDAO.finalizar(s.getId(), LocalDateTime.now().toString());
                            // atualizar status do computador (caso não tenha sido excluído)
                            computadorDAO.atualizarStatus(s.getIdComputador(), "Livre");
                            // notificação
                            JOptionPane.showMessageDialog(this,
                                    "Sessão ID " + s.getId() + " finalizada automaticamente (tempo esgotado).");
                        } catch (Exception innerEx) {
                            System.err.println("Erro finalizando sessão expiradas: " + innerEx.getMessage());
                        }
                    }
                }
            } catch (Exception ex) {
                System.err.println("Erro no timer de sessões: " + ex.getMessage());
            }
            atualizar(); // atualiza lista e tempos na tabela
        });
        swingTimer.setRepeats(true);
        swingTimer.start();

        atualizar();
    }

    private String formatarTempo(int segundos) {
        if (segundos <= 0) return "-";
        int h = segundos / 3600;
        int m = (segundos % 3600) / 60;
        int s = segundos % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    private void atualizar() {
        try {
            List<Computador> lista = computadorDAO.listar();
            DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Número", "Status", "Tempo restante"}, 0);
            if (lista != null) {
                for (Computador c : lista) {
                    Sessao s = null;
                    try {
                        s = sessaoDAO.getSessaoAtivaByComputadorId(c.getId());
                    } catch (Exception ex) {
                        System.err.println("Erro buscando sessão ativa: " + ex.getMessage());
                    }
                    String tempo = (s == null) ? "-" : formatarTempo(s.getTempoRestante());
                    model.addRow(new Object[]{c.getId(), c.getNumero(), c.getStatus(), tempo});
                }
            }
            tabela.setModel(model);

            // proteção: só ajustar colunas se existirem
            if (tabela.getColumnModel().getColumnCount() >= 4) {
                tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
                tabela.getColumnModel().getColumn(1).setPreferredWidth(80);
                tabela.getColumnModel().getColumn(2).setPreferredWidth(100);
                tabela.getColumnModel().getColumn(3).setPreferredWidth(120);
            }
        } catch (Exception e) {
            System.err.println("Erro atualizando tabela de computadores: " + e.getMessage());
            try {
                JOptionPane.showMessageDialog(this, "Erro atualizando computadores: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ignored) {}
        }
    }
}
