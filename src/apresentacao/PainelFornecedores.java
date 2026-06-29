package apresentacao;

import dados.estoque.Fornecedor;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PainelFornecedores extends PainelBase {

    private final JTextField txtCnpj = new JTextField(18);
    private final JTextField txtRazao = new JTextField(18);
    private final JTextField txtTelefone = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtEndereco = new JTextField(18);
    private final JTextField txtCondicoes = new JTextField(18);

    private final DefaultTableModel tabela = modelo(
            "CNPJ", "Razão social", "Telefone", "E-mail", "Endereço", "Condições de pagamento");
    private final JTable grade = new JTable(tabela);

    public PainelFornecedores(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"CNPJ:", "Razão social:", "Telefone:", "E-mail:", "Endereço:", "Condições de pagamento:"},
                new JComponent[]{txtCnpj, txtRazao, txtTelefone, txtEmail, txtEndereco, txtCondicoes});

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btLimpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btCadastrar);
        botoes.add(btLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Novo fornecedor", form), BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Fornecedores cadastrados", new JScrollPane(grade)), BorderLayout.CENTER);

        btCadastrar.addActionListener(e -> cadastrar());
        btLimpar.addActionListener(e -> limpar());
    }

    private void cadastrar() {
        try {
            Fornecedor f = new Fornecedor(
                    lerTexto(txtCnpj, "CNPJ"),
                    lerTexto(txtRazao, "Razão social"),
                    txtTelefone.getText().trim(),
                    txtEmail.getText().trim(),
                    txtEndereco.getText().trim(),
                    txtCondicoes.getText().trim());
            sistema.cadastrarFornecedor(f);
            info("Fornecedor cadastrado com sucesso.");
            limpar();
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void limpar() {
        txtCnpj.setText(""); txtRazao.setText(""); txtTelefone.setText("");
        txtEmail.setText(""); txtEndereco.setText(""); txtCondicoes.setText("");
    }

    @Override
    public void atualizar() {
        tabela.setRowCount(0);
        for (Fornecedor f : sistema.listarFornecedores()) {
            tabela.addRow(new Object[]{
                    f.getCnpj(), f.getRazaoSocial(), f.getTelefone(),
                    f.getEmail(), f.getEndereco(), f.getCondicoesPagamento()});
        }
    }
}
