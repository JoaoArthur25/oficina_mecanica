package apresentacao;

import dados.catalogo.Peca;
import dados.enums.StatusPedido;
import dados.estoque.Fornecedor;
import dados.estoque.PedidoPeca;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;

public class PainelPedidos extends PainelBase {

    private final JComboBox<Peca> cmbPeca = new JComboBox<>();
    private final JComboBox<Fornecedor> cmbFornecedor = new JComboBox<>();
    private final JTextField txtPrevisao = new JTextField(14);
    private final JTextField txtValor = new JTextField(14);

    private final DefaultTableModel tabela = modelo(
            "Peça", "Fornecedor", "Data pedido", "Previsão entrega", "Status", "Valor (R$)");
    private final JTable grade = new JTable(tabela);

    public PainelPedidos(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Peça:", "Fornecedor:", "Previsão entrega (dd/MM/aaaa):", "Valor do pedido:"},
                new JComponent[]{cmbPeca, cmbFornecedor, txtPrevisao, txtValor});

        JButton btPedir = new JButton("Realizar pedido");
        JButton btEntrega = new JButton("Registrar entrega (dá entrada no estoque)");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btPedir);
        botoes.add(btEntrega);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Novo pedido de peça", form), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(new JScrollPane(grade), BorderLayout.CENTER);
        centro.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Pedidos realizados", centro), BorderLayout.CENTER);

        btPedir.addActionListener(e -> realizarPedido());
        btEntrega.addActionListener(e -> registrarEntrega());
    }

    private void realizarPedido() {
        try {
            Peca p = (Peca) cmbPeca.getSelectedItem();
            Fornecedor f = (Fornecedor) cmbFornecedor.getSelectedItem();
            Date previsao = lerData(txtPrevisao, "Previsão entrega");
            double valor = lerDouble(txtValor, "Valor do pedido");
            sistema.realizarPedidoPeca(p, f, previsao, valor);
            info("Pedido realizado com sucesso.");
            txtPrevisao.setText(""); txtValor.setText("");
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void registrarEntrega() {
        int linha = grade.getSelectedRow();
        if (linha < 0) { erro("Selecione um pedido na tabela."); return; }
        PedidoPeca pedido = sistema.listarPedidos().get(linha);
        if (pedido.getStatus() == StatusPedido.RECEBIDO) { info("Pedido já recebido."); return; }
        try {
            String sQtd = JOptionPane.showInputDialog(this,
                    "Quantidade recebida de '" + pedido.getPeca().getDescricao() + "':");
            if (sQtd == null) return;
            int qtd = Integer.parseInt(sQtd.trim());
            String sVal = JOptionPane.showInputDialog(this, "Valor unitário (R$):",
                    String.valueOf(pedido.getPeca().getPrecoCusto()));
            if (sVal == null) return;
            double valor = Double.parseDouble(sVal.trim().replace(',', '.'));
            sistema.registrarEntradaEstoque(pedido.getPeca(), qtd, valor, pedido.getFornecedor(), pedido);
            info("Entrega registrada. Estoque atual de '" + pedido.getPeca().getDescricao()
                    + "': " + pedido.getPeca().getEstoqueAtual());
            atualizar();
        } catch (NumberFormatException ex) {
            erro("Quantidade e valor devem ser numéricos.");
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    @Override
    public void atualizar() {
        preencherCombo(cmbPeca, sistema.listarPecas(), p -> p.getCodigo() + " - " + p.getDescricao());
        preencherCombo(cmbFornecedor, sistema.listarFornecedores(), Fornecedor::getRazaoSocial);
        tabela.setRowCount(0);
        for (PedidoPeca p : sistema.listarPedidos()) {
            tabela.addRow(new Object[]{
                    p.getPeca().getDescricao(), p.getFornecedor().getRazaoSocial(),
                    fmtData(p.getDataPedido()), fmtData(p.getPrevisaoEntrega()),
                    p.getStatus(), String.format("%.2f", p.getValor())});
        }
    }
}
