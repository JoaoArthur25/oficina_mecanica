package apresentacao;

import dados.cliente.Mecanico;
import dados.enums.Especialidade;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;

public class PainelMecanicos extends PainelBase {

    private final JTextField txtNome = new JTextField(18);
    private final JTextField txtCpf = new JTextField(18);
    private final JTextField txtAdmissao = new JTextField(18);
    private final JComboBox<Especialidade> cmbEspecialidade = new JComboBox<>(Especialidade.values());
    private final JTextField txtComissao = new JTextField(18);

    private final DefaultTableModel tabela = modelo(
            "Nome", "CPF", "Admissão", "Especialidade", "Comissão (%)");
    private final JTable grade = new JTable(tabela);

    public PainelMecanicos(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Nome:", "CPF:", "Data admissão (dd/MM/aaaa):", "Especialidade:", "Comissão (%):"},
                new JComponent[]{txtNome, txtCpf, txtAdmissao, cmbEspecialidade, txtComissao});

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btLimpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btCadastrar);
        botoes.add(btLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Novo mecânico", form), BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Mecânicos cadastrados", new JScrollPane(grade)), BorderLayout.CENTER);

        btCadastrar.addActionListener(e -> cadastrar());
        btLimpar.addActionListener(e -> limpar());
    }

    private void cadastrar() {
        try {
            Date admissao = lerData(txtAdmissao, "Data admissão");
            Mecanico m = new Mecanico(
                    lerTexto(txtNome, "Nome"),
                    lerTexto(txtCpf, "CPF"),
                    admissao != null ? admissao : new Date(),
                    (Especialidade) cmbEspecialidade.getSelectedItem(),
                    lerDouble(txtComissao, "Comissão"));
            sistema.cadastrarMecanico(m);
            info("Mecânico cadastrado com sucesso.");
            limpar();
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void limpar() {
        txtNome.setText(""); txtCpf.setText(""); txtAdmissao.setText("");
        cmbEspecialidade.setSelectedIndex(0); txtComissao.setText("");
    }

    @Override
    public void atualizar() {
        tabela.setRowCount(0);
        for (Mecanico m : sistema.listarMecanicos()) {
            tabela.addRow(new Object[]{
                    m.getNome(), m.getCpf(), fmtData(m.getDataAdmissao()),
                    m.getEspecialidade(), String.format("%.1f", m.getComissaoPct())});
        }
    }
}
