package apresentacao;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class Estilo {

    public static final Color PRIMARIA       = new Color(0x1E5AA8);
    public static final Color PRIMARIA_ESCURA = new Color(0x123E78);
    public static final Color DESTAQUE        = new Color(0x2F80ED);
    public static final Color FUNDO           = new Color(0xF3F5F9);
    public static final Color PAINEL          = new Color(0xFFFFFF);
    public static final Color TEXTO           = new Color(0x21262E);
    public static final Color TEXTO_SUAVE     = new Color(0x5B6470);
    public static final Color LINHA_ALTERNADA = new Color(0xEAF1FB);
    public static final Color SELECAO         = new Color(0xCBE0FB);
    public static final Color GRADE           = new Color(0xE2E7EF);
    public static final Color CABECALHO_TABELA = new Color(0x2B5C9E);

    public static final Font FONTE       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONTE_FORTE = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);

    private Estilo() {
    }

    public static void aplicarTema() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            return;
        }

        UIManager.put("control", FUNDO);
        UIManager.put("background", FUNDO);
        UIManager.put("nimbusBase", PRIMARIA);
        UIManager.put("nimbusBlueGrey", new Color(0xC2CCDA));
        UIManager.put("nimbusLightBackground", PAINEL);
        UIManager.put("text", TEXTO);
        UIManager.put("nimbusSelectionBackground", DESTAQUE);
        UIManager.put("nimbusSelection", DESTAQUE);
        UIManager.put("nimbusFocus", DESTAQUE);
        UIManager.put("defaultFont", FONTE);

        UIManager.put("Table.alternateRowColor", LINHA_ALTERNADA);
        UIManager.put("Table.background", PAINEL);
        UIManager.put("Table.selectionBackground", SELECAO);
        UIManager.put("Table.selectionForeground", TEXTO);

        UIManager.put("TabbedPane.selected", PAINEL);
        UIManager.put("TabbedPane.contentAreaColor", FUNDO);
        UIManager.put("TabbedPane.font", FONTE_FORTE);
    }

    public static Border bordaTitulada(String titulo) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, GRADE), titulo);
        tb.setTitleColor(PRIMARIA);
        tb.setTitleFont(FONTE_FORTE);
        return BorderFactory.createCompoundBorder(tb,
                BorderFactory.createEmptyBorder(4, 6, 4, 6));
    }

    public static JButton botaoPrimario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(DESTAQUE);
        b.setForeground(Color.WHITE);
        b.setFont(FONTE_FORTE);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void estilizarComponentes(Component c) {
        if (c instanceof JTable t) {
            estilizarTabela(t);
        } else if (c instanceof JButton b) {
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setFocusPainted(false);
        } else if (c instanceof JScrollPane sp) {
            sp.getViewport().setBackground(PAINEL);
            sp.setBorder(BorderFactory.createLineBorder(GRADE));
        }
        if (c instanceof Container cont) {
            for (Component filho : cont.getComponents()) estilizarComponentes(filho);
        }
    }

    public static void estilizarTabela(JTable t) {
        t.setRowHeight(28);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setGridColor(GRADE);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(SELECAO);
        t.setSelectionForeground(TEXTO);

        JTableHeader cab = t.getTableHeader();
        cab.setReorderingAllowed(false);
        cab.setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
                setHorizontalAlignment(LEFT);
            }

            @Override
            public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean sel,
                                                           boolean foco, int linha, int coluna) {
                super.getTableCellRendererComponent(tabela, valor, sel, foco, linha, coluna);
                setBackground(CABECALHO_TABELA);
                setForeground(Color.WHITE);
                setFont(FONTE_FORTE);
                setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
                return this;
            }
        });
    }

    public static JPanel cabecalho(String titulo, String subtitulo) {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, PRIMARIA_ESCURA, getWidth(), 0, PRIMARIA));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        banner.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lTitulo = new JLabel(titulo);
        lTitulo.setFont(FONTE_TITULO);
        lTitulo.setForeground(Color.WHITE);

        JLabel lSub = new JLabel(subtitulo);
        lSub.setForeground(new Color(0xD6E4F7));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(lTitulo);
        textos.add(lSub);

        banner.add(textos, BorderLayout.WEST);
        return banner;
    }
}
