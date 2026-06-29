package apresentacao;

import dados.catalogo.Peca;
import dados.cliente.Mecanico;
import dados.enums.StatusOS;
import negocio.Sistema;

import javax.swing.*;
import java.awt.*;

public class PainelRelatorios extends PainelBase {

    private final JTextArea area = new JTextArea();

    public PainelRelatorios(Sistema sistema) {
        super(sistema);

        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JButton btAtualizar = new JButton("Atualizar relatório");
        btAtualizar.addActionListener(e -> atualizar());
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(btAtualizar);

        add(topo, BorderLayout.NORTH);
        add(comTitulo("Relatório geral da oficina", new JScrollPane(area)), BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        StringBuilder sb = new StringBuilder();

        sb.append("================ RESUMO GERAL ================\n");
        sb.append(String.format("Clientes ....... %d%n", sistema.listarClientes().size()));
        sb.append(String.format("Veículos ....... %d%n", sistema.listarVeiculos().size()));
        sb.append(String.format("Mecânicos ...... %d%n", sistema.listarMecanicos().size()));
        sb.append(String.format("Serviços ....... %d%n", sistema.listarServicos().size()));
        sb.append(String.format("Peças .......... %d%n", sistema.listarPecas().size()));
        sb.append(String.format("Fornecedores ... %d%n", sistema.listarFornecedores().size()));
        sb.append(String.format("Ordens serviço . %d%n", sistema.listarOrdens().size()));

        sb.append("\n============ ORDENS POR STATUS ==============\n");
        for (StatusOS st : StatusOS.values()) {
            sb.append(String.format("%-22s %d%n", st, sistema.listarOSPorStatus(st).size()));
        }

        sb.append("\n=========== PEÇAS COM ESTOQUE BAIXO =========\n");
        var baixo = sistema.listarPecasEstoqueBaixo();
        if (baixo.isEmpty()) sb.append("(nenhuma)\n");
        for (Peca p : baixo) {
            sb.append(String.format("  %-30s atual=%-3d mínimo=%d%n",
                    p.getDescricao(), p.getEstoqueAtual(), p.getEstoqueMinimo()));
        }

        sb.append("\n========= COMISSÃO POR MECÂNICO =============\n");
        for (Mecanico m : sistema.listarMecanicos()) {
            sb.append(String.format("  %-25s R$ %10.2f%n", m.getNome(), sistema.comissaoTotalMecanico(m)));
        }

        sb.append("\n================ FATURAMENTO ================\n");
        sb.append(String.format("Total orçado (todos orçamentos): R$ %.2f%n", sistema.faturamentoTotal()));

        area.setText(sb.toString());
        area.setCaretPosition(0);
    }
}
