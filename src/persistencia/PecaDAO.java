package persistencia;

import dados.catalogo.Peca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PecaDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Peca p) {
        String sql = "INSERT INTO peca(codigo,descricao,fabricante,codigo_fabricante,compatibilidade," +
                "estoque_atual,estoque_minimo,preco_custo,preco_venda,garantia_dias) VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, p);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir peça.", e);
        }
    }

    public void atualizar(Peca p) {
        String sql = "UPDATE peca SET descricao=?,fabricante=?,codigo_fabricante=?,compatibilidade=?," +
                "estoque_atual=?,estoque_minimo=?,preco_custo=?,preco_venda=?,garantia_dias=? WHERE codigo=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getDescricao());
            ps.setString(2, p.getFabricante());
            ps.setString(3, p.getCodigoFabricante());
            ps.setString(4, p.getCompatibilidade());
            ps.setInt(5, p.getEstoqueAtual());
            ps.setInt(6, p.getEstoqueMinimo());
            ps.setDouble(7, p.getPrecoCusto());
            ps.setDouble(8, p.getPrecoVenda());
            ps.setInt(9, p.getGarantiaDias());
            ps.setString(10, p.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar peça.", e);
        }
    }

    private void preencher(PreparedStatement ps, Peca p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getDescricao());
        ps.setString(3, p.getFabricante());
        ps.setString(4, p.getCodigoFabricante());
        ps.setString(5, p.getCompatibilidade());
        ps.setInt(6, p.getEstoqueAtual());
        ps.setInt(7, p.getEstoqueMinimo());
        ps.setDouble(8, p.getPrecoCusto());
        ps.setDouble(9, p.getPrecoVenda());
        ps.setInt(10, p.getGarantiaDias());
    }

    public List<Peca> listar() {
        List<Peca> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM peca")) {
            while (rs.next()) {
                lista.add(new Peca(rs.getString("codigo"), rs.getString("descricao"),
                        rs.getString("fabricante"), rs.getString("codigo_fabricante"),
                        rs.getString("compatibilidade"), rs.getInt("estoque_atual"),
                        rs.getInt("estoque_minimo"), rs.getDouble("preco_custo"),
                        rs.getDouble("preco_venda"), rs.getInt("garantia_dias")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar peças.", e);
        }
        return lista;
    }
}
