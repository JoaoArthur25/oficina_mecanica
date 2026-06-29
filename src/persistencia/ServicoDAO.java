package persistencia;

import dados.catalogo.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Servico s) {
        String sql = "INSERT INTO servico(codigo,descricao,categoria,tempo_medio_min," +
                "valor_mao_obra,garantia_dias) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getDescricao());
            ps.setString(3, s.getCategoria());
            ps.setInt(4, s.getTempoMedioMin());
            ps.setDouble(5, s.getValorMaoObra());
            ps.setInt(6, s.getGarantiaDias());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir serviço.", e);
        }
    }

    public List<Servico> listar() {
        List<Servico> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM servico")) {
            while (rs.next()) {
                lista.add(new Servico(rs.getString("codigo"), rs.getString("descricao"),
                        rs.getString("categoria"), rs.getInt("tempo_medio_min"),
                        rs.getDouble("valor_mao_obra"), rs.getInt("garantia_dias")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar serviços.", e);
        }
        return lista;
    }
}
