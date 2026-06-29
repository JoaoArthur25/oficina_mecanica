package apresentacao;

import dados.catalogo.Peca;
import dados.estoque.MovimentoEstoque;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PainelPecas extends PainelBase {

    private final JTextField txtCodigo = new JTextField(14);
    private final JTextField txtDescricao = new JTextField(14);
    private final JTextField txtFabricante = new JTextField(14);
    private final JTextField txtCodFab = new JTextField(14);
    private final JTextField txtCompat = new JTextField(14);
    private final JTextField txtEstoque = new JTextField(14);
    private final JTextField txtMinimo = new JTextField(14);
    private final JTextField txtCusto = new JTextField(14);
    private final JTextField txtVenda = new JTextField(14);
    private final JTextField txtGarantia = new JTextField(14);

    private final DefaultTableModel tabela = modelo(
            "Código", "Descrição", "Fabricante", "Cód. Fab.", "Compatibilidade",
            "Estoque", "Mínimo", "Custo (R$)", "Venda (R$)", "Garantia", "Estoque baixo?");
    private final JTable grade = new JTable(tabela);

    public PainelPecas(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Código:", "Descrição:", "Fabricante:", "Cód. fabricante:", "Compatibilidade:",
                        "Estoque atual:", "Estoque mínimo:", "Preço custo:", "Preço venda:", "Garantia (dias):"},
                new JComponent[]{txtCodigo, txtDescricao, txtFabricante, txtCodFab, txtCompat,
                        txtEstoque, txtMinimo, txtCusto, txtVenda, txtGarantia});

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btLimpar = new JButton("Limpar");
        JPanel botoesForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesForm.add(btCadastrar);
        botoesForm.add(btLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Nova peça", form), BorderLayout.CENTER);
        topo.add(botoesForm, BorderLayout.SOUTH);

        JButton btEntrada = new JButton("Registrar entrada");
        JButton btSaida = new JButton("Registrar saída");
        JButton btMovimentos = new JButton("Ver movimentações");
        JPanel botoesEstoque = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesEstoque.add(new JLabel("Peça selecionada na tabela:"));
        botoesEstoque.add(btEntrada);
        botoesEstoque.add(btSaida);
        botoesEstoque.add(btMovimentos);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(new JScrollPane(grade), BorderLayout.CENTER);
        centro.add(botoesEstoque, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Peças em estoque", centro), BorderLayout.CENTER);

        btCadastrar.addActionListener(e -> cadastrar());
        btLimpar.addActionListener(e -> limpar());
        btEntrada.addActionListener(e -> movimentar(true));
        btSaida.addActionListener(e -> movimentar(false));
        btMovimentos.addActionListener(e -> verMovimentos());
    }

    private Peca pecaSelecionada() {
        int linha = grade.getSelectedRow();
        if (linha < 0) { erro("Selecione uma peça na tabela."); return null; }
        return sistema.listarPecas().get(linha);
    }

    private void cadastrar() {
        try {
            Peca p = new Peca(
                    lerTexto(txtCodigo, "Código"),
                    lerTexto(txtDescricao, "Descrição"),
                    txtFabricante.getText().trim(),
                    txtCodFab.getText().trim(),
                    txtCompat.getText().trim(),
                    lerInt(txtEstoque, "Estoque atual"),
                    lerInt(txtMinimo, "Estoque mínimo"),
                    lerDouble(txtCusto, "Preço custo"),
                    lerDouble(txtVenda, "Preço venda"),
                    lerInt(txtGarantia, "Garantia"));
            sistema.cadastrarPeca(p);
            info("Peça cadastrada com sucesso.");
            limpar();
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void movimentar(boolean entrada) {
        Peca p = pecaSelecionada();
        if (p == null) return;
        try {
            String sQtd = JOptionPane.showInputDialog(this,
                    (entrada ? "Quantidade de entrada" : "Quantidade de saída") + " de '" + p.getDescricao() + "':");
            if (sQtd == null) return;
            int qtd = Integer.parseInt(sQtd.trim());
            String sVal = JOptionPane.showInputDialog(this, "Valor unitário (R$):",
                    String.valueOf(entrada ? p.getPrecoCusto() : p.getPrecoVenda()));
            if (sVal == null) return;
            double valor = Double.parseDouble(sVal.trim().replace(',', '.'));
            if (entrada) sistema.registrarEntradaEstoque(p, qtd, valor, null, null);
            else sistema.registrarSaidaEstoque(p, qtd, valor);
            info("Movimentação registrada. Estoque atual: " + p.getEstoqueAtual());
            atualizar();
        } catch (NumberFormatException ex) {
            erro("Quantidade e valor devem ser numéricos.");
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void verMovimentos() {
        Peca p = pecaSelecionada();
        if (p == null) return;
        StringBuilder sb = new StringBuilder("Movimentações de '" + p.getDescricao() + "':\n\n");
        var movs = sistema.listarMovimentosPorPeca(p);
        if (movs.isEmpty()) sb.append("  (nenhuma movimentação registrada)");
        for (MovimentoEstoque m : movs) {
            sb.append(String.format("  %-7s qtd=%-3d unit=R$ %8.2f  %s  fornecedor=%s%n",
                    m.getTipo(), m.getQuantidade(), m.getValorUnitario(), fmtData(m.getDataHora()),
                    m.getFornecedor() != null ? m.getFornecedor().getRazaoSocial() : "-"));
        }
        mostrarTexto("Movimentações de estoque", sb.toString());
    }

    private void limpar() {
        txtCodigo.setText(""); txtDescricao.setText(""); txtFabricante.setText("");
        txtCodFab.setText(""); txtCompat.setText(""); txtEstoque.setText("");
        txtMinimo.setText(""); txtCusto.setText(""); txtVenda.setText(""); txtGarantia.setText("");
    }

    @Override
    public void atualizar() {
        tabela.setRowCount(0);
        for (Peca p : sistema.listarPecas()) {
            tabela.addRow(new Object[]{
                    p.getCodigo(), p.getDescricao(), p.getFabricante(), p.getCodigoFabricante(),
                    p.getCompatibilidade(), p.getEstoqueAtual(), p.getEstoqueMinimo(),
                    String.format("%.2f", p.getPrecoCusto()), String.format("%.2f", p.getPrecoVenda()),
                    p.getGarantiaDias(), p.estoqueBaixo() ? "SIM" : "não"});
        }
    }
}
