package apresentacao;

import dados.atendimento.Garantia;
import dados.atendimento.OrdemServico;
import dados.catalogo.Peca;
import dados.catalogo.Servico;
import dados.cliente.Cliente;
import dados.cliente.Mecanico;
import dados.cliente.Veiculo;
import dados.enums.Especialidade;
import dados.enums.StatusOS;
import dados.enums.TipoCliente;
import dados.estoque.Fornecedor;
import dados.estoque.PedidoPeca;
import dados.financeiro.Orcamento;
import dados.financeiro.Pagamento;
import negocio.Sistema;

import javax.swing.*;
import java.util.Calendar;
import java.util.Date;

public class OficinaApp {

    public static void main(String[] args) {
        Estilo.aplicarTema();

        Sistema sistema = new Sistema();
        if (sistema.listarClientes().isEmpty()) popularExemplo(sistema);

        SwingUtilities.invokeLater(() -> new JanelaPrincipal(sistema).setVisible(true));
    }

    private static void popularExemplo(Sistema sistema) {
        try {

            Cliente joao = new Cliente("João Silva", "123.456.789-00",
                    TipoCliente.FISICA, "Rua das Flores, 10", "joao@email.com");
            joao.adicionarTelefone("(47) 99999-1111");
            joao.adicionarTelefone("(47) 98888-2222");
            sistema.cadastrarCliente(joao);

            Cliente maria = new Cliente("Maria Oliveira", "321.654.987-11",
                    TipoCliente.FISICA, "Rua Marabá, 320", "maria@email.com");
            maria.adicionarTelefone("(47) 97777-3333");
            sistema.cadastrarCliente(maria);

            Cliente transportes = new Cliente("Transportes Veloz Ltda", "12.345.678/0001-99",
                    TipoCliente.JURIDICA, "Av. Industrial, 500", "contato@veloz.com");
            transportes.adicionarTelefone("(47) 3333-4444");
            sistema.cadastrarCliente(transportes);

            Cliente construtora = new Cliente("Construtora Andrade S.A.", "45.678.901/0001-22",
                    TipoCliente.JURIDICA, "Rod. BR-470, km 12", "frota@andrade.com");
            sistema.cadastrarCliente(construtora);

            Mecanico carlos = new Mecanico("Carlos Oliveira", "987.654.321-00",
                    dataPassada(900), Especialidade.GERAL, 10.0);
            Mecanico ana = new Mecanico("Ana Souza", "111.222.333-44",
                    dataPassada(600), Especialidade.ELETRICA, 12.0);
            Mecanico pedro = new Mecanico("Pedro Lima", "222.333.444-55",
                    dataPassada(400), Especialidade.FUNILARIA, 8.0);
            Mecanico julia = new Mecanico("Júlia Mendes", "333.444.555-66",
                    dataPassada(200), Especialidade.PINTURA, 9.0);
            sistema.cadastrarMecanico(carlos);
            sistema.cadastrarMecanico(ana);
            sistema.cadastrarMecanico(pedro);
            sistema.cadastrarMecanico(julia);

            Veiculo gol = new Veiculo("ABC-1234", "Volkswagen", "Gol", 2018,
                    "Prata", "9BWZZZ377VT004251", 85000, joao);
            gol.setObservacoes("Vidro traseiro com trinca, não precisa trocar");
            Veiculo civic = new Veiculo("DEF-5678", "Honda", "Civic", 2020,
                    "Preto", "9HGFE2F59LA012345", 42000, joao);
            Veiculo onix = new Veiculo("GHI-2468", "Chevrolet", "Onix", 2021,
                    "Branco", "9BGKS48U0MG112233", 30000, maria);
            Veiculo atego = new Veiculo("XYZ-9999", "Mercedes", "Atego", 2020,
                    "Branco", "9BM384074LB123456", 210000, transportes);
            Veiculo hilux = new Veiculo("JKL-1357", "Toyota", "Hilux", 2019,
                    "Cinza", "8AJKB3CD7K1567890", 120000, construtora);
            Veiculo strada = new Veiculo("MNO-3690", "Fiat", "Strada", 2022,
                    "Vermelho", "9BD578742N7654321", 18000, construtora);
            sistema.cadastrarVeiculo(gol);
            sistema.cadastrarVeiculo(civic);
            sistema.cadastrarVeiculo(onix);
            sistema.cadastrarVeiculo(atego);
            sistema.cadastrarVeiculo(hilux);
            sistema.cadastrarVeiculo(strada);

            Servico trocaOleo = new Servico("SV001", "Troca de Óleo", "Manutenção", 30, 80.0, 90);
            Servico alinhamento = new Servico("SV002", "Alinhamento e Balanceamento", "Pneus", 60, 120.0, 30);
            Servico revisaoFreios = new Servico("SV003", "Revisão de Freios", "Segurança", 90, 200.0, 180);
            Servico revisaoCompleta = new Servico("SV004", "Revisão Completa", "Manutenção", 180, 450.0, 90);
            Servico funilaria = new Servico("SV005", "Reparo de Lataria", "Funilaria", 240, 600.0, 120);
            Servico pintura = new Servico("SV006", "Pintura de Para-choque", "Pintura", 300, 500.0, 120);
            for (Servico s : new Servico[]{trocaOleo, alinhamento, revisaoFreios, revisaoCompleta, funilaria, pintura})
                sistema.cadastrarServico(s);

            Fornecedor autopecas = new Fornecedor("98.765.432/0001-11", "AutoPeças Brasil",
                    "(47) 3322-1100", "vendas@autopecas.com", "Rua do Comércio, 200", "30 dias");
            Fornecedor distSul = new Fornecedor("55.444.333/0001-77", "Distribuidora Sul",
                    "(48) 3232-9090", "pedidos@distsul.com", "Av. das Indústrias, 1500", "À vista / 15 dias");
            sistema.cadastrarFornecedor(autopecas);
            sistema.cadastrarFornecedor(distSul);

            Peca filtroOleo = new Peca("PC001", "Filtro de Óleo", "Bosch", "FOB-1234",
                    "VW Gol/Polo", 10, 3, 12.0, 25.0, 90);
            Peca oleoMotor = new Peca("PC002", "Óleo Motor 5W30 1L", "Castrol", "CM-5W30",
                    "Universal", 50, 10, 18.0, 35.0, 90);
            Peca pastilha = new Peca("PC003", "Pastilha de Freio Dianteira", "Fras-le", "FL-4882",
                    "VW Gol 2015-2022", 2, 4, 45.0, 90.0, 180);
            Peca disco = new Peca("PC004", "Disco de Freio", "TRW", "TRW-9981",
                    "Honda Civic", 8, 2, 90.0, 160.0, 180);
            Peca pneu = new Peca("PC005", "Pneu Aro 15", "Pirelli", "PIR-P400",
                    "Universal Aro 15", 16, 4, 220.0, 380.0, 365);
            Peca vela = new Peca("PC006", "Vela de Ignição", "NGK", "NGK-BKR6E",
                    "Universal", 1, 3, 8.0, 20.0, 60);
            for (Peca p : new Peca[]{filtroOleo, oleoMotor, pastilha, disco, pneu, vela})
                sistema.cadastrarPeca(p);

            PedidoPeca pedidoPastilha = sistema.realizarPedidoPeca(pastilha, autopecas, dataFutura(7), 450.0);
            sistema.registrarEntradaEstoque(pastilha, 10, 45.0, autopecas, pedidoPastilha);

            sistema.realizarPedidoPeca(pneu, distSul, dataFutura(10), 880.0);

            sistema.registrarSaidaEstoque(oleoMotor, 2, 35.0);

            OrdemServico os1 = sistema.abrirOrdemServico(gol, 85000,
                    "Óleo vencido e filtro sujo", carlos, dataFutura(1));
            sistema.adicionarServicoOS(os1, trocaOleo, 1, 80.0, carlos);
            sistema.adicionarPecaOS(os1, filtroOleo, 1);
            sistema.adicionarPecaOS(os1, oleoMotor, 4);
            Orcamento orc1 = sistema.gerarOrcamento(os1, 10.0);
            Pagamento pag1 = sistema.registrarPagamento(orc1, "Cartão de Crédito", 3, dataFutura(30));
            pag1.registrarRecebimento(1);
            os1.setStatus(StatusOS.ENTREGUE);

            OrdemServico os2 = sistema.abrirOrdemServico(civic, 42000,
                    "Barulho ao frear", ana, dataFutura(2));
            sistema.adicionarServicoOS(os2, revisaoFreios, 1, 200.0, ana);
            sistema.adicionarPecaOS(os2, pastilha, 2);
            sistema.adicionarPecaOS(os2, disco, 2);
            Orcamento orc2 = sistema.gerarOrcamento(os2, 0.0);
            Pagamento pag2 = sistema.registrarPagamento(orc2, "PIX", 1, dataFutura(1));
            pag2.registrarRecebimento(1);
            os2.setStatus(StatusOS.ENTREGUE);

            OrdemServico os3 = sistema.abrirOrdemServico(onix, 30000,
                    "Revisão preventiva e troca de pneus", carlos, dataFutura(3));
            sistema.adicionarServicoOS(os3, revisaoCompleta, 1, 450.0, carlos);
            sistema.adicionarServicoOS(os3, alinhamento, 1, 120.0, carlos);
            sistema.adicionarPecaOS(os3, pneu, 4);

            OrdemServico os4 = sistema.abrirOrdemServico(atego, 210000,
                    "Troca de pastilhas e discos (aguardando peças do fornecedor)", ana, dataFutura(5));
            sistema.adicionarServicoOS(os4, revisaoFreios, 1, 250.0, ana);
            os4.setStatus(StatusOS.AGUARDANDO_PECAS);

            OrdemServico os5 = sistema.abrirOrdemServico(hilux, 120000,
                    "Reparo de lataria e pintura do para-choque", pedro, dataFutura(8));
            sistema.adicionarServicoOS(os5, funilaria, 1, 600.0, pedro);
            sistema.adicionarServicoOS(os5, pintura, 1, 500.0, julia);
            Orcamento orc5 = sistema.gerarOrcamento(os5, 50.0);
            sistema.registrarPagamento(orc5, "Boleto", 2, dataPassada(20));

            OrdemServico os6 = sistema.abrirOrdemServico(strada, 18000,
                    "Alinhamento e balanceamento", carlos, dataFutura(2));
            sistema.adicionarServicoOS(os6, alinhamento, 1, 120.0, carlos);
            os6.setStatus(StatusOS.AGUARDANDO_APROVACAO);

            sistema.registrarGarantia(new Garantia(os1, trocaOleo, null,
                    dataFutura(trocaOleo.getGarantiaDias())));
            sistema.registrarGarantia(new Garantia(os2, null, "Pastilha de Freio Dianteira",
                    dataFutura(pastilha.getGarantiaDias())));
            sistema.registrarGarantia(new Garantia(os2, revisaoFreios, null,
                    dataPassada(10)));
        } catch (RuntimeException e) {
            System.err.println("Falha ao popular dados de exemplo: " + e.getMessage());
        }
    }

    private static Date dataFutura(int dias) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, dias);
        return cal.getTime();
    }

    private static Date dataPassada(int dias) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -dias);
        return cal.getTime();
    }
}
