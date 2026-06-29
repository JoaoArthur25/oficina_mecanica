package persistencia;

import dados.cliente.Mecanico;
import dados.enums.Especialidade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MecanicoDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Mecanico m) {
        String sql = "INSERT INTO mecanico(cpf,nome,data_admissao,especialidade,comissao_pct) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getCpf());
            ps.setString(2, m.getNome());
            ConexaoBD.setData(ps, 3, m.getDataAdmissao());
            ps.setString(4, m.getEspecialidade() == null ? null : m.getEspecialidade().name());
            ps.setDouble(5, m.getComissaoPct());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir mecânico.", e);
        }
    }

    public List<Mecanico> listar() {
        List<Mecanico> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT cpf,nome,data_admissao,especialidade,comissao_pct FROM mecanico")) {
            while (rs.next()) {
                String esp = rs.getString("especialidade");
                Mecanico m = new Mecanico(rs.getString("nome"), rs.getString("cpf"),
                        ConexaoBD.getData(rs, "data_admissao"),
                        esp == null ? null : Especialidade.valueOf(esp),
                        rs.getDouble("comissao_pct"));
                lista.add(m);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar mecânicos.", e);
        }
        return lista;
    }
}
