package view;

import javax.swing.*;

import util.DadosCache;
import util.RemoteClient;
import util.Tradutor;
import util.UIPreferences;

import java.awt.*;
import java.awt.event.*;
import java.util.Locale;

/**
 * Janela principal da aplicação: coordena a navegação entre telas e
 * encaminha as notificações de atualização compartilhadas entre elas.
 */
public class MainFrame extends JFrame {

    private CardLayout   cardLayout;
    private JPanel       painelConteudo;

    private DashboardView    dashboardView;
    private LivroView        livroView;
    private EstanteView      estanteView;
    private ListaEscolarView listaView;
    private BuscaView        buscaView;
    private EmprestimosView  emprestimosView;
    private TomadorView      tomadorView;
    private ReservaView      reservaView;
    private ContasView       contasView;

    private NavLink[] links;
    private NavLink   linkAtivo;
    private String telaAtual = "dashboard";
    private JLabel statusConexao;

    /** Inicializa a janela e apresenta a primeira tela da aplicação. */
    public MainFrame() {
        UITheme.applyLightTheme();
        setTitle(Tradutor.t("app.title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setBackground(UITheme.BG_APP);
        statusConexao = new JLabel(Tradutor.t("connection.online"));
        statusConexao.setFont(UITheme.fontSmall());
        statusConexao.setForeground(UITheme.SUCCESS);
        RemoteClient.addConnectionListener(connected -> SwingUtilities.invokeLater(() -> {
            statusConexao.setText(Tradutor.t(connected
                ? "connection.online" : "connection.offline"));
            statusConexao.setForeground(connected ? UITheme.SUCCESS : UITheme.DANGER);
        }));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                RemoteClient.logout();
            }
        });

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        // O Look and Feel pode substituir os defaults; aplique o tema depois dele.
        UITheme.applyLightTheme();

        setLayout(new BorderLayout(0, 0));
        construirInterface(telaAtual, "");
    }

    private void construirInterface(String tela, String termoBusca) {
        getContentPane().removeAll();
        setTitle(Tradutor.t("app.title"));
        add(criarNavbar(), BorderLayout.NORTH);

        cardLayout     = new CardLayout();
        painelConteudo = new JPanel(cardLayout);
        painelConteudo.setBackground(UITheme.BG_APP);

        dashboardView = new DashboardView();
        livroView     = new LivroView(this::recarregarCadastros, this::recarregarLivros);
        estanteView   = new EstanteView();
        listaView     = new ListaEscolarView();
        buscaView     = new BuscaView(this::recarregarLivros);
        emprestimosView = new EmprestimosView(this::recarregarLivros);
        tomadorView = new TomadorView();
        reservaView = new ReservaView();
        contasView = new ContasView();

        painelConteudo.add(dashboardView, "dashboard");
        painelConteudo.add(livroView,     "livros");
        painelConteudo.add(estanteView,   "estantes");
        painelConteudo.add(listaView,     "listas");
        painelConteudo.add(buscaView,     "busca");
        painelConteudo.add(emprestimosView, "emprestimos");
        painelConteudo.add(tomadorView, "tomadores");
        painelConteudo.add(reservaView, "reservas");
        painelConteudo.add(contasView, "contas");

        add(painelConteudo, BorderLayout.CENTER);
        telaAtual = tela;
        cardLayout.show(painelConteudo, telaAtual);
        linkAtivo = null;
        for (NavLink link : links) {
            if (link.getChave().equals(telaAtual)) {
                ativarLink(link);
                break;
            }
        }
        if ("busca".equals(telaAtual) && termoBusca != null && !termoBusca.isBlank()) {
            buscaView.buscar(termoBusca);
        }
        revalidate();
        repaint();
        UITheme.aplicarContrasteRecursivo(getContentPane());
    }

    // ─── Navbar ───────────────────────────────────────────────────────────────
    private JPanel criarNavbar() {
        JPanel nav = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(UITheme.NAV_BORDER);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }

        };
        nav.setBackground(UITheme.NAV_BG);
        nav.setPreferredSize(new Dimension(0, 56));
        nav.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        // ── Logo ──────────────────────────────────────────────────────────────
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        logo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel icLogo = new JLabel();

        java.net.URL logoUrl = getClass().getResource("/images/Icon.png");
        if (logoUrl != null) {
            ImageIcon logoIcon = new ImageIcon(logoUrl);
            Image imagem = logoIcon.getImage()
                    .getScaledInstance(30, 30, Image.SCALE_SMOOTH);
            icLogo.setIcon(new ImageIcon(imagem));
        } else {
            icLogo.setText("📚");
            icLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        }
        icLogo.setPreferredSize(new Dimension(30,30));
        icLogo.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        icLogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                irParaDashboard();
            }
        });

        JLabel txtLogo = new JLabel(Tradutor.t("app.title"));
        txtLogo.setFont(UITheme.fontAppTitle());
        txtLogo.setForeground(UITheme.TEXT_PRIMARY);
        txtLogo.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        txtLogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                irParaDashboard();
            }
        });

        logo.add(icLogo);
        logo.add(txtLogo);
        nav.add(logo, BorderLayout.WEST);

        // ── Links centrais ────────────────────────────────────────────────────
        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 10));
        linksPanel.setOpaque(false);

        NavLink lLivros   = new NavLink(Tradutor.t("nav.books"),   "livros");
        NavLink lEstantes = new NavLink(Tradutor.t("nav.shelves"), "estantes");
        NavLink lListas   = new NavLink(Tradutor.t("nav.lists"),   "listas");
        NavLink lBusca    = new NavLink(Tradutor.t("nav.search"),  "busca");
        NavLink lEmprestimos = new NavLink(Tradutor.t("nav.loans"), "emprestimos");
        NavLink lTomadores = new NavLink(Tradutor.t("nav.borrowers"), "tomadores");
        NavLink lReservas = new NavLink(Tradutor.t("nav.reservations"), "reservas");
        NavLink lContas = new NavLink(Tradutor.t("nav.admin_accounts"), "contas");

        links = new NavLink[]{lLivros, lEstantes, lListas, lBusca, lEmprestimos,
            lTomadores, lReservas, lContas};
        linkAtivo = null;

        for (NavLink nl : links) {
            nl.addActionListener(e -> {
                telaAtual = nl.getChave();
                ativarLink(nl);
                cardLayout.show(painelConteudo, nl.getChave());
            });
            nl.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    telaAtual = nl.getChave();
                    ativarLink(nl);
                    cardLayout.show(painelConteudo, nl.getChave());
                }
            });
            linksPanel.add(nl);
        }

        nav.add(linksPanel, BorderLayout.CENTER);

        // ── Lado direito: idioma e botão de cadastro ─────────────────────────
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        direita.setOpaque(false);

        JButton preferencias = new ComponenteUI.BotaoContorno(Tradutor.t("preferences.title"));
        preferencias.setToolTipText(Tradutor.t("preferences.tooltip"));
        preferencias.setPreferredSize(new Dimension(120, 32));
        preferencias.addActionListener(e -> abrirPreferencias());
        ComponenteUI.BotaoPrimario btnCadastrar = new ComponenteUI.BotaoPrimario(Tradutor.t("action.new_book"));
        btnCadastrar.addActionListener(e -> abrirDialogLivro());
        direita.add(preferencias);
        direita.add(btnCadastrar);
        direita.add(statusConexao);
        nav.add(direita, BorderLayout.EAST);

        return nav;
    }

    // ─── Navegação pública ────────────────────────────────────────────────────
    /** Marca o destino escolhido e sincroniza o estado visual da navegação.
     * @param link item de navegação selecionado
     */
    public void ativarLink(NavLink link) {
        if (linkAtivo != null) linkAtivo.setAtivo(false);
        if (link != null) link.setAtivo(true);
        linkAtivo = link;
    }

    /** Navega para o painel inicial. */
    public void irParaDashboard() {
        telaAtual = "dashboard";
        ativarLink(null);
        cardLayout.show(painelConteudo, "dashboard");
    }

    /** Abre a busca e encaminha o termo inicial para seus filtros.
     * @param termo expressão de pesquisa inicial
     */
    public void irParaBusca(String termo) {
        telaAtual = "busca";
        for (NavLink nl : links)
            if ("busca".equals(nl.getChave())) { ativarLink(nl); break; }
        buscaView.buscar(termo);
        cardLayout.show(painelConteudo, "busca");
    }

    public void abrirPreferencias() {
        if (!configurarPreferencias(this)) return;
        String termo = "busca".equals(telaAtual) && buscaView != null
            ? buscaView.getTermoBusca() : "";
        construirInterface(telaAtual, termo);
    }

    private static boolean configurarPreferencias(Window parent) {
        JPanel painel = new JPanel(new GridLayout(0, 1, 8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel idiomaLabel = new JLabel(Tradutor.t("language.label"));
        JComboBox<IdiomaOpcao> idioma = criarSeletorIdioma();

        JLabel fonteLabel = new JLabel(Tradutor.t("preferences.font_scale"));
        JSlider fonte = new JSlider(90, 130, UIPreferences.getFontScalePercent());
        fonte.setMajorTickSpacing(10);
        fonte.setPaintTicks(true);
        fonte.setPaintLabels(true);

        JLabel paginaLabel = new JLabel(Tradutor.t("preferences.page_size"));
        JSpinner pagina = new JSpinner(new SpinnerNumberModel(
            UIPreferences.getPageSize(), 10, 100, 10));

        painel.add(idiomaLabel);
        painel.add(idioma);
        painel.add(fonteLabel);
        painel.add(fonte);
        painel.add(paginaLabel);
        painel.add(pagina);

        int resposta = JOptionPane.showConfirmDialog(parent, painel,
            Tradutor.t("preferences.title"), JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) return false;

        IdiomaOpcao opcaoIdioma = (IdiomaOpcao) idioma.getSelectedItem();
        Locale idiomaAnterior = Tradutor.getIdioma();
        int fonteAnterior = UIPreferences.getFontScalePercent();
        int paginaAnterior = UIPreferences.getPageSize();
        if (opcaoIdioma != null) Tradutor.definirIdioma(opcaoIdioma.locale);
        UIPreferences.setFontScalePercent(fonte.getValue());
        UIPreferences.setPageSize(((Number) pagina.getValue()).intValue());
        UITheme.applyLightTheme();
        return !idiomaAnterior.equals(Tradutor.getIdioma())
            || fonteAnterior != fonte.getValue()
            || paginaAnterior != ((Number) pagina.getValue()).intValue();
    }

    private static class IdiomaOpcao {
        private final Locale locale;

        IdiomaOpcao(Locale locale) {
            this.locale = locale;
        }

        @Override
        public String toString() {
            return Tradutor.getNomeIdioma(locale);
        }
    }

    /** Abre o formulário de inclusão a partir da janela principal. */
    public void abrirDialogLivro() {
        LivroFormDialog d = new LivroFormDialog(this, null);
        d.setVisible(true);
        if (d.isSalvo()) {
            if (dashboardView != null) dashboardView.recarregar();
            if (livroView != null) livroView.recarregar();
            if (estanteView != null) estanteView.recarregar();
            if (buscaView != null) buscaView.buscar("");
            DadosCache.limpar();
        }
    }

    /** Atualiza os dados do painel inicial, quando já foi construído. */
    public void recarregarDashboard() {
        if (dashboardView != null) dashboardView.recarregar();
    }

    private void recarregarCadastros() {
        DadosCache.limpar();
        if (dashboardView != null) dashboardView.recarregar();
        if (livroView != null) livroView.recarregarCatalogos();
        if (estanteView != null) estanteView.recarregar();
        if (buscaView != null) buscaView.recarregarCatalogos();
    }

    private void recarregarLivros() {
        DadosCache.limpar();
        if (dashboardView != null) dashboardView.recarregar();
        if (livroView != null) livroView.recarregar();
        if (buscaView != null) buscaView.buscar(buscaView.getTermoBusca());
        recarregarEmprestimos();
    }

    /** Atualiza a listagem de empréstimos, quando a tela está disponível. */
    public void recarregarEmprestimos() {
        if (emprestimosView != null) emprestimosView.recarregar();
    }

    // ─── NavLink ──────────────────────────────────────────────────────────────
    public static class NavLink extends JLabel {
        protected boolean ativo   = false;
        protected boolean hovered = false;
        private final String chave;
        private final java.util.List<ActionListener> navigationListeners =
            new java.util.ArrayList<>();

        public NavLink(String texto, String chave) {
            super(texto);
            this.chave = chave;
            setFont(UITheme.fontNavItem());
            setForeground(UITheme.TEXT_SECONDARY);
            setFocusable(true);
            setToolTipText(texto);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent event) {
                    if (event.getKeyCode() == KeyEvent.VK_ENTER
                        || event.getKeyCode() == KeyEvent.VK_SPACE) {
                        ActionEvent action = new ActionEvent(NavLink.this,
                            ActionEvent.ACTION_PERFORMED, chave);
                        for (ActionListener listener : navigationListeners) listener.actionPerformed(action);
                    }
                }
            });
        }

        public void addActionListener(ActionListener listener) {
            if (listener != null) navigationListeners.add(listener);
        }

        public String getChave() { return chave; }

        public void setAtivo(boolean ativo) {
            this.ativo = ativo;
            setFont(ativo ? UITheme.fontBodyBold() : UITheme.fontNavItem());
            setForeground(ativo ? UITheme.ACCENT_TEXT : UITheme.TEXT_SECONDARY);
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            if (hovered && !ativo)
                UITheme.fillRounded(g2, UITheme.DIVIDER, 0, 0, getWidth(), getHeight(), 6);
            if (ativo)
                UITheme.fillRounded(g2, UITheme.ACCENT_LIGHT, 0, 0, getWidth(), getHeight(), 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ─── Inicialização da interface e fluxo de autenticação ───────────────────
    /** Inicia a interface na thread de despacho de eventos (EDT) exigida pelo Swing.
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UITheme.applyLightTheme();
            mostrarLogin(null);
        });
    }

    private static void mostrarLogin(String usuarioInicial) {
        String usuarioSalvo = usuarioInicial == null ? "" : usuarioInicial;
        while (true) {
            JDialog dialog = criarDialogoAutenticacao(Tradutor.t("auth.title"));
            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

            JTextField usuario = criarCampoAutenticacao(new JTextField(usuarioSalvo, 22));
            JPasswordField senha = criarCampoAutenticacao(new JPasswordField(22));
            JButton preferencias = new ComponenteUI.BotaoContorno(
                Tradutor.t("preferences.title"));
            preferencias.setToolTipText(Tradutor.t("preferences.tooltip"));
            JPanel painelPreferencias = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            painelPreferencias.setOpaque(false);
            painelPreferencias.add(preferencias);

            JPanel campos = new JPanel(new GridLayout(0, 1, 0, 8));
            campos.setOpaque(false);
            campos.add(criarRotuloCampo(Tradutor.t("auth.username")));
            campos.add(usuario);
            campos.add(criarRotuloCampo(Tradutor.t("auth.password")));
            campos.add(senha);
            JPanel recuperarPainel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            recuperarPainel.setOpaque(false);
            JButton recuperarSenha = criarLinkAutenticacao(Tradutor.t("auth.forgot_password"));
            recuperarPainel.add(recuperarSenha);
            campos.add(recuperarPainel);

            JButton cadastrar = new ComponenteUI.BotaoContorno(Tradutor.t("auth.sign_up"));
            JButton entrar = new ComponenteUI.BotaoPrimario(Tradutor.t("auth.sign_in"));
            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            botoes.setOpaque(false);
            botoes.add(cadastrar);
            botoes.add(entrar);

            boolean[] autenticado = {false};
            boolean[] alterouPreferencias = {false};
            String[] novoUsuario = {null};
            preferencias.addActionListener(event -> {
                if (configurarPreferencias(dialog)) {
                    alterouPreferencias[0] = true;
                    dialog.dispose();
                }
            });
            entrar.addActionListener(event -> {
                char[] senhaValor = senha.getPassword();
                if (usuario.getText().isBlank() || senhaValor.length == 0) {
                    JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.required_fields"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                    java.util.Arrays.fill(senhaValor, '\0');
                    return;
                }
                try {
                    if (RemoteClient.authenticate(usuario.getText(), senhaValor)) {
                        autenticado[0] = true;
                        dialog.dispose();
                    }
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                    senha.setText("");
                }
            });
            cadastrar.addActionListener(event -> {
                String usuarioCriado = mostrarCadastro();
                if (usuarioCriado != null) {
                    novoUsuario[0] = usuarioCriado;
                    dialog.dispose();
                }
            });
            recuperarSenha.addActionListener(event -> mostrarRecuperacaoSenha(dialog));
            JPanel cartao = criarCartaoAutenticacao(
                Tradutor.t("app.title"), Tradutor.t("auth.login.subtitle"), campos, botoes);
            JPanel conteudo = new JPanel(new BorderLayout(0, 16));
            conteudo.setOpaque(true);
            conteudo.setBackground(UITheme.BG_APP);
            conteudo.add(painelPreferencias, BorderLayout.NORTH);
            conteudo.add(cartao, BorderLayout.CENTER);
            dialog.setContentPane(conteudo);
            dialog.getRootPane().setDefaultButton(entrar);
            dialog.pack();
            dialog.setResizable(false);
            dialog.setLocationRelativeTo(null);
            dialog.setVisible(true);

            if (autenticado[0]) {
                new MainFrame().setVisible(true);
                return;
            }
            if (novoUsuario[0] != null) {
                usuarioSalvo = novoUsuario[0];
                continue;
            }
            if (alterouPreferencias[0]) {
                usuarioSalvo = usuario.getText();
                continue;
            }
            return;
        }
    }

    private static String mostrarCadastro() {
        while (true) {
            JDialog dialog = criarDialogoAutenticacao(Tradutor.t("auth.sign_up"));
            dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            JTextField usuario = criarCampoAutenticacao(new JTextField(22));
            JTextField email = criarCampoAutenticacao(new JTextField(22));
            JPasswordField senha = criarCampoAutenticacao(new JPasswordField(22));
            JPasswordField confirmarSenha = criarCampoAutenticacao(new JPasswordField(22));

            JPanel campos = new JPanel(new GridLayout(0, 1, 0, 8));
            campos.setOpaque(false);
            campos.add(criarRotuloCampo(Tradutor.t("auth.username")));
            campos.add(usuario);
            campos.add(criarRotuloCampo(Tradutor.t("auth.email")));
            campos.add(email);
            campos.add(criarRotuloCampo(Tradutor.t("auth.password")));
            campos.add(senha);
            campos.add(criarRotuloCampo(Tradutor.t("auth.confirm_password")));
            campos.add(confirmarSenha);

            JButton cadastrar = new ComponenteUI.BotaoPrimario(Tradutor.t("auth.create_account"));
            JButton cancelar = new ComponenteUI.BotaoContorno(Tradutor.t("action.cancel"));
            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            botoes.setOpaque(false);
            botoes.add(cancelar);
            botoes.add(cadastrar);

            String[] usuarioCriado = {null};
            cadastrar.addActionListener(event -> {
                char[] senhaValor = senha.getPassword();
                char[] confirmacao = confirmarSenha.getPassword();
                if (usuario.getText().isBlank() || email.getText().isBlank()
                        || senhaValor.length == 0 || confirmacao.length == 0) {
                    JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.required_fields"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                    java.util.Arrays.fill(senhaValor, '\0');
                    java.util.Arrays.fill(confirmacao, '\0');
                    return;
                }
                if (!java.util.Arrays.equals(senhaValor, confirmacao)) {
                    JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.password_mismatch"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                    senha.setText("");
                    confirmarSenha.setText("");
                    java.util.Arrays.fill(senhaValor, '\0');
                    java.util.Arrays.fill(confirmacao, '\0');
                    return;
                }
                try {
                    String desafio = RemoteClient.beginAccountRegistration(
                        usuario.getText(), email.getText(), senhaValor);
                    boolean verificado = false;
                    while (!verificado) {
                        String codigo = solicitarCodigoVerificacao(dialog, email.getText().trim());
                        if (codigo == null) {
                            RemoteClient.cancelAccountRegistration(desafio);
                            return;
                        }
                        if (!codigo.matches("\\d{8}")) {
                            JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.verification_invalid"),
                                Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                            continue;
                        }
                        try {
                            RemoteClient.verifyAccountRegistration(desafio, codigo);
                            verificado = true;
                        } catch (IllegalStateException ex) {
                            JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                                Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                            if (!"Código incorreto. Tente novamente.".equals(ex.getMessage())) {
                                return;
                            }
                        }
                    }
                    JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.registration_success"),
                        Tradutor.t("auth.sign_up"), JOptionPane.INFORMATION_MESSAGE);
                    usuarioCriado[0] = usuario.getText().trim();
                    dialog.dispose();
                } catch (IllegalStateException ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                } finally {
                    java.util.Arrays.fill(senhaValor, '\0');
                    java.util.Arrays.fill(confirmacao, '\0');
                }
            });
            cancelar.addActionListener(event -> dialog.dispose());

            dialog.setContentPane(criarCartaoAutenticacao(
                Tradutor.t("auth.sign_up"), Tradutor.t("auth.signup.subtitle"), campos, botoes));
            dialog.getRootPane().setDefaultButton(cadastrar);
            dialog.pack();
            dialog.setResizable(false);
            dialog.setLocationRelativeTo(null);
            dialog.setVisible(true);
            return usuarioCriado[0];
        }
    }

    private static JDialog criarDialogoAutenticacao(String titulo) {
        return criarDialogoAutenticacao(null, titulo);
    }

    private static JDialog criarDialogoAutenticacao(Window proprietario, String titulo) {
        UITheme.applyLightTheme();
        JDialog dialog = new JDialog(proprietario, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.getContentPane().setBackground(UITheme.BG_APP);
        dialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));
        return dialog;
    }

    private static JPanel criarCartaoAutenticacao(
            String titulo, String subtitulo, JPanel campos, JPanel botoes) {
        JPanel cartao = new JPanel(new BorderLayout(0, 18));
        cartao.setBackground(Color.WHITE);
        cartao.setOpaque(true);
        cartao.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(22, 24, 20, 24)));

        JPanel cabecalho = new JPanel(new BorderLayout(14, 0));
        cabecalho.setOpaque(false);
        JLabel logo = new JLabel();
        java.net.URL logoUrl = MainFrame.class.getResource("/images/Icon.png");
        if (logoUrl != null) {
            Image imagem = new ImageIcon(logoUrl).getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(imagem));
        }
        cabecalho.add(logo, BorderLayout.WEST);

        JPanel textos = new JPanel(new GridLayout(0, 1, 0, 4));
        textos.setOpaque(false);
        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(UITheme.fontAppTitle());
        tituloLabel.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtituloLabel = new JLabel(subtitulo);
        subtituloLabel.setFont(UITheme.fontSubtitle());
        subtituloLabel.setForeground(UITheme.TEXT_SECONDARY);
        textos.add(tituloLabel);
        textos.add(subtituloLabel);
        cabecalho.add(textos, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
            BorderFactory.createEmptyBorder(14, 0, 0, 0)));
        rodape.add(botoes, BorderLayout.EAST);

        cartao.add(cabecalho, BorderLayout.NORTH);
        cartao.add(campos, BorderLayout.CENTER);
        cartao.add(rodape, BorderLayout.SOUTH);
        return cartao;
    }

    private static JLabel criarRotuloCampo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(UITheme.fontBodyBold());
        rotulo.setForeground(UITheme.TEXT_PRIMARY);
        return rotulo;
    }

    private static JButton criarLinkAutenticacao(String texto) {
        JButton link = new JButton(texto);
        link.setFont(UITheme.fontBodyBold());
        link.setForeground(UITheme.ACCENT_TEXT);
        link.setBorderPainted(false);
        link.setContentAreaFilled(false);
        link.setFocusPainted(false);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.setHorizontalAlignment(SwingConstants.RIGHT);
        return link;
    }

    private static <T extends JTextField> T criarCampoAutenticacao(T campo) {
        campo.setFont(UITheme.fontBody());
        campo.setForeground(new Color(17, 24, 39));
        campo.setBackground(Color.WHITE);
        campo.setCaretColor(new Color(17, 24, 39));
        campo.setPreferredSize(new Dimension(340, 38));
        atualizarBordaCampo(campo, false);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                atualizarBordaCampo(campo, true);
            }

            @Override
            public void focusLost(FocusEvent event) {
                atualizarBordaCampo(campo, false);
            }
        });
        return campo;
    }

    private static void atualizarBordaCampo(JTextField campo, boolean focado) {
        Color borda = focado ? UITheme.BORDER_FOCUS : UITheme.BORDER;
        campo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borda, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
    }

    private static String solicitarCodigoVerificacao(Window proprietario, String email) {
        JDialog dialog = new JDialog(proprietario, Tradutor.t("auth.verification_title"),
            Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JTextField codigo = criarCampoAutenticacao(new JTextField(8));
        codigo.setHorizontalAlignment(JTextField.CENTER);
        codigo.setFont(UITheme.fontForLocale(Tradutor.getIdioma(), Font.BOLD, 20));
        JTextArea instrucao = new JTextArea(
            Tradutor.formatar("auth.verification_prompt", email), 2, 28);
        instrucao.setFont(UITheme.fontBodyBold());
        instrucao.setForeground(UITheme.TEXT_PRIMARY);
        instrucao.setLineWrap(true);
        instrucao.setWrapStyleWord(true);
        instrucao.setEditable(false);
        instrucao.setFocusable(false);
        instrucao.setOpaque(false);
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 10));
        campos.setOpaque(false);
        campos.add(instrucao);
        campos.add(codigo);

        String[] resultado = {null};
        JButton cancelar = new ComponenteUI.BotaoContorno(Tradutor.t("action.cancel"));
        JButton verificar = new ComponenteUI.BotaoPrimario(Tradutor.t("auth.verify_code"));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(verificar);
        cancelar.addActionListener(event -> dialog.dispose());
        verificar.addActionListener(event -> {
            String valor = codigo.getText().trim();
            if (!valor.matches("\\d{8}")) {
                JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.verification_invalid"),
                    Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                return;
            }
            resultado[0] = valor;
            dialog.dispose();
        });

        dialog.setContentPane(criarCartaoAutenticacao(
            Tradutor.t("auth.verification_title"), Tradutor.t("auth.verification.subtitle"),
            campos, botoes));
        dialog.getRootPane().setDefaultButton(verificar);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(proprietario);
        dialog.setVisible(true);
        return resultado[0];
    }

    private static void mostrarRecuperacaoSenha(Window proprietario) {
        JDialog dialog = criarDialogoAutenticacao(proprietario, Tradutor.t("auth.reset.email_title"));
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JTextField email = criarCampoAutenticacao(new JTextField(22));
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 8));
        campos.setOpaque(false);
        campos.add(criarRotuloCampo(Tradutor.t("auth.email")));
        campos.add(email);

        JButton cancelar = new ComponenteUI.BotaoContorno(Tradutor.t("action.cancel"));
        JButton enviar = new ComponenteUI.BotaoPrimario(Tradutor.t("auth.reset.send_code"));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(enviar);
        cancelar.addActionListener(event -> dialog.dispose());
        enviar.addActionListener(event -> {
            String endereco = email.getText().trim();
            if (endereco.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.required_fields"),
                    Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                String desafio = RemoteClient.beginPasswordReset(endereco);
                JOptionPane.showMessageDialog(dialog,
                    Tradutor.formatar("auth.reset.generic_message", endereco),
                    Tradutor.t("auth.reset.email_title"), JOptionPane.INFORMATION_MESSAGE);
                if (mostrarFormularioNovaSenha(dialog, desafio)) dialog.dispose();
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                    Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setContentPane(criarCartaoAutenticacao(
            Tradutor.t("auth.reset.email_title"), Tradutor.t("auth.reset.email_subtitle"),
            campos, botoes));
        dialog.getRootPane().setDefaultButton(enviar);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(proprietario);
        dialog.setVisible(true);
    }

    private static boolean mostrarFormularioNovaSenha(Window proprietario, String desafio) {
        JDialog dialog = criarDialogoAutenticacao(proprietario, Tradutor.t("auth.reset.complete_title"));
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JTextField codigo = criarCampoAutenticacao(new JTextField(8));
        JPasswordField senha = criarCampoAutenticacao(new JPasswordField(22));
        JPasswordField confirmarSenha = criarCampoAutenticacao(new JPasswordField(22));
        codigo.setHorizontalAlignment(JTextField.CENTER);
        codigo.setFont(UITheme.fontForLocale(Tradutor.getIdioma(), Font.BOLD, 20));

        JPanel campos = new JPanel(new GridLayout(0, 1, 0, 8));
        campos.setOpaque(false);
        campos.add(criarRotuloCampo(Tradutor.t("auth.reset.code_label")));
        campos.add(codigo);
        campos.add(criarRotuloCampo(Tradutor.t("auth.password")));
        campos.add(senha);
        campos.add(criarRotuloCampo(Tradutor.t("auth.confirm_password")));
        campos.add(confirmarSenha);

        boolean[] redefinida = {false};
        JButton cancelar = new ComponenteUI.BotaoContorno(Tradutor.t("action.cancel"));
        JButton concluir = new ComponenteUI.BotaoPrimario(Tradutor.t("auth.reset.complete"));
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        botoes.add(cancelar);
        botoes.add(concluir);
        cancelar.addActionListener(event -> dialog.dispose());
        concluir.addActionListener(event -> {
            char[] senhaValor = senha.getPassword();
            char[] confirmacao = confirmarSenha.getPassword();
            if (!codigo.getText().trim().matches("\\d{8}")
                    || senhaValor.length == 0 || confirmacao.length == 0) {
                JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.required_fields"),
                    Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                java.util.Arrays.fill(senhaValor, '\0');
                java.util.Arrays.fill(confirmacao, '\0');
                return;
            }
            if (!java.util.Arrays.equals(senhaValor, confirmacao)) {
                JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.password_mismatch"),
                    Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                senha.setText("");
                confirmarSenha.setText("");
                java.util.Arrays.fill(senhaValor, '\0');
                java.util.Arrays.fill(confirmacao, '\0');
                return;
            }
            try {
                RemoteClient.completePasswordReset(desafio, codigo.getText().trim(), senhaValor);
                redefinida[0] = true;
                JOptionPane.showMessageDialog(dialog, Tradutor.t("auth.reset.success"),
                    Tradutor.t("auth.reset.complete_title"), JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                    Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                senha.setText("");
                confirmarSenha.setText("");
            } finally {
                java.util.Arrays.fill(senhaValor, '\0');
                java.util.Arrays.fill(confirmacao, '\0');
            }
        });

        dialog.setContentPane(criarCartaoAutenticacao(
            Tradutor.t("auth.reset.complete_title"), Tradutor.t("auth.reset.complete_subtitle"),
            campos, botoes));
        dialog.getRootPane().setDefaultButton(concluir);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(proprietario);
        dialog.setVisible(true);
        if (!redefinida[0]) {
            try {
                RemoteClient.cancelPasswordReset(desafio);
            } catch (IllegalStateException ex) {
                System.err.println("Falha ao cancelar redefinição de senha: " + ex.getMessage());
            }
        }
        return redefinida[0];
    }

    private static JComboBox<IdiomaOpcao> criarSeletorIdioma() {
        JComboBox<IdiomaOpcao> combo = new JComboBox<>();
        for (Locale locale : Tradutor.getIdiomasDisponiveis()) combo.addItem(new IdiomaOpcao(locale));
        combo.setOpaque(true);
        combo.setBackground(Color.WHITE);
        combo.setForeground(new Color(17, 24, 39));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component componente = super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                Locale locale = value instanceof IdiomaOpcao
                    ? ((IdiomaOpcao) value).locale : Tradutor.getIdioma();
                componente.setFont(UITheme.fontForLocale(locale, Font.PLAIN, 12));
                componente.setBackground(isSelected ? UITheme.ACCENT : UITheme.BG_CARD);
                componente.setForeground(isSelected ? UITheme.TEXT_WHITE : UITheme.TEXT_PRIMARY);
                return componente;
            }
        });
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).locale.equals(Tradutor.getIdioma())) {
                combo.setSelectedIndex(i);
                break;
            }
        }
        return combo;
    }
}
