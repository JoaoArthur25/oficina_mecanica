package apresentacao;

import dados.atendimento.Garantia;
import dados.atendimento.OrdemServico;
import dados.catalogo.Servico;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;

public class PainelGarantias extends PainelBase {

    private final JComboBox<OrdemServico> cmbOS = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Serviço", "Peça"});
    private final JComboBox<Servico> cmbServico = new JComboBox<>();
    private final JTextField txtDescricaoPeca = new JTextField(16);
    private final JTextField txtDias = new JTextField(16);

    private final DefaultTableModel tabela = modelo(
            "OS", "Tipo / Item", "Prazo final", "Em garantia?", "Sem custo?");
    private final JTable grade = new JTable(tabela);

    public PainelGarantias(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Ordem de serviço:", "Tipo:", "Serviço:", "Descrição da peça:", "Dias de garantia:"},
                new JComponent[]{cmbOS, cmbTipo, cmbServico, txtDescricaoPeca, txtDias});

        JButton btRegistrar = new JButton("Registrar garantia");
        btRegistrar.addActionListener(e -> registrar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btRegistrar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Nova garantia", form), BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Garantias registradas", new JScrollPane(grade)), BorderLayout.CENTER);

        cmbTipo.addActionListener(e -> ajustarCampos());
        ajustarCampos();
    }

    private void ajustarCampos() {
        boolean servico = "Serviço".equals(cmbTipo.getSelectedItem());
        cmbServico.setEnabled(servico);
        txtDescricaoPeca.setEnabled(!servico);
    }

    private void registrar() {
        OrdemServico os = (OrdemServico) cmbOS.getSelectedItem();
        if (os == null) { erro("Selecione uma ordem de serviço."); return; }
        try {
            int dias = lerInt(txtDias, "Dias de garantia");
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, dias);
            Date prazo = cal.getTime();

            Garantia g;
            if ("Serviço".equals(cmbTipo.getSelectedItem())) {
                Servico s = (Servico) cmbServico.getSelectedItem();
                if (s == null) throw new IllegalArgumentException("Selecione o serviço.");
                g = new Garantia(os, s, null, prazo);
            } else {
                g = new Garantia(os, null, lerTexto(txtDescricaoPeca, "Descrição da peça"), prazo);
            }
            sistema.registrarGarantia(g);
            info("Garantia registrada.");
            txtDescricaoPeca.setText(""); txtDias.setText("");
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    @Override
    public void atualizar() {
        preencherCombo(cmbOS, sistema.listarOrdens(),
                os -> "OS #" + os.getNumero() + " - " + os.getVeiculo().getPlaca());
        preencherCombo(cmbServico, sistema.listarServicos(),
                s -> s.getCodigo() + " - " + s.getDescricao());
        tabela.setRowCount(0);
        for (Garantia g : sistema.listarGarantias()) {
            String item = g.getServico() != null
                    ? "Serviço: " + g.getServico().getDescricao()
                    : "Peça: " + g.getDescricaoPeca();
            tabela.addRow(new Object[]{
                    g.getOs().getNumero(), item, fmtData(g.getPrazoFinal()),
                    g.estaEmGarantia() ? "VÁLIDA" : "EXPIRADA",
                    g.isSemCusto() ? "Sim" : "Não"});
        }
    }
}
