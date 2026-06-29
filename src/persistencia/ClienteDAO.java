package persistencia;

import dados.cliente.Cliente;
import dados.enums.TipoCliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Cliente c) {
        String sql = "INSERT INTO cliente(cpf_cnpj,nome,tipo,endereco,email) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCpfCnpj());
            ps.setString(2, c.getNome());
            ps.setString(3, c.getTipo().name());
            ps.setString(4, c.getEndereco());
            ps.setString(5, c.getEmail());
            ps.executeUpdate();
            salvarTelefones(c);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir cliente.", e);
        }
    }

    private void salvarTelefones(Cliente c) throws SQLException {
        try (PreparedStatement del = con.prepareStatement("DELETE FROM cliente_telefone WHERE cpf_cnpj=?")) {
            del.setString(1, c.getCpfCnpj());
            del.executeUpdate();
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO cliente_telefone(cpf_cnpj,telefone) VALUES(?,?)")) {
            for (String tel : c.getTelefones()) {
                ps.setString(1, c.getCpfCnpj());
                ps.setString(2, tel);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT cpf_cnpj,nome,tipo,endereco,email FROM cliente")) {
            while (rs.next()) {
                Cliente c = new Cliente(rs.getString("nome"), rs.getString("cpf_cnpj"),
                        TipoCliente.valueOf(rs.getString("tipo")),
                        rs.getString("endereco"), rs.getString("email"));
                carregarTelefones(c);
                lista.add(c);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes.", e);
        }
        return lista;
    }

    private void carregarTelefones(Cliente c) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT telefone FROM cliente_telefone WHERE cpf_cnpj=?")) {
            ps.setString(1, c.getCpfCnpj());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) c.adicionarTelefone(rs.getString(1));
            }
        }
    }
}
