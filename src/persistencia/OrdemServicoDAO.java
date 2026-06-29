package persistencia;

import dados.atendimento.ItemPeca;
import dados.atendimento.ItemServico;
import dados.atendimento.OrdemServico;
import dados.catalogo.Peca;
import dados.catalogo.Servico;
import dados.cliente.Mecanico;
import dados.cliente.Veiculo;
import dados.enums.StatusOS;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrdemServicoDAO {

    private final Connection con = ConexaoBD.get();

    public void inserir(OrdemServico os) {
        String sql = "INSERT INTO ordem_servico(numero,entrada,saida,veiculo,km_entrada," +
                "problema,mecanico,status,previsao_conclusao) VALUES(?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, os.getNumero());
            ConexaoBD.setData(ps, 2, os.getEntrada());
            ConexaoBD.setData(ps, 3, os.getSaida());
            ps.setString(4, os.getVeiculo().getPlaca());
            ps.setInt(5, os.getKmEntrada());
            ps.setString(6, os.getProblema());
            ps.setString(7, os.getMecanico() == null ? null : os.getMecanico().getCpf());
            ps.setString(8, os.getStatus().name());
            ConexaoBD.setData(ps, 9, os.getPrevisaoConclusao());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir ordem de serviço.", e);
        }
    }

    public void atualizar(OrdemServico os) {
        String sql = "UPDATE ordem_servico SET saida=?,status=?,previsao_conclusao=?,problema=? WHERE numero=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ConexaoBD.setData(ps, 1, os.getSaida());
            ps.setString(2, os.getStatus().name());
            ConexaoBD.setData(ps, 3, os.getPrevisaoConclusao());
            ps.setString(4, os.getProblema());
            ps.setInt(5, os.getNumero());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar ordem de serviço.", e);
        }
    }

    public void inserirItemServico(OrdemServico os, ItemServico item) {
        String sql = "INSERT INTO item_servico(os_numero,servico_codigo,quantidade,valor_cobrado," +
                "mecanico_executor) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, os.getNumero());
            ps.setString(2, item.getServico().getCodigo());
            ps.setInt(3, item.getQuantidade());
            ps.setDouble(4, item.getValorCobrado());
            ps.setString(5, item.getMecanicoExecutor() == null ? null : item.getMecanicoExecutor().getCpf());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) item.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir item de serviço.", e);
        }
    }

    public void inserirItemPeca(OrdemServico os, ItemPeca item) {
        String sql = "INSERT INTO item_peca(os_numero,peca_codigo,quantidade,valor_unitario) VALUES(?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, os.getNumero());
            ps.setString(2, item.getPeca().getCodigo());
            ps.setInt(3, item.getQuantidade());
            ps.setDouble(4, item.getValorUnitario());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) item.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir item de peça.", e);
        }
    }

    public List<OrdemServico> listar(Map<String, Veiculo> veiculos, Map<String, Mecanico> mecanicos,
                                     Map<String, Servico> servicos, Map<String, Peca> pecas) {
        List<OrdemServico> lista = new ArrayList<>();
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ordem_servico ORDER BY numero")) {
            while (rs.next()) {
                OrdemServico os = new OrdemServico(rs.getInt("numero"),
                        veiculos.get(rs.getString("veiculo")), rs.getInt("km_entrada"),
                        rs.getString("problema"), mecanicos.get(rs.getString("mecanico")),
                        ConexaoBD.getData(rs, "previsao_conclusao"));
                os.setEntrada(ConexaoBD.getData(rs, "entrada"));
                os.setSaida(ConexaoBD.getData(rs, "saida"));
                os.setStatus(StatusOS.valueOf(rs.getString("status")));
                carregarItensServico(os, servicos, mecanicos);
                carregarItensPeca(os, pecas);
                lista.add(os);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar ordens de serviço.", e);
        }
        return lista;
    }

    private void carregarItensServico(OrdemServico os, Map<String, Servico> servicos,
                                      Map<String, Mecanico> mecanicos) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM item_servico WHERE os_numero=? ORDER BY id")) {
            ps.setInt(1, os.getNumero());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemServico item = new ItemServico(servicos.get(rs.getString("servico_codigo")),
                            rs.getInt("quantidade"), rs.getDouble("valor_cobrado"),
                            mecanicos.get(rs.getString("mecanico_executor")));
                    item.setId(rs.getInt("id"));
                    os.adicionarItemServico(item);
                }
            }
        }
    }

    private void carregarItensPeca(OrdemServico os, Map<String, Peca> pecas) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM item_peca WHERE os_numero=? ORDER BY id")) {
            ps.setInt(1, os.getNumero());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemPeca item = new ItemPeca(pecas.get(rs.getString("peca_codigo")),
                            rs.getInt("quantidade"), rs.getDouble("valor_unitario"));
                    item.setId(rs.getInt("id"));
                    os.adicionarItemPeca(item);
                }
            }
        }
    }
}
