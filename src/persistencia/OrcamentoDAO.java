package persistencia;

import dados.atendimento.OrdemServico;
import dados.financeiro.Orcamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrcamentoDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Orcamento o) {
        String sql = "INSERT INTO orcamento(os_numero,subtotal_pecas,subtotal_mao_obra,desconto," +
                "total,data) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getOs().getNumero());
            ps.setDouble(2, o.getSubtotalPecas());
            ps.setDouble(3, o.getSubtotalMaoObra());
            ps.setDouble(4, o.getDesconto());
            ps.setDouble(5, o.getTotal());
            ConexaoBD.setData(ps, 6, o.getData());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) o.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir orçamento.", e);
        }
    }

    public List<Orcamento> listar(Map<Integer, OrdemServico> ordens) {
        List<Orcamento> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM orcamento ORDER BY id")) {
            while (rs.next()) {
                Orcamento o = new Orcamento(ordens.get(rs.getInt("os_numero")),
                        rs.getDouble("subtotal_pecas"), rs.getDouble("subtotal_mao_obra"),
                        rs.getDouble("desconto"));
                o.setId(rs.getInt("id"));
                o.setData(ConexaoBD.getData(rs, "data"));
                lista.add(o);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar orçamentos.", e);
        }
        return lista;
    }
}
