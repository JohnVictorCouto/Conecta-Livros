package view;

import model.AdminAccount;
import util.RemoteClient;
import util.Tradutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import util.UIPreferences;

public class ContasView extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[0][5], new Object[0]) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private List<AdminAccount> contas = List.of();
    private ComponenteUI.Paginacao paginacao;
    private ComponenteUI.IndicadorCarregamento carregando;

    public ContasView() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        JLabel titulo = new JLabel(Tradutor.t("admin_accounts.title"));
        titulo.setFont(UITheme.fontPageTitle());
        titulo.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtitulo = new JLabel(Tradutor.t("admin_accounts.subtitle"));
        subtitulo.setFont(UITheme.fontSubtitle());
        subtitulo.setForeground(UITheme.TEXT_SECONDARY);
        JPanel cabecalho = new JPanel();
        cabecalho.setOpaque(false);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.add(titulo);
        cabecalho.add(subtitulo);

        JButton criar = new ComponenteUI.BotaoPrimario(Tradutor.t("admin_accounts.new"));
        JButton ativar = new ComponenteUI.BotaoContorno(Tradutor.t("admin_accounts.toggle_active"));
        JButton senha = new ComponenteUI.BotaoContorno(Tradutor.t("admin_accounts.change_password"));
        JButton atualizar = new ComponenteUI.BotaoContorno(Tradutor.t("action.refresh"));
        JButton auditoria = new ComponenteUI.BotaoContorno(Tradutor.t("audit.title"));
        criar.addActionListener(e -> criarConta());
        ativar.addActionListener(e -> alterarAtivacao());
        senha.addActionListener(e -> alterarSenha());
        atualizar.addActionListener(e -> recarregar());
        auditoria.addActionListener(e -> abrirAuditoria());
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(atualizar);
        acoes.add(senha);
        acoes.add(ativar);
        acoes.add(auditoria);
        acoes.add(criar);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(cabecalho, BorderLayout.WEST);
        topo.add(acoes, BorderLayout.EAST);
        tabela.setRowHeight(32);
        tabela.setAutoCreateRowSorter(true);
        ComponenteUI.estilizarTabela(tabela);
        add(topo, BorderLayout.NORTH);
        carregando = new ComponenteUI.IndicadorCarregamento(Tradutor.t("state.loading"));
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(carregando, BorderLayout.NORTH);
        centro.add(ComponenteUI.scrollLimpo(tabela), BorderLayout.CENTER);
        paginacao = new ComponenteUI.Paginacao();
        paginacao.setOnChange(() -> preencherPagina());
        centro.add(paginacao, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
        recarregar();
    }

    public void recarregar() {
        carregando.setTexto(Tradutor.t("state.loading"));
        new SwingWorker<List<AdminAccount>, Void>() {
            @Override protected List<AdminAccount> doInBackground() {
                return RemoteClient.listAdminAccounts();
            }
            @Override protected void done() {
                try {
                    contas = get();
                    modelo.setColumnIdentifiers(new Object[]{Tradutor.t("value.id"),
                        Tradutor.t("auth.username"), Tradutor.t("auth.email"),
                        Tradutor.t("admin_accounts.type"), Tradutor.t("admin_accounts.status")});
                    preencherPagina();
                    carregando.parar();
                } catch (Exception ex) {
                    carregando.setTexto(Tradutor.t("admin_accounts.load_error"));
                    JOptionPane.showMessageDialog(ContasView.this,
                        Tradutor.t("admin_accounts.load_error"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void preencherPagina() {
        modelo.setRowCount(0);
        int pageSize = UIPreferences.getPageSize();
        paginacao.setTotalItens(contas.size(), pageSize);
        int inicio = paginacao.getOffset(pageSize);
        int fim = Math.min(inicio + pageSize, contas.size());
        for (AdminAccount conta : contas.subList(inicio, fim)) {
            modelo.addRow(new Object[]{conta.getId(), conta.getUsername(),
                conta.getEmail(), Tradutor.t(conta.isPrimaryAdmin()
                    ? "admin_accounts.primary" : "admin_accounts.administrator"),
                Tradutor.t(conta.isActive() ? "admin_accounts.active" : "admin_accounts.inactive")});
        }
    }

    private void abrirAuditoria() {
        new SwingWorker<List<Map<?, ?>>, Void>() {
            @SuppressWarnings("unchecked")
            @Override protected List<Map<?, ?>> doInBackground() {
                return (List<Map<?, ?>>) (List<?>) RemoteClient.callList("auditoria.listar", Map.class);
            }
            @Override protected void done() {
                try {
                    DefaultTableModel auditoria = new DefaultTableModel(
                        new Object[]{Tradutor.t("value.id"), Tradutor.t("audit.actor"),
                            Tradutor.t("audit.action"), Tradutor.t("audit.resource"),
                            Tradutor.t("audit.result"), Tradutor.t("audit.date")}, 0) {
                        @Override public boolean isCellEditable(int row, int column) { return false; }
                    };
                    for (Map<?, ?> entry : get()) {
                        auditoria.addRow(new Object[]{entry.get("id"), entry.get("actor"),
                            entry.get("action"), entry.get("resourceId"),
                            Tradutor.t(Boolean.TRUE.equals(entry.get("success"))
                                ? "audit.success" : "audit.failure"),
                            entry.get("createdAt")});
                    }
                    JTable tabelaAuditoria = new JTable(auditoria);
                    tabelaAuditoria.setRowHeight(28);
                    JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(ContasView.this),
                        Tradutor.t("audit.title"), Dialog.ModalityType.APPLICATION_MODAL);
                    dialog.setLayout(new BorderLayout());
                    dialog.add(ComponenteUI.scrollLimpo(tabelaAuditoria), BorderLayout.CENTER);
                    dialog.setSize(800, 460);
                    dialog.setLocationRelativeTo(ContasView.this);
                    dialog.setVisible(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ContasView.this,
                        Tradutor.t("audit.load_error"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private AdminAccount selecionada() {
        int row = tabela.getSelectedRow();
        if (row < 0) return null;
        long id = ((Number) modelo.getValueAt(tabela.convertRowIndexToModel(row), 0)).longValue();
        return contas.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }

    private void criarConta() {
        JTextField usuario = new JTextField(24);
        JTextField email = new JTextField(24);
        JPasswordField senha = new JPasswordField(24);
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel(Tradutor.t("auth.username"))); panel.add(usuario);
        panel.add(new JLabel(Tradutor.t("auth.email"))); panel.add(email);
        panel.add(new JLabel(Tradutor.t("auth.password"))); panel.add(senha);
        if (JOptionPane.showConfirmDialog(this, panel, Tradutor.t("admin_accounts.new_title"),
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        char[] password = senha.getPassword();
        try {
            if (usuario.getText().isBlank() || email.getText().isBlank() || password.length == 0) return;
            if (RemoteClient.createAdminAccount(usuario.getText(), email.getText(), password)) recarregar();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alterarAtivacao() {
        AdminAccount conta = selecionada();
        if (conta == null) return;
        String pergunta = Tradutor.formatar(conta.isActive()
            ? "admin_accounts.confirm_disable" : "admin_accounts.confirm_enable", conta.getUsername());
        if (!ComponenteUI.confirmar(this, pergunta, Tradutor.t("message.confirm"))) return;
        try {
            if (RemoteClient.setAdminAccountActive(conta.getId(), !conta.isActive())) recarregar();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alterarSenha() {
        AdminAccount conta = selecionada();
        if (conta == null) return;
        JPasswordField senhaAtual = new JPasswordField(24);
        JPasswordField senhaNova = new JPasswordField(24);
        JPanel painel = new JPanel(new GridLayout(0, 1, 6, 6));
        painel.add(new JLabel(Tradutor.t("auth.password")));
        painel.add(senhaAtual);
        painel.add(new JLabel(Tradutor.t("admin_accounts.new_password")));
        painel.add(senhaNova);
        if (JOptionPane.showConfirmDialog(this, painel, Tradutor.t("admin_accounts.change_password"),
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        char[] currentPassword = senhaAtual.getPassword();
        char[] password = senhaNova.getPassword();
        try {
            if (currentPassword.length == 0 || password.length == 0) return;
            if (RemoteClient.changeAdminPassword(conta.getId(), currentPassword, password)) recarregar();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
        }
    }
}
