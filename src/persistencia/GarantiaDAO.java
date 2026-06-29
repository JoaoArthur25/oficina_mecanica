package persistencia;

import dados.atendimento.Garantia;
import dados.atendimento.OrdemServico;
import dados.catalogo.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GarantiaDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Garantia g) {
        String sql = "INSERT INTO garantia(os_numero,servico_codigo,descricao_peca,prazo_final,sem_custo) " +
                "VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, g.getOs().getNumero());
            ps.setString(2, g.getServico() == null ? null : g.getServico().getCodigo());
            ps.setString(3, g.getDescricaoPeca());
            ConexaoBD.setData(ps, 4, g.getPrazoFinal());
            ps.setInt(5, g.isSemCusto() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) g.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir garantia.", e);
        }
    }

    public List<Garantia> listar(Map<Integer, OrdemServico> ordens, Map<String, Servico> servicos) {
        List<Garantia> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM garantia ORDER BY id")) {
            while (rs.next()) {
                String codServico = rs.getString("servico_codigo");
                Garantia g = new Garantia(ordens.get(rs.getInt("os_numero")),
                        codServico == null ? null : servicos.get(codServico),
                        rs.getString("descricao_peca"), ConexaoBD.getData(rs, "prazo_final"));
                g.setId(rs.getInt("id"));
                g.setSemCusto(rs.getInt("sem_custo") == 1);
                lista.add(g);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar garantias.", e);
        }
        return lista;
    }
}
