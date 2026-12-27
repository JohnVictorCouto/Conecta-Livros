package view;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import util.Tradutor;

/**
 * Reúne componentes Swing reutilizáveis com aparência e dimensões
 * consistentes com o tema visual da aplicação.
 */
public class ComponenteUI {

    public static String truncar(String texto, int limite) {
        if (texto == null) return "";
        String valor = texto.trim();
        if (limite < 4 || valor.length() <= limite) return valor;
        return valor.substring(0, limite - 1) + "…";
    }

    public static JLabel rotuloTruncavel(String texto, int limite, Font fonte) {
        String completo = texto == null ? "" : texto;
        JLabel rotulo = new JLabel(truncar(completo, limite));
        rotulo.setFont(fonte);
        if (!completo.equals(rotulo.getText())) rotulo.setToolTipText(completo);
        return rotulo;
    }

    public static class IndicadorCarregamento extends JPanel {
        private final JLabel label;
        private final JProgressBar progresso;
        public IndicadorCarregamento(String texto) {
            setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
            setOpaque(false);
            progresso = new JProgressBar();
            progresso.setIndeterminate(true);
            progresso.setPreferredSize(new Dimension(90, 10));
            label = new JLabel(texto);
            label.setFont(UITheme.fontSubtitle());
            label.setForeground(UITheme.TEXT_SECONDARY);
            add(progresso);
            add(label);
        }
        public void setTexto(String texto) { label.setText(texto); }
        public void parar() { progresso.setIndeterminate(false); progresso.setValue(100); }
    }

    public static class Paginacao extends JPanel {
        private final JButton anterior = new BotaoContornoSm(Tradutor.t("pagination.previous"));
        private final JButton proxima = new BotaoContornoSm(Tradutor.t("pagination.next"));
        private final JLabel info = new JLabel();
        private int paginaAtual;
        private int totalPaginas;
        private Runnable onChange;
        private boolean atualizando;

        public Paginacao() {
            setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            setOpaque(false);
            anterior.setPreferredSize(new Dimension(110, 30));
            proxima.setPreferredSize(new Dimension(110, 30));
            anterior.addActionListener(e -> mostrar(paginaAtual - 1));
            proxima.addActionListener(e -> mostrar(paginaAtual + 1));
            info.setFont(UITheme.fontSmall());
            info.setForeground(UITheme.TEXT_SECONDARY);
            add(anterior);
            add(info);
            add(proxima);
            mostrar(1);
        }

        public void setOnChange(Runnable callback) { onChange = callback; }

        public void mostrar(int pagina) {
            if (totalPaginas < 1) {
                paginaAtual = 1;
                totalPaginas = 1;
            }
            paginaAtual = Math.max(1, Math.min(pagina, totalPaginas));
            anterior.setEnabled(paginaAtual > 1);
            proxima.setEnabled(paginaAtual < totalPaginas);
            info.setText(Tradutor.formatar("pagination.info", paginaAtual, totalPaginas));
            if (onChange != null && !atualizando) onChange.run();
        }

        public void setTotalItens(int totalItens, int itensPorPagina) {
            totalPaginas = Math.max(1, (int) Math.ceil(totalItens / (double) itensPorPagina));
            atualizando = true;
            mostrar(paginaAtual);
            atualizando = false;
        }

        public int getPaginaAtual() { return paginaAtual; }

        public int getOffset(int itensPorPagina) {
            return (paginaAtual - 1) * itensPorPagina;
        }
    }

    // Ação principal preenchida, usada para destacar a confirmação ou tarefa mais importante.
    public static class BotaoPrimario extends JButton {
        private boolean hovered = false;
        public BotaoPrimario(String texto) {
            super(texto);
            setFont(UITheme.fontButton());
            setForeground(UITheme.TEXT_WHITE);
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension ps = getPreferredSize();
            setPreferredSize(new Dimension(ps.width + 24, 36));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, hovered ? UITheme.ACCENT_HOVER : UITheme.ACCENT, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Variante compacta para ações secundárias em espaços reduzidos.
    public static class BotaoPrimarioSm extends JButton {
        private boolean hovered = false;
        public BotaoPrimarioSm(String texto) {
            super(texto);
            setFont(UITheme.fontSmallBold());
            setForeground(UITheme.TEXT_WHITE);
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(140, 30));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, hovered ? UITheme.ACCENT_HOVER : UITheme.ACCENT, 0, 0, getWidth(), getHeight(), 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Ação destrutiva destacada visualmente para reduzir o risco de seleção acidental.
    public static class BotaoPerigo extends JButton {
        private boolean hovered = false;
        public BotaoPerigo(String texto) {
            super(texto);
            setFont(UITheme.fontButton());
            setForeground(UITheme.TEXT_WHITE);
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension ps = getPreferredSize();
            setPreferredSize(new Dimension(ps.width + 24, 36));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, hovered ? new Color(185, 28, 28) : UITheme.DANGER, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Ação secundária sem preenchimento, mantendo o mesmo padrão de cores e cantos.
    public static class BotaoContorno extends JButton {
        protected boolean hovered = false;
        public BotaoContorno(String texto) {
            super(texto);
            setFont(UITheme.fontButton());
            setForeground(UITheme.ACCENT_TEXT);
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension ps = getPreferredSize();
            setPreferredSize(new Dimension(ps.width + 24, 36));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, hovered ? UITheme.ACCENT_LIGHT : UITheme.BG_CARD, 0, 0, getWidth(), getHeight(), 8);
            UITheme.drawRounded(g2, UITheme.ACCENT, 1.5f, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class BotaoContornoSm extends BotaoContorno {
        public BotaoContornoSm(String texto) {
            super(texto);
            setFont(UITheme.fontSmallBold());
            setPreferredSize(new Dimension(140, 30));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, hovered ? UITheme.ACCENT_LIGHT : UITheme.BG_CARD, 0, 0, getWidth(), getHeight(), 6);
            UITheme.drawRounded(g2, UITheme.ACCENT, 1.2f, 0, 0, getWidth(), getHeight(), 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Controle de filtro com estilo consistente com os demais botões da interface.
    public static class BotaoFiltro extends JButton {
        private boolean ativo = false;
        private boolean hovered = false;
        public BotaoFiltro(String texto) {
            super(texto);
            setFont(UITheme.fontBodyBold());
            setFocusPainted(false); setBorderPainted(false);
            setContentAreaFilled(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension ps = getPreferredSize();
            setPreferredSize(new Dimension(ps.width + 20, 32));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
            atualizarCores();
        }
        public void setAtivo(boolean ativo) {
            this.ativo = ativo;
            atualizarCores();
            repaint();
        }
        public boolean isAtivo() { return ativo; }
        private void atualizarCores() {
            setForeground(ativo ? UITheme.TEXT_WHITE : UITheme.TEXT_SECONDARY);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            if (ativo) {
                UITheme.fillRounded(g2, UITheme.ACCENT, 0, 0, getWidth(), getHeight(), 20);
            } else {
                UITheme.fillRounded(g2, hovered ? UITheme.DIVIDER : UITheme.BG_WHITE, 0, 0, getWidth(), getHeight(), 20);
                UITheme.drawRounded(g2, UITheme.BORDER, 1f, 0, 0, getWidth(), getHeight(), 20);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Campo de busca que reserva espaço para o ícone e mantém o estilo compartilhado.
    public static class CampoBusca extends JPanel {
        private final JTextField campo;
        public CampoBusca(String placeholder, int width) {
            setLayout(new BorderLayout(8, 0));
            setOpaque(false);
            setPreferredSize(new Dimension(width, 42));

            JLabel ico = new JLabel("🔍");
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            ico.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

            campo = new JTextField() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    UITheme.enableAA(g2);
                    g2.setColor(UITheme.BG_WHITE);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                    if (getText().isEmpty() && !isFocusOwner()) {
                        Graphics2D g3 = (Graphics2D) g.create();
                        g3.setColor(UITheme.TEXT_MUTED);
                        g3.setFont(UITheme.fontBody());
                        FontMetrics fm = g3.getFontMetrics();
                        g3.drawString(placeholder, 4, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                        g3.dispose();
                    }
                }
            };
            campo.setFont(UITheme.fontBody());
            campo.setForeground(UITheme.TEXT_PRIMARY);
            campo.setOpaque(false);
            campo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
            campo.setBackground(UITheme.BG_WHITE);
            add(ico, BorderLayout.WEST);
            add(campo, BorderLayout.CENTER);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, UITheme.BG_WHITE, 0, 0, getWidth(), getHeight(), 8);
            UITheme.drawRounded(g2, UITheme.BORDER, 1.5f, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
        }
        public JTextField getCampo() { return campo; }
        public String getText() { return campo.getText(); }
        public void addKeyListener(KeyListener kl) { campo.addKeyListener(kl); }
    }

    // Entrada de texto de uma linha para formulários e filtros.
    public static class CampoTexto extends JTextField {
        private String placeholder;
        private boolean focused = false;
        public CampoTexto(String placeholder) {
            this.placeholder = placeholder;
            setFont(UITheme.fontBody());
            setForeground(UITheme.TEXT_PRIMARY);
            setBackground(UITheme.BG_WHITE);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            setPreferredSize(new Dimension(200, 40));
            addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { focused = true;  repaint(); }
                public void focusLost(FocusEvent e)   { focused = false; repaint(); }
            });
        }
        public void setPlaceholder(String placeholder) {
            this.placeholder = placeholder;
            repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, UITheme.BG_WHITE, 0, 0, getWidth(), getHeight(), 8);
            UITheme.drawRounded(g2, focused ? UITheme.BORDER_FOCUS : UITheme.BORDER, focused ? 2f : 1.5f, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setColor(UITheme.TEXT_MUTED);
                g3.setFont(UITheme.fontBody());
                FontMetrics fm = g3.getFontMetrics();
                g3.drawString(placeholder, 12, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g3.dispose();
            }
        }
    }

    // Entrada de texto multilinha para descrições e conteúdos maiores.
    public static class AreaTexto extends JTextArea {
        public AreaTexto() {
            setFont(UITheme.fontBody());
            setForeground(UITheme.TEXT_PRIMARY);
            setBackground(UITheme.BG_WHITE);
            setLineWrap(true); setWrapStyleWord(true);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, UITheme.BG_WHITE, 0, 0, getWidth(), getHeight(), 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Etiqueta visual usada para identificar o gênero associado ao livro.
    public static class BadgeGenero extends JLabel {
        private final Color bg, fg;
        public BadgeGenero(String genero) {
            super(genero);
            this.bg = UITheme.badgeBg(genero);
            this.fg = UITheme.badgeFg(genero);
            setFont(UITheme.fontBadge());
            setForeground(fg);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            UITheme.fillRounded(g2, bg, 0, 0, getWidth(), getHeight(), 20);
            g2.dispose();
            super.paintComponent(g);
        }
        @Override public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 4, d.height + 4);
        }
    }

    // Etiqueta que diferencia disponibilidade, empréstimo e cópias indisponíveis.
    public static class BadgeStatus extends JLabel {
        public BadgeStatus(int exemplaresDisponiveis, int exemplaresEmprestados) {
            super(Tradutor.t(exemplaresDisponiveis > 0
                ? "state.available"
                : exemplaresEmprestados > 0 ? "state.borrowed" : "state.unavailable"));
            setFont(UITheme.fontSmall());
            setForeground(exemplaresDisponiveis > 0
                ? UITheme.SUCCESS
                : exemplaresEmprestados > 0 ? UITheme.DANGER : UITheme.TEXT_MUTED);
            setOpaque(false);
        }
    }

    // Painel branco com elevação visual para separar grupos de conteúdo do fundo.
    public static class CardPanel extends JPanel {
        private final int radius;
        public CardPanel() { this(12); }
        public CardPanel(int radius) {
            this.radius = radius;
            setBackground(UITheme.BG_CARD);
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            // Desenha a sombra antes do painel para criar profundidade sem cobrir o conteúdo.
            for (int i = 3; i >= 0; i--) {
                g2.setColor(new Color(0, 0, 0, 6));
                g2.fillRoundRect(i, i + 1, getWidth() - i * 2, getHeight() - i * 2, radius + 2, radius + 2);
            }
            UITheme.fillRounded(g2, UITheme.BG_CARD, 0, 0, getWidth(), getHeight(), radius);
            g2.dispose();
        }
    }

    // Borda reutilizável para aplicar cantos arredondados a campos e controles.
    public static class RoundedBorder extends AbstractBorder {
        private final Color color; private final int radius;
        public RoundedBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.enableAA(g2);
            g2.setColor(color); g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4, 8, 4, 8); }
    }

    // Tabela estilizada para manter cabeçalho, linhas e seleção alinhados ao tema da aplicação.
    public static void estilizarTabela(JTable t) {
        t.setRowHeight(48);
        t.setFont(UITheme.fontTableCell());
        t.setBackground(UITheme.BG_WHITE);
        t.setSelectionBackground(UITheme.ACCENT_LIGHT);
        t.setSelectionForeground(UITheme.ACCENT_TEXT);
        t.setGridColor(UITheme.DIVIDER);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFocusable(false);
        t.getTableHeader().setFont(UITheme.fontTableHeader());
        t.getTableHeader().setBackground(UITheme.BG_APP);
        t.getTableHeader().setForeground(UITheme.TEXT_SECONDARY);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));
        t.getTableHeader().setPreferredSize(new Dimension(0, 40));
        t.setDefaultRenderer(Object.class, new RenderTabela());
    }

    static class RenderTabela extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            JLabel c = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            c.setFont(UITheme.fontTableCell());
            c.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
            c.setOpaque(true);
            Color rowBackground;
            if (sel) {
                rowBackground = UITheme.ACCENT_LIGHT;
            } else {
                rowBackground = (row % 2 == 0 ? UITheme.BG_WHITE : UITheme.BG_APP);
            }
            c.setBackground(rowBackground);
            c.setForeground(sel ? UITheme.TEXT_PRIMARY : UITheme.TEXT_PRIMARY);
            c.setToolTipText(v == null ? null : String.valueOf(v));
            return c;
        }

    }

    public static boolean confirmar(Component parent, String mensagem, String titulo) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        painel.add(new JLabel(mensagem), BorderLayout.CENTER);
        int resposta = JOptionPane.showConfirmDialog(parent, painel, titulo,
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return resposta == JOptionPane.YES_OPTION;
    }

    public static void mostrarSucesso(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem,
            Tradutor.t("message.success"), JOptionPane.INFORMATION_MESSAGE);
    }

    public static void mostrarErro(Component parent, String mensagem) {
        JOptionPane.showMessageDialog(parent, mensagem,
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }

    // Área rolável sem bordas padrão, preservando o espaçamento definido pelo painel interno.
    public static JScrollPane scrollLimpo(Component c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.getVerticalScrollBar().setUnitIncrement(16);
        s.setBackground(UITheme.BG_APP);
        return s;
    }

    // Rótulo de campo com tipografia e contraste consistentes nos formulários.
    public static JLabel labelForm(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(UITheme.fontBodyBold());
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }

    public static JTextArea labelMultilinha(String texto, Font fonte, Color cor, int altura) {
        JTextArea area = new JTextArea(texto);
        area.setFont(fonte);
        area.setForeground(cor);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, altura));
        return area;
    }
}
