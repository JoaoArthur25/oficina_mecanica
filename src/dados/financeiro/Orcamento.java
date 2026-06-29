package dados.financeiro;

import dados.atendimento.ItemPeca;
import dados.atendimento.ItemServico;
import dados.atendimento.OrdemServico;

import java.util.Date;

public class Orcamento {

    private int id;
    private OrdemServico os;
    private double subtotalPecas;
    private double subtotalMaoObra;
    private double desconto;
    private double total;
    private Date data;

    public Orcamento(OrdemServico os, double subtotalPecas, double subtotalMaoObra, double desconto) {
        this.os = os;
        this.subtotalPecas = subtotalPecas;
        this.subtotalMaoObra = subtotalMaoObra;
        this.desconto = desconto;
        this.data = new Date();
        this.total = subtotalPecas + subtotalMaoObra - desconto;
    }

    public void gerar() {
        this.total = subtotalPecas + subtotalMaoObra - desconto;
    }

    public String detalhar() {
        gerar();
        StringBuilder sb = new StringBuilder();
        sb.append("=== ORCAMENTO OS #").append(os.getNumero()).append(" ===\n");
        sb.append("Veiculo : ").append(os.getVeiculo().getPlaca())
                .append(" | ").append(os.getVeiculo().getMarca())
                .append(' ').append(os.getVeiculo().getModelo()).append('\n');
        sb.append("Cliente : ").append(os.getVeiculo().getProprietario().getNome()).append('\n');
        sb.append("Data    : ").append(data).append('\n');

        sb.append("\n--- Servicos executados ---\n");
        double totalComissoes = 0;
        for (ItemServico is : os.getItensServico()) {
            sb.append(String.format("  %-35s qtd=%-2d  R$ %7.2f  (comissao %s: R$ %.2f)%n",
                    is.getServico().getDescricao(),
                    is.getQuantidade(),
                    is.getSubtotal(),
                    is.getMecanicoExecutor().getNome(),
                    is.calcularComissao()));
            totalComissoes += is.calcularComissao();
        }

        sb.append("\n--- Pecas utilizadas ---\n");
        for (ItemPeca ip : os.getItensPeca()) {
            sb.append(String.format("  %-35s qtd=%-2d  unit=R$ %6.2f  total=R$ %7.2f%n",
                    ip.getPeca().getDescricao(),
                    ip.getQuantidade(),
                    ip.getValorUnitario(),
                    ip.getValorTotal()));
        }

        sb.append('\n');
        sb.append(String.format("Subtotal pecas    : R$ %8.2f%n", subtotalPecas));
        sb.append(String.format("Subtotal mao obra : R$ %8.2f%n", subtotalMaoObra));
        sb.append(String.format("Desconto          : R$ %8.2f%n", desconto));
        sb.append(String.format("TOTAL             : R$ %8.2f%n", total));
        sb.append(String.format("Total comissoes   : R$ %8.2f", totalComissoes));
        return sb.toString();
    }

    public void aplicarDesconto(double desconto) {
        this.desconto = desconto;
        this.total = subtotalPecas + subtotalMaoObra - desconto;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public OrdemServico getOs() { return os; }

    public double getSubtotalPecas() { return subtotalPecas; }
    public void setSubtotalPecas(double subtotalPecas) { this.subtotalPecas = subtotalPecas; }

    public double getSubtotalMaoObra() { return subtotalMaoObra; }
    public void setSubtotalMaoObra(double subtotalMaoObra) { this.subtotalMaoObra = subtotalMaoObra; }

    public double getDesconto() { return desconto; }
    public void setDesconto(double desconto) { this.desconto = desconto; }

    public double getTotal() { return total; }

    public Date getData() { return data; }
    public void setData(Date data) { this.data = data; }

    @Override
    public String toString() {
        return String.format("Orcamento{os=%d, pecas=%.2f, maoObra=%.2f, desconto=%.2f, total=%.2f}",
                os.getNumero(), subtotalPecas, subtotalMaoObra, desconto, total);
    }
}
