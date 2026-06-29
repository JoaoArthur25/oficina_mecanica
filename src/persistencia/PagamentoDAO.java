package persistencia;

import dados.financeiro.Orcamento;
import dados.financeiro.Pagamento;
import dados.financeiro.Parcela;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class PagamentoDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(Pagamento p) {
        String sql = "INSERT INTO pagamento(orcamento_id,forma_pagamento,num_parcelas,valor_parcela) " +
                "VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getOrcamento().getId());
            ps.setString(2, p.getFormaPagamento());
            ps.setInt(3, p.getNumParcelas());
            ps.setDouble(4, p.getValorParcela());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
            for (Parcela parcela : p.getParcelas()) inserirParcela(p, parcela);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir pagamento.", e);
        }
    }

    private void inserirParcela(Pagamento p, Parcela parcela) throws SQLException {
        String sql = "INSERT INTO parcela(pagamento_id,numero,valor,vencimento,data_recebimento,status) " +
                "VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getId());
            ps.setInt(2, parcela.getNumero());
            ps.setDouble(3, parcela.getValor());
            ConexaoBD.setData(ps, 4, parcela.getVencimento());
            ConexaoBD.setData(ps, 5, parcela.getDataRecebimento());
            ps.setString(6, parcela.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) parcela.setId(rs.getInt(1));
            }
        }
    }

    public void atualizarParcela(Parcela parcela) {
        String sql = "UPDATE parcela SET data_recebimento=?,status=? WHERE id=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ConexaoBD.setData(ps, 1, parcela.getDataRecebimento());
            ps.setString(2, parcela.getStatus());
            ps.setInt(3, parcela.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar parcela.", e);
        }
    }

    public List<Pagamento> listar(Map<Integer, Orcamento> orcamentos) {
        List<Pagamento> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM pagamento ORDER BY id")) {
            while (rs.next()) {
                Orcamento orc = orcamentos.get(rs.getInt("orcamento_id"));
                Pagamento p = new Pagamento(orc, rs.getString("forma_pagamento"),
                        rs.getInt("num_parcelas"), new Date());
                p.setId(rs.getInt("id"));
                p.setParcelas(carregarParcelas(p.getId()));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pagamentos.", e);
        }
        return lista;
    }

    private List<Parcela> carregarParcelas(int pagamentoId) throws SQLException {
        List<Parcela> parcelas = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM parcela WHERE pagamento_id=? ORDER BY numero")) {
            ps.setInt(1, pagamentoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Parcela parcela = new Parcela(rs.getInt("numero"), rs.getDouble("valor"),
                            ConexaoBD.getData(rs, "vencimento"));
                    parcela.setId(rs.getInt("id"));
                    parcela.setStatus(rs.getString("status"));
                    parcela.setDataRecebimento(ConexaoBD.getData(rs, "data_recebimento"));
                    parcelas.add(parcela);
                }
            }
        }
        return parcelas;
    }
}
