package apresentacao;

import dados.financeiro.Orcamento;
import dados.financeiro.Pagamento;
import dados.financeiro.Parcela;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;

public class PainelFinanceiro extends PainelBase {

    private final DefaultTableModel tabOrc = modelo(
            "OS", "Cliente", "Subtotal peças", "Subtotal mão de obra", "Desconto", "Total", "Data");
    private final JTable gradeOrc = new JTable(tabOrc);

    private final JComboBox<String> cmbForma = new JComboBox<>(new String[]{
            "Dinheiro", "PIX", "Cartão de Crédito", "Cartão de Débito", "Boleto"});
    private final JTextField txtParcelas = new JTextField(5);
    private final JTextField txtVencimento = new JTextField(10);

    private final DefaultTableModel tabPag = modelo(
            "OS", "Forma", "Parcelas", "Valor parcela", "Recebidas", "Atrasadas", "Total (R$)");
    private final JTable gradePag = new JTable(tabPag);

    public PainelFinanceiro(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Forma de pagamento:", "Nº parcelas:", "Venc. 1ª parcela (dd/MM/aaaa):"},
                new JComponent[]{cmbForma, txtParcelas, txtVencimento});
        JButton btPagar = new JButton("Registrar pagamento do orçamento selecionado");
        btPagar.addActionListener(e -> registrarPagamento());
        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.add(form, BorderLayout.CENTER);
        JPanel pBt = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pBt.add(btPagar);
        formWrap.add(pBt, BorderLayout.SOUTH);

        JPanel topo = new JPanel(new BorderLayout(6, 6));
        topo.add(comTitulo("Orçamentos gerados", new JScrollPane(gradeOrc)), BorderLayout.CENTER);
        topo.add(formWrap, BorderLayout.SOUTH);

        JButton btReceber = new JButton("Registrar recebimento de parcela");
        btReceber.addActionListener(e -> registrarRecebimento());
        JButton btParcelas = new JButton("Ver parcelas");
        btParcelas.addActionListener(e -> verParcelas());
        JPanel botoesPag = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoesPag.add(btReceber);
        botoesPag.add(btParcelas);
        JPanel pagWrap = new JPanel(new BorderLayout(6, 6));
        pagWrap.add(new JScrollPane(gradePag), BorderLayout.CENTER);
        pagWrap.add(botoesPag, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topo,
                comTitulo("Pagamentos", pagWrap));
        split.setResizeWeight(0.55);
        add(split, BorderLayout.CENTER);
    }

    private void registrarPagamento() {
        int linha = gradeOrc.getSelectedRow();
        if (linha < 0) { erro("Selecione um orçamento na tabela."); return; }
        Orcamento orc = sistema.listarOrcamentos().get(linha);
        try {
            Date venc = lerData(txtVencimento, "Venc. 1ª parcela");
            sistema.registrarPagamento(orc, (String) cmbForma.getSelectedItem(),
                    lerInt(txtParcelas, "Nº parcelas"), venc);
            info("Pagamento registrado.");
            txtParcelas.setText(""); txtVencimento.setText("");
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private Pagamento pagamentoSelecionado() {
        int linha = gradePag.getSelectedRow();
        if (linha < 0) { erro("Selecione um pagamento na tabela."); return null; }
        return sistema.listarPagamentos().get(linha);
    }

    private void registrarRecebimento() {
        Pagamento pag = pagamentoSelecionado();
        if (pag == null) return;
        try {
            String s = JOptionPane.showInputDialog(this,
                    "Número da parcela a receber (1 a " + pag.getNumParcelas() + "):");
            if (s == null) return;
            sistema.receberParcela(pag, Integer.parseInt(s.trim()));
            info("Recebimento registrado.");
            atualizar();
        } catch (NumberFormatException ex) {
            erro("Número de parcela inválido.");
        }
    }

    private void verParcelas() {
        Pagamento pag = pagamentoSelecionado();
        if (pag == null) return;
        StringBuilder sb = new StringBuilder("Pagamento " + pag.getFormaPagamento()
                + " - OS #" + pag.getOrcamento().getOs().getNumero() + "\n\n");
        for (Parcela p : pag.getParcelas()) {
            sb.append(String.format("  Parcela %d: R$ %8.2f  venc. %s  [%s]%s%n",
                    p.getNumero(), p.getValor(), fmtData(p.getVencimento()), p.getStatus(),
                    p.isAtrasada() ? "  ATRASADA" : ""));
        }
        sb.append(String.format("%nTotal recebido: R$ %.2f", pag.totalRecebido()));
        mostrarTexto("Parcelas do pagamento", sb.toString());
    }

    @Override
    public void atualizar() {
        tabOrc.setRowCount(0);
        for (Orcamento o : sistema.listarOrcamentos()) {
            tabOrc.addRow(new Object[]{
                    o.getOs().getNumero(), o.getOs().getVeiculo().getProprietario().getNome(),
                    String.format("%.2f", o.getSubtotalPecas()),
                    String.format("%.2f", o.getSubtotalMaoObra()),
                    String.format("%.2f", o.getDesconto()),
                    String.format("%.2f", o.getTotal()), fmtData(o.getData())});
        }
        tabPag.setRowCount(0);
        for (Pagamento p : sistema.listarPagamentos()) {
            tabPag.addRow(new Object[]{
                    p.getOrcamento().getOs().getNumero(), p.getFormaPagamento(), p.getNumParcelas(),
                    String.format("%.2f", p.getValorParcela()),
                    p.totalParcelasRecebidas() + "/" + p.getNumParcelas(),
                    p.totalParcelasAtrasadas(),
                    String.format("%.2f", p.getOrcamento().getTotal())});
        }
    }
}
