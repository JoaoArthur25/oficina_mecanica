package apresentacao;

import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

public abstract class PainelBase extends JPanel {

    protected final Sistema sistema;
    protected static final SimpleDateFormat DATA = new SimpleDateFormat("dd/MM/yyyy");

    protected PainelBase(Sistema sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(10, 10));
        setBackground(Estilo.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public abstract void atualizar();

    protected DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    protected JPanel formulario(String[] rotulos, JComponent[] campos) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rotulos.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0; g.fill = GridBagConstraints.NONE;
            p.add(new JLabel(rotulos[i]), g);
            g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            p.add(campos[i], g);
        }
        return p;
    }

    protected JPanel comTitulo(String titulo, Component centro) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setOpaque(false);
        p.setBorder(Estilo.bordaTitulada(titulo));
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    protected <T> void preencherCombo(JComboBox<T> combo, List<T> itens, Function<T, String> label) {
        Object selecionado = combo.getSelectedItem();
        combo.removeAllItems();
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int idx,
                                                          boolean sel, boolean foco) {
                super.getListCellRendererComponent(lista, valor, idx, sel, foco);
                if (valor != null) setText(label.apply((T) valor));
                return this;
            }
        });
        for (T item : itens) combo.addItem(item);
        if (selecionado != null) combo.setSelectedItem(selecionado);
    }

    protected void erro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    protected void info(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean confirma(String mensagem) {
        return JOptionPane.showConfirmDialog(this, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected void mostrarTexto(String titulo, String texto) {
        JTextArea area = new JTextArea(texto, 22, 56);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
    }

    protected int lerInt(JTextField campo, String nome) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo '" + nome + "' deve ser um número inteiro.");
        }
    }

    protected double lerDouble(JTextField campo, String nome) {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo '" + nome + "' deve ser um número.");
        }
    }

    protected String lerTexto(JTextField campo, String nome) {
        String v = campo.getText().trim();
        if (v.isEmpty()) throw new IllegalArgumentException("O campo '" + nome + "' é obrigatório.");
        return v;
    }

    protected Date lerData(JTextField campo, String nome) {
        String v = campo.getText().trim();
        if (v.isEmpty()) return null;
        try {
            DATA.setLenient(false);
            return DATA.parse(v);
        } catch (ParseException e) {
            throw new IllegalArgumentException("O campo '" + nome + "' deve estar no formato dd/MM/aaaa.");
        }
    }

    protected static String fmtData(Date d) {
        return d == null ? "-" : DATA.format(d);
    }
}
