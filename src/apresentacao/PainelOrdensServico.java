package apresentacao;

import dados.atendimento.ItemPeca;
import dados.atendimento.ItemServico;
import dados.atendimento.OrdemServico;
import dados.catalogo.Peca;
import dados.catalogo.Servico;
import dados.cliente.Mecanico;
import dados.cliente.Veiculo;
import dados.enums.StatusOS;
import dados.financeiro.Orcamento;
import negocio.Sistema;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;

public class PainelOrdensServico extends PainelBase {

    private final JComboBox<Veiculo> cmbVeiculo = new JComboBox<>();
    private final JComboBox<Mecanico> cmbMecanico = new JComboBox<>();
    private final JTextField txtKm = new JTextField(8);
    private final JTextField txtProblema = new JTextField(20);
    private final JTextField txtPrevisao = new JTextField(10);

    private final DefaultTableModel tabela = modelo(
            "Nº", "Veículo", "Cliente", "Mecânico", "Status", "Entrada", "Serviços", "Peças", "Total (R$)");
    private final JTable grade = new JTable(tabela);

    private final JComboBox<Servico> cmbServico = new JComboBox<>();
    private final JComboBox<Mecanico> cmbExecutor = new JComboBox<>();
    private final JTextField txtQtdServico = new JTextField(4);
    private final JTextField txtValorServico = new JTextField(6);

    private final JComboBox<Peca> cmbPecaOS = new JComboBox<>();
    private final JTextField txtQtdPeca = new JTextField(4);

    private final JComboBox<StatusOS> cmbStatus = new JComboBox<>(StatusOS.values());
    private final JTextField txtDesconto = new JTextField(6);

    public PainelOrdensServico(Sistema sistema) {
        super(sistema);

        add(criarTopo(), BorderLayout.NORTH);
        add(comTitulo("Ordens de serviço", new JScrollPane(grade)), BorderLayout.CENTER);
        add(criarOperacoes(), BorderLayout.EAST);
    }

    private JPanel criarTopo() {
        JPanel form = formulario(
                new String[]{"Veículo:", "Mecânico responsável:", "KM entrada:",
                        "Problema relatado:", "Previsão (dd/MM/aaaa):"},
                new JComponent[]{cmbVeiculo, cmbMecanico, txtKm, txtProblema, txtPrevisao});
        JButton btAbrir = new JButton("Abrir ordem de serviço");
        btAbrir.addActionListener(e -> abrirOS());
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(comTitulo("Abrir nova OS", form), BorderLayout.CENTER);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(btAbrir);
        topo.add(p, BorderLayout.SOUTH);
        return topo;
    }

    private JComponent criarOperacoes() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        JPanel servico = formulario(
                new String[]{"Serviço:", "Executor:", "Qtd:", "Valor cobrado:"},
                new JComponent[]{cmbServico, cmbExecutor, txtQtdServico, txtValorServico});
        JButton btAddServico = new JButton("Adicionar serviço à OS");
        btAddServico.addActionListener(e -> adicionarServico());
        painel.add(montarBloco("Serviço executado", servico, btAddServico));

        JPanel peca = formulario(
                new String[]{"Peça:", "Qtd:"},
                new JComponent[]{cmbPecaOS, txtQtdPeca});
        JButton btAddPeca = new JButton("Adicionar peça à OS");
        btAddPeca.addActionListener(e -> adicionarPeca());
        painel.add(montarBloco("Peça utilizada", peca, btAddPeca));

        JButton btStatus = new JButton("Alterar status");
        btStatus.addActionListener(e -> alterarStatus());
        JPanel status = formulario(new String[]{"Status:"}, new JComponent[]{cmbStatus});
        painel.add(montarBloco("Status da OS", status, btStatus));

        JButton btOrcar = new JButton("Concluir e gerar orçamento");
        btOrcar.addActionListener(e -> gerarOrcamento());
        JButton btDetalhes = new JButton("Ver detalhes da OS");
        btDetalhes.addActionListener(e -> verDetalhes());
        JPanel orc = formulario(new String[]{"Desconto (R$):"}, new JComponent[]{txtDesconto});
        JPanel botoesOrc = new JPanel(new GridLayout(0, 1, 4, 4));
        botoesOrc.add(btOrcar);
        botoesOrc.add(btDetalhes);
        painel.add(montarBloco("Orçamento", orc, botoesOrc));

        painel.add(Box.createVerticalGlue());
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(painel, BorderLayout.NORTH);
        return wrap;
    }

    private JPanel montarBloco(String titulo, JComponent form, JComponent acao) {
        JPanel bloco = new JPanel(new BorderLayout(4, 4));
        bloco.setOpaque(false);
        bloco.setBorder(Estilo.bordaTitulada(titulo));
        bloco.add(form, BorderLayout.CENTER);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(acao);
        bloco.add(p, BorderLayout.SOUTH);
        bloco.setAlignmentX(Component.LEFT_ALIGNMENT);
        return bloco;
    }

    private OrdemServico osSelecionada() {
        int linha = grade.getSelectedRow();
        if (linha < 0) { erro("Selecione uma ordem de serviço na tabela."); return null; }
        return sistema.listarOrdens().get(linha);
    }

    private void abrirOS() {
        try {
            Veiculo v = (Veiculo) cmbVeiculo.getSelectedItem();
            Mecanico m = (Mecanico) cmbMecanico.getSelectedItem();
            Date previsao = lerData(txtPrevisao, "Previsão");
            OrdemServico os = sistema.abrirOrdemServico(v, lerInt(txtKm, "KM entrada"),
                    lerTexto(txtProblema, "Problema relatado"), m, previsao);
            info("OS #" + os.getNumero() + " aberta com sucesso.");
            txtKm.setText(""); txtProblema.setText(""); txtPrevisao.setText("");
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void adicionarServico() {
        OrdemServico os = osSelecionada();
        if (os == null) return;
        try {
            Servico s = (Servico) cmbServico.getSelectedItem();
            Mecanico exec = (Mecanico) cmbExecutor.getSelectedItem();
            sistema.adicionarServicoOS(os, s, lerInt(txtQtdServico, "Qtd"),
                    lerDouble(txtValorServico, "Valor cobrado"), exec);
            info("Serviço adicionado à OS #" + os.getNumero() + ".");
            txtQtdServico.setText(""); txtValorServico.setText("");
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void adicionarPeca() {
        OrdemServico os = osSelecionada();
        if (os == null) return;
        try {
            Peca p = (Peca) cmbPecaOS.getSelectedItem();
            sistema.adicionarPecaOS(os, p, lerInt(txtQtdPeca, "Qtd"));
            info("Peça adicionada à OS #" + os.getNumero() + ".");
            txtQtdPeca.setText("");
            atualizar();
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void alterarStatus() {
        OrdemServico os = osSelecionada();
        if (os == null) return;
        sistema.alterarStatusOS(os, (StatusOS) cmbStatus.getSelectedItem());
        info("Status da OS #" + os.getNumero() + " alterado para " + os.getStatus() + ".");
        atualizar();
    }

    private void gerarOrcamento() {
        OrdemServico os = osSelecionada();
        if (os == null) return;
        try {
            double desconto = txtDesconto.getText().isBlank() ? 0.0 : lerDouble(txtDesconto, "Desconto");
            Orcamento orc = sistema.gerarOrcamento(os, desconto);
            atualizar();
            mostrarTexto("Orçamento da OS #" + os.getNumero(), orc.detalhar());
        } catch (RuntimeException ex) {
            erro(ex.getMessage());
        }
    }

    private void verDetalhes() {
        OrdemServico os = osSelecionada();
        if (os == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("OS #").append(os.getNumero()).append('\n');
        sb.append("Veículo : ").append(os.getVeiculo().getPlaca())
                .append(" (").append(os.getVeiculo().getMarca()).append(' ')
                .append(os.getVeiculo().getModelo()).append(")\n");
        sb.append("Cliente : ").append(os.getVeiculo().getProprietario().getNome()).append('\n');
        sb.append("Mecânico: ").append(os.getMecanico().getNome()).append('\n');
        sb.append("Status  : ").append(os.getStatus()).append('\n');
        sb.append("Problema: ").append(os.getProblema()).append('\n');
        sb.append("Entrada : ").append(fmtData(os.getEntrada()))
                .append("   Saída: ").append(fmtData(os.getSaida())).append('\n');
        sb.append("\n--- Serviços ---\n");
        for (ItemServico is : os.getItensServico()) sb.append("  ").append(is).append('\n');
        sb.append("\n--- Peças ---\n");
        for (ItemPeca ip : os.getItensPeca()) sb.append("  ").append(ip).append('\n');
        sb.append(String.format("%nTotal: R$ %.2f", os.calcularTotal()));
        mostrarTexto("Detalhes da OS #" + os.getNumero(), sb.toString());
    }

    @Override
    public void atualizar() {
        preencherCombo(cmbVeiculo, sistema.listarVeiculos(),
                v -> v.getPlaca() + " - " + v.getMarca() + " " + v.getModelo());
        preencherCombo(cmbMecanico, sistema.listarMecanicos(), Mecanico::getNome);
        preencherCombo(cmbExecutor, sistema.listarMecanicos(), Mecanico::getNome);
        preencherCombo(cmbServico, sistema.listarServicos(),
                s -> s.getCodigo() + " - " + s.getDescricao());
        preencherCombo(cmbPecaOS, sistema.listarPecas(),
                p -> p.getCodigo() + " - " + p.getDescricao() + " (estoque: " + p.getEstoqueAtual() + ")");

        tabela.setRowCount(0);
        for (OrdemServico os : sistema.listarOrdens()) {
            tabela.addRow(new Object[]{
                    os.getNumero(), os.getVeiculo().getPlaca(),
                    os.getVeiculo().getProprietario().getNome(), os.getMecanico().getNome(),
                    os.getStatus(), fmtData(os.getEntrada()),
                    os.getItensServico().size(), os.getItensPeca().size(),
                    String.format("%.2f", os.calcularTotal())});
        }
    }
}
