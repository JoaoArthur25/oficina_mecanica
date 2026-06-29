package persistencia;

import dados.catalogo.Peca;
import dados.enums.TipoMovimento;
import dados.estoque.Fornecedor;
import dados.estoque.MovimentoEstoque;
import dados.estoque.PedidoPeca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MovimentoEstoqueDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(MovimentoEstoque m) {
        String sql = "INSERT INTO movimento_estoque(peca_codigo,tipo,quantidade,data_hora," +
                "valor_unitario,fornecedor_cnpj,pedido_id) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getPeca().getCodigo());
            ps.setString(2, m.getTipo().name());
            ps.setInt(3, m.getQuantidade());
            ConexaoBD.setData(ps, 4, m.getDataHora());
            ps.setDouble(5, m.getValorUnitario());
            ps.setString(6, m.getFornecedor() == null ? null : m.getFornecedor().getCnpj());
            if (m.getPedido() == null) ps.setNull(7, java.sql.Types.INTEGER);
            else ps.setInt(7, m.getPedido().getId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir movimento de estoque.", e);
        }
    }

    public List<MovimentoEstoque> listar(Map<String, Peca> pecas, Map<String, Fornecedor> fornecedores,
                                         Map<Integer, PedidoPeca> pedidos) {
        List<MovimentoEstoque> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM movimento_estoque ORDER BY id")) {
            while (rs.next()) {
                int pedidoId = rs.getInt("pedido_id");
                PedidoPeca pedido = rs.wasNull() ? null : pedidos.get(pedidoId);
                MovimentoEstoque m = new MovimentoEstoque(pecas.get(rs.getString("peca_codigo")),
                        TipoMovimento.valueOf(rs.getString("tipo")), rs.getInt("quantidade"),
                        rs.getDouble("valor_unitario"),
                        fornecedores.get(rs.getString("fornecedor_cnpj")), pedido);
                m.setId(rs.getInt("id"));
                m.setDataHora(ConexaoBD.getData(rs, "data_hora"));
                lista.add(m);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar movimentos de estoque.", e);
        }
        return lista;
    }
}
