package apresentacao;

import dados.catalogo.Servico;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PainelServicos extends PainelBase {

    private final JTextField txtCodigo = new JTextField(18);
    private final JTextField txtDescricao = new JTextField(18);
    private final JTextField txtCategoria = new JTextField(18);
    private final JTextField txtTempo = new JTextField(18);
    private final JTextField txtMaoObra = new JTextField(18);
    private final JTextField txtGarantia = new JTextField(18);

    private final DefaultTableModel tabela = modelo(
            "Código", "Descrição", "Categoria", "Tempo médio (min)", "Mão de obra (R$)", "Garantia (dias)");
    private final JTable grade = new JTable(tabela);

    public PainelServicos(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Código:", "Descrição:", "Categoria:", "Tempo médio (min):",
                        "Valor mão de obra:", "Garantia (dias):"},
                new JComponent[]{txtCodigo, txtDescricao, txtCategoria, txtTempo, txtMaoObra, txtGarantia});

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btLimpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btCadastrar);
        botoes.add(btLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Novo serviço", form), BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Serviços cadastrados", new JScrollPane(grade)), BorderLayout.CENTER);

        btCadastrar.addActionListener(e -> cadastrar());
        btLimpar.addActionListener(e -> limpar());
    }

    private void cadastrar() {
        try {
            Servico s = new Servico(
                    lerTexto(txtCodigo, "Código"),
                    lerTexto(txtDescricao, "Descrição"),
                    txtCategoria.getText().trim(),
                    lerInt(txtTempo, "Tempo médio"),
                    lerDouble(txtMaoObra, "Valor mão de obra"),
                    lerInt(txtGarantia, "Garantia"));
            sistema.cadastrarServico(s);
            info("Serviço cadastrado com sucesso.");
            limpar();
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void limpar() {
        txtCodigo.setText(""); txtDescricao.setText(""); txtCategoria.setText("");
        txtTempo.setText(""); txtMaoObra.setText(""); txtGarantia.setText("");
    }

    @Override
    public void atualizar() {
        tabela.setRowCount(0);
        for (Servico s : sistema.listarServicos()) {
            tabela.addRow(new Object[]{
                    s.getCodigo(), s.getDescricao(), s.getCategoria(), s.getTempoMedioMin(),
                    String.format("%.2f", s.getValorMaoObra()), s.getGarantiaDias()});
        }
    }
}
