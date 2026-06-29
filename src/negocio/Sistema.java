package negocio;

import dados.atendimento.*;
import dados.catalogo.*;
import dados.cliente.*;
import dados.enums.*;
import dados.estoque.*;
import dados.financeiro.*;
import persistencia.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Sistema {

    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Mecanico> mecanicos = new ArrayList<>();
    private final List<Servico> servicos = new ArrayList<>();
    private final List<Peca> pecas = new ArrayList<>();
    private final List<OrdemServico> ordensServico = new ArrayList<>();
    private final List<Fornecedor> fornecedores = new ArrayList<>();
    private final List<PedidoPeca> pedidos = new ArrayList<>();
    private final List<MovimentoEstoque> movimentos = new ArrayList<>();
    private final List<Orcamento> orcamentos = new ArrayList<>();
    private final List<Pagamento> pagamentos = new ArrayList<>();
    private final List<Garantia> garantias = new ArrayList<>();

    private final ClienteDAO clienteDAO;
    private final VeiculoDAO veiculoDAO;
    private final MecanicoDAO mecanicoDAO;
    private final ServicoDAO servicoDAO;
    private final PecaDAO pecaDAO;
    private final FornecedorDAO fornecedorDAO;
    private final OrdemServicoDAO ordemServicoDAO;
    private final PedidoPecaDAO pedidoPecaDAO;
    private final MovimentoEstoqueDAO movimentoEstoqueDAO;
    private final OrcamentoDAO orcamentoDAO;
    private final PagamentoDAO pagamentoDAO;
    private final GarantiaDAO garantiaDAO;

    private int proximoNumeroOS = 1;

    public Sistema() {
        ConexaoBD.inicializar();
        clienteDAO = new ClienteDAO();
        veiculoDAO = new VeiculoDAO();
        mecanicoDAO = new MecanicoDAO();
        servicoDAO = new ServicoDAO();
        pecaDAO = new PecaDAO();
        fornecedorDAO = new FornecedorDAO();
        ordemServicoDAO = new OrdemServicoDAO();
        pedidoPecaDAO = new PedidoPecaDAO();
        movimentoEstoqueDAO = new MovimentoEstoqueDAO();
        orcamentoDAO = new OrcamentoDAO();
        pagamentoDAO = new PagamentoDAO();
        garantiaDAO = new GarantiaDAO();
        carregarTudo();
    }

    // ===================================================================
    //  CARGA INICIAL (banco -> memória, reconstruindo o grafo de objetos)
    // ===================================================================

    private void carregarTudo() {
        clientes.addAll(clienteDAO.listar());
        mecanicos.addAll(mecanicoDAO.listar());
        servicos.addAll(servicoDAO.listar());
        pecas.addAll(pecaDAO.listar());
        fornecedores.addAll(fornecedorDAO.listar());

        Map<String, Cliente> mapCliente = indexar(clientes, Cliente::getCpfCnpj);
        Map<String, Mecanico> mapMecanico = indexar(mecanicos, Mecanico::getCpf);
        Map<String, Servico> mapServico = indexar(servicos, Servico::getCodigo);
        Map<String, Peca> mapPeca = indexar(pecas, Peca::getCodigo);
        Map<String, Fornecedor> mapFornecedor = indexar(fornecedores, Fornecedor::getCnpj);

        veiculos.addAll(veiculoDAO.listar(mapCliente));
        for (Veiculo v : veiculos) v.getProprietario().adicionarVeiculo(v);
        Map<String, Veiculo> mapVeiculo = indexar(veiculos, Veiculo::getPlaca);

        ordensServico.addAll(ordemServicoDAO.listar(mapVeiculo, mapMecanico, mapServico, mapPeca));
        for (OrdemServico os : ordensServico) {
            os.getVeiculo().getProprietario().adicionarOS(os);
            proximoNumeroOS = Math.max(proximoNumeroOS, os.getNumero() + 1);
        }
        Map<Integer, OrdemServico> mapOS = indexarInt(ordensServico, OrdemServico::getNumero);

        pedidos.addAll(pedidoPecaDAO.listar(mapPeca, mapFornecedor));
        Map<Integer, PedidoPeca> mapPedido = indexarInt(pedidos, PedidoPeca::getId);

        movimentos.addAll(movimentoEstoqueDAO.listar(mapPeca, mapFornecedor, mapPedido));

        orcamentos.addAll(orcamentoDAO.listar(mapOS));
        Map<Integer, Orcamento> mapOrcamento = indexarInt(orcamentos, Orcamento::getId);

        pagamentos.addAll(pagamentoDAO.listar(mapOrcamento));
        garantias.addAll(garantiaDAO.listar(mapOS, mapServico));
    }

    private static <T> Map<String, T> indexar(List<T> lista, Function<T, String> chave) {
        Map<String, T> mapa = new HashMap<>();
        for (T item : lista) mapa.put(chave.apply(item), item);
        return mapa;
    }

    private static <T> Map<Integer, T> indexarInt(List<T> lista, Function<T, Integer> chave) {
        Map<Integer, T> mapa = new HashMap<>();
        for (T item : lista) mapa.put(chave.apply(item), item);
        return mapa;
    }

    // ===================================================================
    //  CLIENTES
    // ===================================================================

    public void cadastrarCliente(Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("Cliente inválido.");
        if (cliente.getNome() == null || cliente.getNome().isBlank())
            throw new IllegalArgumentException("Nome do cliente é obrigatório.");
        if (cliente.getCpfCnpj() == null || cliente.getCpfCnpj().isBlank())
            throw new IllegalArgumentException("CPF/CNPJ é obrigatório.");
        if (buscarCliente(cliente.getCpfCnpj()) != null)
            throw new IllegalArgumentException("Já existe cliente com o CPF/CNPJ " + cliente.getCpfCnpj() + ".");
        clienteDAO.inserir(cliente);
        clientes.add(cliente);
    }

    public Cliente buscarCliente(String cpfCnpj) {
        if (cpfCnpj == null) return null;
        return clientes.stream().filter(c -> c.getCpfCnpj().equals(cpfCnpj)).findFirst().orElse(null);
    }

    public List<Cliente> listarClientes() {
        return Collections.unmodifiableList(clientes);
    }

    // ===================================================================
    //  VEÍCULOS
    // ===================================================================

    public void cadastrarVeiculo(Veiculo veiculo) {
        if (veiculo == null) throw new IllegalArgumentException("Veículo inválido.");
        if (veiculo.getProprietario() == null)
            throw new IllegalArgumentException("O veículo precisa de um proprietário.");
        if (veiculo.getPlaca() == null || veiculo.getPlaca().isBlank())
            throw new IllegalArgumentException("Placa é obrigatória.");
        if (buscarVeiculo(veiculo.getPlaca()) != null)
            throw new IllegalArgumentException("Já existe um veículo com a placa " + veiculo.getPlaca() + ".");
        veiculoDAO.inserir(veiculo);
        veiculos.add(veiculo);
        veiculo.getProprietario().adicionarVeiculo(veiculo);
    }

    public Veiculo buscarVeiculo(String placa) {
        if (placa == null) return null;
        return veiculos.stream().filter(v -> v.getPlaca().equalsIgnoreCase(placa)).findFirst().orElse(null);
    }

    public List<Veiculo> listarVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    // ===================================================================
    //  MECÂNICOS
    // ===================================================================

    public void cadastrarMecanico(Mecanico mecanico) {
        if (mecanico == null) throw new IllegalArgumentException("Mecânico inválido.");
        if (mecanico.getNome() == null || mecanico.getNome().isBlank())
            throw new IllegalArgumentException("Nome do mecânico é obrigatório.");
        if (buscarMecanico(mecanico.getCpf()) != null)
            throw new IllegalArgumentException("Já existe um mecânico com o CPF " + mecanico.getCpf() + ".");
        mecanicoDAO.inserir(mecanico);
        mecanicos.add(mecanico);
    }

    public Mecanico buscarMecanico(String cpf) {
        if (cpf == null) return null;
        return mecanicos.stream().filter(m -> m.getCpf() != null && m.getCpf().equals(cpf)).findFirst().orElse(null);
    }

    public List<Mecanico> listarMecanicos() {
        return Collections.unmodifiableList(mecanicos);
    }

    // ===================================================================
    //  SERVIÇOS (catálogo)
    // ===================================================================

    public void cadastrarServico(Servico servico) {
        if (servico == null) throw new IllegalArgumentException("Serviço inválido.");
        if (servico.getDescricao() == null || servico.getDescricao().isBlank())
            throw new IllegalArgumentException("Descrição do serviço é obrigatória.");
        if (buscarServico(servico.getCodigo()) != null)
            throw new IllegalArgumentException("Já existe um serviço com o código " + servico.getCodigo() + ".");
        servicoDAO.inserir(servico);
        servicos.add(servico);
    }

    public Servico buscarServico(String codigo) {
        if (codigo == null) return null;
        return servicos.stream().filter(s -> s.getCodigo().equals(codigo)).findFirst().orElse(null);
    }

    public List<Servico> listarServicos() {
        return Collections.unmodifiableList(servicos);
    }

    // ===================================================================
    //  PEÇAS (catálogo / estoque)
    // ===================================================================

    public void cadastrarPeca(Peca peca) {
        if (peca == null) throw new IllegalArgumentException("Peça inválida.");
        if (peca.getDescricao() == null || peca.getDescricao().isBlank())
            throw new IllegalArgumentException("Descrição da peça é obrigatória.");
        if (buscarPeca(peca.getCodigo()) != null)
            throw new IllegalArgumentException("Já existe uma peça com o código " + peca.getCodigo() + ".");
        pecaDAO.inserir(peca);
        pecas.add(peca);
    }

    public Peca buscarPeca(String codigo) {
        if (codigo == null) return null;
        return pecas.stream().filter(p -> p.getCodigo().equals(codigo)).findFirst().orElse(null);
    }

    public List<Peca> listarPecas() {
        return Collections.unmodifiableList(pecas);
    }

    public List<Peca> listarPecasEstoqueBaixo() {
        return pecas.stream().filter(Peca::estoqueBaixo).collect(Collectors.toList());
    }

    // ===================================================================
    //  FORNECEDORES
    // ===================================================================

    public void cadastrarFornecedor(Fornecedor fornecedor) {
        if (fornecedor == null) throw new IllegalArgumentException("Fornecedor inválido.");
        if (fornecedor.getRazaoSocial() == null || fornecedor.getRazaoSocial().isBlank())
            throw new IllegalArgumentException("Razão social é obrigatória.");
        if (buscarFornecedor(fornecedor.getCnpj()) != null)
            throw new IllegalArgumentException("Já existe um fornecedor com o CNPJ " + fornecedor.getCnpj() + ".");
        fornecedorDAO.inserir(fornecedor);
        fornecedores.add(fornecedor);
    }

    public Fornecedor buscarFornecedor(String cnpj) {
        if (cnpj == null) return null;
        return fornecedores.stream().filter(f -> f.getCnpj().equals(cnpj)).findFirst().orElse(null);
    }

    public List<Fornecedor> listarFornecedores() {
        return Collections.unmodifiableList(fornecedores);
    }

    // ===================================================================
    //  ORDENS DE SERVIÇO
    // ===================================================================

    public OrdemServico abrirOrdemServico(Veiculo veiculo, int kmEntrada,
                                          String problema, Mecanico mecanico,
                                          Date previsaoConclusao) {
        if (veiculo == null) throw new IllegalArgumentException("Selecione o veículo da ordem de serviço.");
        if (mecanico == null) throw new IllegalArgumentException("Selecione o mecânico responsável.");
        if (problema == null || problema.isBlank())
            throw new IllegalArgumentException("Descreva o problema relatado.");
        OrdemServico os = new OrdemServico(proximoNumeroOS++, veiculo,
                kmEntrada, problema, mecanico, previsaoConclusao);
        ordemServicoDAO.inserir(os);
        ordensServico.add(os);
        veiculo.getProprietario().adicionarOS(os);
        return os;
    }

    public void adicionarServicoOS(OrdemServico os, Servico servico,
                                   int quantidade, double valorCobrado, Mecanico executor) {
        if (os == null) throw new IllegalArgumentException("Ordem de serviço inválida.");
        if (servico == null) throw new IllegalArgumentException("Selecione o serviço.");
        if (executor == null) throw new IllegalArgumentException("Selecione o mecânico executor.");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        ItemServico item = new ItemServico(servico, quantidade, valorCobrado, executor);
        os.adicionarItemServico(item);
        ordemServicoDAO.inserirItemServico(os, item);
    }

    public void adicionarPecaOS(OrdemServico os, Peca peca, int quantidade) {
        if (os == null) throw new IllegalArgumentException("Ordem de serviço inválida.");
        if (peca == null) throw new IllegalArgumentException("Selecione a peça.");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        if (!peca.removerEstoque(quantidade))
            throw new IllegalStateException("Estoque insuficiente para '" + peca.getDescricao()
                    + "' (disponível: " + peca.getEstoqueAtual() + ").");
        ItemPeca item = new ItemPeca(peca, quantidade, peca.getPrecoVenda());
        os.adicionarItemPeca(item);
        MovimentoEstoque mov = new MovimentoEstoque(peca, TipoMovimento.SAIDA, quantidade,
                peca.getPrecoVenda(), null, null);
        movimentos.add(mov);
        pecaDAO.atualizar(peca);
        ordemServicoDAO.inserirItemPeca(os, item);
        movimentoEstoqueDAO.inserir(mov);
    }

    public void alterarStatusOS(OrdemServico os, StatusOS status) {
        if (os == null) throw new IllegalArgumentException("Ordem de serviço inválida.");
        os.setStatus(status);
        ordemServicoDAO.atualizar(os);
    }

    public OrdemServico buscarOS(int numero) {
        return ordensServico.stream().filter(os -> os.getNumero() == numero).findFirst().orElse(null);
    }

    public List<OrdemServico> listarOrdens() {
        return Collections.unmodifiableList(ordensServico);
    }

    public List<OrdemServico> listarOSPorStatus(StatusOS status) {
        return ordensServico.stream().filter(os -> os.getStatus() == status).collect(Collectors.toList());
    }

    // ===================================================================
    //  ESTOQUE
    // ===================================================================

    public void registrarEntradaEstoque(Peca peca, int quantidade,
                                         double valorUnitario, Fornecedor fornecedor,
                                         PedidoPeca pedido) {
        if (peca == null) throw new IllegalArgumentException("Selecione a peça.");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        peca.adicionarEstoque(quantidade);
        MovimentoEstoque mov = new MovimentoEstoque(peca, TipoMovimento.ENTRADA,
                quantidade, valorUnitario, fornecedor, pedido);
        movimentos.add(mov);
        if (pedido != null) {
            pedido.registrarEntrega();
            pedidoPecaDAO.atualizar(pedido);
        }
        pecaDAO.atualizar(peca);
        movimentoEstoqueDAO.inserir(mov);
    }

    public void registrarSaidaEstoque(Peca peca, int quantidade, double valorUnitario) {
        if (peca == null) throw new IllegalArgumentException("Selecione a peça.");
        if (quantidade <= 0) throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
        if (!peca.removerEstoque(quantidade))
            throw new IllegalStateException("Estoque insuficiente para '" + peca.getDescricao()
                    + "' (disponível: " + peca.getEstoqueAtual() + ").");
        MovimentoEstoque mov = new MovimentoEstoque(peca, TipoMovimento.SAIDA,
                quantidade, valorUnitario, null, null);
        movimentos.add(mov);
        pecaDAO.atualizar(peca);
        movimentoEstoqueDAO.inserir(mov);
    }

    public List<MovimentoEstoque> listarMovimentos() {
        return Collections.unmodifiableList(movimentos);
    }

    public List<MovimentoEstoque> listarMovimentosPorPeca(Peca peca) {
        if (peca == null) return Collections.emptyList();
        return movimentos.stream()
                .filter(m -> m.getPeca().getCodigo().equals(peca.getCodigo()))
                .collect(Collectors.toList());
    }

    // ===================================================================
    //  PEDIDOS DE PEÇAS
    // ===================================================================

    public PedidoPeca realizarPedidoPeca(Peca peca, Fornecedor fornecedor,
                                         Date previsaoEntrega, double valor) {
        if (peca == null) throw new IllegalArgumentException("Selecione a peça.");
        if (fornecedor == null) throw new IllegalArgumentException("Selecione o fornecedor.");
        PedidoPeca pedido = new PedidoPeca(peca, fornecedor, previsaoEntrega, valor);
        pedidoPecaDAO.inserir(pedido);
        pedidos.add(pedido);
        return pedido;
    }

    public List<PedidoPeca> listarPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    // ===================================================================
    //  FINANCEIRO (orçamentos e pagamentos)
    // ===================================================================

    public Orcamento gerarOrcamento(OrdemServico os, double desconto) {
        if (os == null) throw new IllegalArgumentException("Ordem de serviço inválida.");
        if (os.getItensServico().isEmpty() && os.getItensPeca().isEmpty())
            throw new IllegalStateException("A OS não possui serviços nem peças para orçar.");
        Orcamento orc = os.concluir();
        orc.aplicarDesconto(desconto);
        ordemServicoDAO.atualizar(os);
        orcamentoDAO.inserir(orc);
        orcamentos.add(orc);
        return orc;
    }

    public List<Orcamento> listarOrcamentos() {
        return Collections.unmodifiableList(orcamentos);
    }

    public Pagamento registrarPagamento(Orcamento orcamento, String forma,
                                        int parcelas, Date vencimento) {
        if (orcamento == null) throw new IllegalArgumentException("Selecione o orçamento.");
        if (parcelas <= 0) throw new IllegalArgumentException("Número de parcelas deve ser maior que zero.");
        if (vencimento == null) throw new IllegalArgumentException("Informe a data de vencimento.");
        Pagamento pagamento = new Pagamento(orcamento, forma, parcelas, vencimento);
        pagamentoDAO.inserir(pagamento);
        pagamentos.add(pagamento);
        return pagamento;
    }

    public void receberParcela(Pagamento pagamento, int numeroParcela) {
        if (pagamento == null) throw new IllegalArgumentException("Pagamento inválido.");
        Parcela parcela = pagamento.getParcelas().stream()
                .filter(p -> p.getNumero() == numeroParcela)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Parcela " + numeroParcela + " não encontrada."));
        parcela.registrarRecebimento();
        pagamentoDAO.atualizarParcela(parcela);
    }

    public List<Pagamento> listarPagamentos() {
        return Collections.unmodifiableList(pagamentos);
    }

    // ===================================================================
    //  GARANTIAS
    // ===================================================================

    public Garantia registrarGarantia(Garantia garantia) {
        if (garantia == null) throw new IllegalArgumentException("Garantia inválida.");
        if (garantia.getOs() == null) throw new IllegalArgumentException("Selecione a ordem de serviço.");
        garantiaDAO.inserir(garantia);
        garantias.add(garantia);
        return garantia;
    }

    public List<Garantia> listarGarantias() {
        return Collections.unmodifiableList(garantias);
    }

    // ===================================================================
    //  RELATÓRIOS / CONSULTAS
    // ===================================================================

    public double comissaoTotalMecanico(Mecanico mecanico) {
        if (mecanico == null) return 0.0;
        return ordensServico.stream()
                .flatMap(os -> os.getItensServico().stream())
                .filter(is -> is.getMecanicoExecutor() == mecanico)
                .mapToDouble(ItemServico::calcularComissao)
                .sum();
    }

    public double faturamentoTotal() {
        return orcamentos.stream().mapToDouble(Orcamento::getTotal).sum();
    }
}
