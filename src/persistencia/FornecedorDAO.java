package persistencia;

import dados.estoque.Fornecedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FornecedorDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Fornecedor f) {
        String sql = "INSERT INTO fornecedor(cnpj,razao_social,telefone,email,endereco," +
                "condicoes_pagamento) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, f.getCnpj());
            ps.setString(2, f.getRazaoSocial());
            ps.setString(3, f.getTelefone());
            ps.setString(4, f.getEmail());
            ps.setString(5, f.getEndereco());
            ps.setString(6, f.getCondicoesPagamento());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir fornecedor.", e);
        }
    }

    public List<Fornecedor> listar() {
        List<Fornecedor> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM fornecedor")) {
            while (rs.next()) {
                lista.add(new Fornecedor(rs.getString("cnpj"), rs.getString("razao_social"),
                        rs.getString("telefone"), rs.getString("email"),
                        rs.getString("endereco"), rs.getString("condicoes_pagamento")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar fornecedores.", e);
        }
        return lista;
    }
}
