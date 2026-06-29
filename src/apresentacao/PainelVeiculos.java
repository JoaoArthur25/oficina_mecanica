package apresentacao;

import dados.cliente.Cliente;
import dados.cliente.Veiculo;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PainelVeiculos extends PainelBase {

    private final JTextField txtPlaca = new JTextField(15);
    private final JTextField txtMarca = new JTextField(15);
    private final JTextField txtModelo = new JTextField(15);
    private final JTextField txtAno = new JTextField(15);
    private final JTextField txtCor = new JTextField(15);
    private final JTextField txtChassi = new JTextField(15);
    private final JTextField txtKm = new JTextField(15);
    private final JTextField txtObs = new JTextField(15);
    private final JComboBox<Cliente> cmbProprietario = new JComboBox<>();

    private final DefaultTableModel tabela = modelo(
            "Placa", "Marca", "Modelo", "Ano", "Cor", "Chassi", "KM", "Proprietário", "Observações");
    private final JTable grade = new JTable(tabela);

    public PainelVeiculos(Sistema sistema) {
        super(sistema);

        JPanel form = formulario(
                new String[]{"Placa:", "Marca:", "Modelo:", "Ano fabricação:", "Cor:",
                        "Chassi:", "Quilometragem:", "Observações:", "Proprietário:"},
                new JComponent[]{txtPlaca, txtMarca, txtModelo, txtAno, txtCor,
                        txtChassi, txtKm, txtObs, cmbProprietario});

        JButton btCadastrar = new JButton("Cadastrar");
        JButton btLimpar = new JButton("Limpar");
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btCadastrar);
        botoes.add(btLimpar);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Novo veículo", form), BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Veículos cadastrados", new JScrollPane(grade)), BorderLayout.CENTER);

        btCadastrar.addActionListener(e -> cadastrar());
        btLimpar.addActionListener(e -> limpar());
    }

    private void cadastrar() {
        try {
            Cliente dono = (Cliente) cmbProprietario.getSelectedItem();
            if (dono == null) throw new IllegalArgumentException("Cadastre/selecione um cliente proprietário.");
            Veiculo v = new Veiculo(
                    lerTexto(txtPlaca, "Placa"),
                    lerTexto(txtMarca, "Marca"),
                    lerTexto(txtModelo, "Modelo"),
                    lerInt(txtAno, "Ano fabricação"),
                    txtCor.getText().trim(),
                    txtChassi.getText().trim(),
                    lerInt(txtKm, "Quilometragem"),
                    dono);
            v.setObservacoes(txtObs.getText().trim());
            sistema.cadastrarVeiculo(v);
            info("Veículo cadastrado com sucesso.");
            limpar();
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void limpar() {
        txtPlaca.setText(""); txtMarca.setText(""); txtModelo.setText("");
        txtAno.setText(""); txtCor.setText(""); txtChassi.setText("");
        txtKm.setText(""); txtObs.setText("");
    }

    @Override
    public void atualizar() {
        preencherCombo(cmbProprietario, sistema.listarClientes(),
                c -> c.getNome() + " (" + c.getCpfCnpj() + ")");
        tabela.setRowCount(0);
        for (Veiculo v : sistema.listarVeiculos()) {
            tabela.addRow(new Object[]{
                    v.getPlaca(), v.getMarca(), v.getModelo(), v.getAnoFabricacao(), v.getCor(),
                    v.getChassi(), v.getQuilometragem(), v.getProprietario().getNome(), v.getObservacoes()});
        }
    }
}
