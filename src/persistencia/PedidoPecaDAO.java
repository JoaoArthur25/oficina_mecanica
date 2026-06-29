package persistencia;

import dados.catalogo.Peca;
import dados.enums.StatusPedido;
import dados.estoque.Fornecedor;
import dados.estoque.PedidoPeca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PedidoPecaDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(PedidoPeca p) {
        String sql = "INSERT INTO pedido_peca(peca_codigo,fornecedor_cnpj,data_pedido," +
                "previsao_entrega,status,valor) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getPeca().getCodigo());
            ps.setString(2, p.getFornecedor().getCnpj());
            ConexaoBD.setData(ps, 3, p.getDataPedido());
            ConexaoBD.setData(ps, 4, p.getPrevisaoEntrega());
            ps.setString(5, p.getStatus().name());
            ps.setDouble(6, p.getValor());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir pedido de peça.", e);
        }
    }

    public void atualizar(PedidoPeca p) {
        String sql = "UPDATE pedido_peca SET previsao_entrega=?,status=?,valor=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ConexaoBD.setData(ps, 1, p.getPrevisaoEntrega());
            ps.setString(2, p.getStatus().name());
            ps.setDouble(3, p.getValor());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar pedido de peça.", e);
        }
    }

    public List<PedidoPeca> listar(Map<String, Peca> pecas, Map<String, Fornecedor> fornecedores) {
        List<PedidoPeca> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM pedido_peca ORDER BY id")) {
            while (rs.next()) {
                PedidoPeca p = new PedidoPeca(pecas.get(rs.getString("peca_codigo")),
                        fornecedores.get(rs.getString("fornecedor_cnpj")),
                        ConexaoBD.getData(rs, "previsao_entrega"), rs.getDouble("valor"));
                p.setId(rs.getInt("id"));
                p.setDataPedido(ConexaoBD.getData(rs, "data_pedido"));
                p.setStatus(StatusPedido.valueOf(rs.getString("status")));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pedidos de peça.", e);
        }
        return lista;
    }
}
