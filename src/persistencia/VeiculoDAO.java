package persistencia;

import dados.cliente.Cliente;
import dados.cliente.Veiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VeiculoDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Veiculo v) {
        String sql = "INSERT INTO veiculo(placa,marca,modelo,ano_fabricacao,cor,chassi," +
                "quilometragem,observacoes,proprietario) VALUES(?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnoFabricacao());
            ps.setString(5, v.getCor());
            ps.setString(6, v.getChassi());
            ps.setInt(7, v.getQuilometragem());
            ps.setString(8, v.getObservacoes());
            ps.setString(9, v.getProprietario().getCpfCnpj());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir veículo.", e);
        }
    }

    public List<Veiculo> listar(Map<String, Cliente> clientes) {
        List<Veiculo> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM veiculo")) {
            while (rs.next()) {
                Cliente dono = clientes.get(rs.getString("proprietario"));
                Veiculo v = new Veiculo(rs.getString("placa"), rs.getString("marca"),
                        rs.getString("modelo"), rs.getInt("ano_fabricacao"), rs.getString("cor"),
                        rs.getString("chassi"), rs.getInt("quilometragem"), dono);
                v.setObservacoes(rs.getString("observacoes"));
                lista.add(v);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar veículos.", e);
        }
        return lista;
    }
}
