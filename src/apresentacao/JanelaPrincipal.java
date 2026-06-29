package apresentacao;

import negocio.Sistema;

import javax.swing.*;
import java.awt.*;

public class JanelaPrincipal extends JFrame {

    private final PainelBase[] paineis;

    public JanelaPrincipal(Sistema sistema) {
        super("Sistema de Controle de Oficina Mecânica");

        paineis = new PainelBase[]{
                new PainelClientes(sistema),
                new PainelVeiculos(sistema),
                new PainelMecanicos(sistema),
                new PainelServicos(sistema),
                new PainelPecas(sistema),
                new PainelFornecedores(sistema),
                new PainelPedidos(sistema),
                new PainelOrdensServico(sistema),
                new PainelFinanceiro(sistema),
                new PainelGarantias(sistema),
                new PainelRelatorios(sistema)
        };
        String[] titulos = {
                "Clientes", "Veículos", "Mecânicos", "Serviços", "Peças & Estoque",
                "Fornecedores", "Pedidos", "Ordens de Serviço", "Financeiro", "Garantias", "Relatórios"
        };

        JTabbedPane abas = new JTabbedPane();
        abas.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        abas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        for (int i = 0; i < paineis.length; i++) abas.addTab("  " + titulos[i] + "  ", paineis[i]);

        abas.addChangeListener(e -> {
            int idx = abas.getSelectedIndex();
            if (idx >= 0) paineis[idx].atualizar();
        });

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBackground(Estilo.FUNDO);
        conteudo.add(Estilo.cabecalho("Oficina Mecânica",
                "Sistema de Controle de Ordens de Serviço, Estoque e Atendimento"), BorderLayout.NORTH);
        conteudo.add(abas, BorderLayout.CENTER);

        setContentPane(conteudo);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 700);
        setMinimumSize(new Dimension(860, 580));
        setLocationRelativeTo(null);

        Estilo.estilizarComponentes(abas);
        paineis[0].atualizar();
    }
}
