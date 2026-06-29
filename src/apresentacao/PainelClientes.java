package apresentacao;

import dados.atendimento.OrdemServico;
import dados.cliente.Cliente;
import dados.enums.TipoCliente;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PainelClientes extends PainelBase {

    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtCpfCnpj = new JTextField(20);
    private final JComboBox<TipoCliente> cmbTipo = new JComboBox<>(TipoCliente.values());
    private final JTextField txtEndereco = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtTelefones = new JTextField(20);

    private final DefaultTableModel tabela = modelo(
            "Nome", "CPF/CNPJ", "Tipo", "Endereço", "E-mail", "Telefones", "Veículos", "OS");
    private final JTable grade = new JTable(tabela);

    public PainelClientes(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Nome:", "CPF/CNPJ:", "Tipo:", "Endereço:", "E-mail:", "Telefones (vírgula):"},
                new JComponent[]{txtNome, txtCpfCnpj, cmbTipo, txtEndereco, txtEmail, txtTelefones});

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btLimpar = new JButton("Limpar");
        JButton btHistorico = new JButton("Ver histórico de OS");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btCadastrar);
        botoes.add(btLimpar);
        botoes.add(btHistorico);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Novo cliente", form), BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Clientes cadastrados", new JScrollPane(grade)), BorderLayout.CENTER);

        btCadastrar.addActionListener(e -> cadastrar());
        btLimpar.addActionListener(e -> limpar());
        btHistorico.addActionListener(e -> verHistorico());
    }

    private void cadastrar() {
        try {
            Cliente c = new Cliente(
                    lerTexto(txtNome, "Nome"),
                    lerTexto(txtCpfCnpj, "CPF/CNPJ"),
                    (TipoCliente) cmbTipo.getSelectedItem(),
                    txtEndereco.getText().trim(),
                    txtEmail.getText().trim());
            for (String tel : txtTelefones.getText().split(",")) {
                if (!tel.isBlank()) c.adicionarTelefone(tel.trim());
            }
            sistema.cadastrarCliente(c);
            info("Cliente cadastrado com sucesso.");
            limpar();
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void verHistorico() {
        int linha = grade.getSelectedRow();
        if (linha < 0) { erro("Selecione um cliente na tabela."); return; }
        Cliente c = sistema.listarClientes().get(linha);
        if (c.getHistoricoOS().isEmpty()) { info("Cliente sem ordens de serviço."); return; }
        StringBuilder sb = new StringBuilder("Histórico de OS de " + c.getNome() + ":\n\n");
        for (OrdemServico os : c.getHistoricoOS()) sb.append("  ").append(os).append('\n');
        mostrarTexto("Histórico do cliente", sb.toString());
    }

    private void limpar() {
        txtNome.setText("");
        txtCpfCnpj.setText("");
        cmbTipo.setSelectedIndex(0);
        txtEndereco.setText("");
        txtEmail.setText("");
        txtTelefones.setText("");
    }

    @Override
    public void atualizar() {
        tabela.setRowCount(0);
        for (Cliente c : sistema.listarClientes()) {
            tabela.addRow(new Object[]{
                    c.getNome(), c.getCpfCnpj(), c.getTipo(), c.getEndereco(), c.getEmail(),
                    String.join(", ", c.getTelefones()),
                    c.getVeiculos().size(), c.getHistoricoOS().size()});
        }
    }
}
