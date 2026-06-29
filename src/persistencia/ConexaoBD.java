package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Date;

public final class ConexaoBD {

    private static final String URL = "jdbc:sqlite:oficina.db";
    private static Connection conexao;

    private static final String[] DDL = {
            "PRAGMA foreign_keys = ON",

            "CREATE TABLE IF NOT EXISTS cliente (" +
                    "cpf_cnpj TEXT PRIMARY KEY, nome TEXT NOT NULL, tipo TEXT NOT NULL, " +
                    "endereco TEXT, email TEXT)",

            "CREATE TABLE IF NOT EXISTS cliente_telefone (" +
                    "cpf_cnpj TEXT NOT NULL, telefone TEXT NOT NULL, " +
                    "FOREIGN KEY (cpf_cnpj) REFERENCES cliente (cpf_cnpj))",

            "CREATE TABLE IF NOT EXISTS mecanico (" +
                    "cpf TEXT PRIMARY KEY, nome TEXT NOT NULL, data_admissao INTEGER, " +
                    "especialidade TEXT, comissao_pct REAL)",

            "CREATE TABLE IF NOT EXISTS veiculo (" +
                    "placa TEXT PRIMARY KEY, marca TEXT, modelo TEXT, ano_fabricacao INTEGER, " +
                    "cor TEXT, chassi TEXT, quilometragem INTEGER, observacoes TEXT, " +
                    "proprietario TEXT NOT NULL, " +
                    "FOREIGN KEY (proprietario) REFERENCES cliente (cpf_cnpj))",

            "CREATE TABLE IF NOT EXISTS servico (" +
                    "codigo TEXT PRIMARY KEY, descricao TEXT, categoria TEXT, " +
                    "tempo_medio_min INTEGER, valor_mao_obra REAL, garantia_dias INTEGER)",

            "CREATE TABLE IF NOT EXISTS peca (" +
                    "codigo TEXT PRIMARY KEY, descricao TEXT, fabricante TEXT, codigo_fabricante TEXT, " +
                    "compatibilidade TEXT, estoque_atual INTEGER, estoque_minimo INTEGER, " +
                    "preco_custo REAL, preco_venda REAL, garantia_dias INTEGER)",

            "CREATE TABLE IF NOT EXISTS fornecedor (" +
                    "cnpj TEXT PRIMARY KEY, razao_social TEXT, telefone TEXT, email TEXT, " +
                    "endereco TEXT, condicoes_pagamento TEXT)",

            "CREATE TABLE IF NOT EXISTS ordem_servico (" +
                    "numero INTEGER PRIMARY KEY, entrada INTEGER, saida INTEGER, veiculo TEXT NOT NULL, " +
                    "km_entrada INTEGER, problema TEXT, mecanico TEXT, status TEXT, previsao_conclusao INTEGER, " +
                    "FOREIGN KEY (veiculo) REFERENCES veiculo (placa), " +
                    "FOREIGN KEY (mecanico) REFERENCES mecanico (cpf))",

            "CREATE TABLE IF NOT EXISTS item_servico (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, os_numero INTEGER NOT NULL, " +
                    "servico_codigo TEXT NOT NULL, quantidade INTEGER, valor_cobrado REAL, " +
                    "mecanico_executor TEXT, " +
                    "FOREIGN KEY (os_numero) REFERENCES ordem_servico (numero), " +
                    "FOREIGN KEY (servico_codigo) REFERENCES servico (codigo), " +
                    "FOREIGN KEY (mecanico_executor) REFERENCES mecanico (cpf))",

            "CREATE TABLE IF NOT EXISTS item_peca (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, os_numero INTEGER NOT NULL, " +
                    "peca_codigo TEXT NOT NULL, quantidade INTEGER, valor_unitario REAL, " +
                    "FOREIGN KEY (os_numero) REFERENCES ordem_servico (numero), " +
                    "FOREIGN KEY (peca_codigo) REFERENCES peca (codigo))",

            "CREATE TABLE IF NOT EXISTS pedido_peca (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, peca_codigo TEXT NOT NULL, " +
                    "fornecedor_cnpj TEXT NOT NULL, data_pedido INTEGER, previsao_entrega INTEGER, " +
                    "status TEXT, valor REAL, " +
                    "FOREIGN KEY (peca_codigo) REFERENCES peca (codigo), " +
                    "FOREIGN KEY (fornecedor_cnpj) REFERENCES fornecedor (cnpj))",

            "CREATE TABLE IF NOT EXISTS movimento_estoque (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, peca_codigo TEXT NOT NULL, tipo TEXT, " +
                    "quantidade INTEGER, data_hora INTEGER, valor_unitario REAL, " +
                    "fornecedor_cnpj TEXT, pedido_id INTEGER, " +
                    "FOREIGN KEY (peca_codigo) REFERENCES peca (codigo), " +
                    "FOREIGN KEY (fornecedor_cnpj) REFERENCES fornecedor (cnpj), " +
                    "FOREIGN KEY (pedido_id) REFERENCES pedido_peca (id))",

            "CREATE TABLE IF NOT EXISTS orcamento (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, os_numero INTEGER NOT NULL, " +
                    "subtotal_pecas REAL, subtotal_mao_obra REAL, desconto REAL, total REAL, data INTEGER, " +
                    "FOREIGN KEY (os_numero) REFERENCES ordem_servico (numero))",

            "CREATE TABLE IF NOT EXISTS pagamento (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, orcamento_id INTEGER NOT NULL, " +
                    "forma_pagamento TEXT, num_parcelas INTEGER, valor_parcela REAL, " +
                    "FOREIGN KEY (orcamento_id) REFERENCES orcamento (id))",

            "CREATE TABLE IF NOT EXISTS parcela (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, pagamento_id INTEGER NOT NULL, " +
                    "numero INTEGER, valor REAL, vencimento INTEGER, data_recebimento INTEGER, status TEXT, " +
                    "FOREIGN KEY (pagamento_id) REFERENCES pagamento (id))",

            "CREATE TABLE IF NOT EXISTS garantia (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, os_numero INTEGER NOT NULL, " +
                    "servico_codigo TEXT, descricao_peca TEXT, prazo_final INTEGER, sem_custo INTEGER, " +
                    "FOREIGN KEY (os_numero) REFERENCES ordem_servico (numero), " +
                    "FOREIGN KEY (servico_codigo) REFERENCES servico (codigo))"
    };

    private ConexaoBD() {
    }

    public static Connection get() {
        try {
            if (conexao == null || conexao.isClosed()) {
                conexao = DriverManager.getConnection(URL);
                try (Statement st = conexao.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }
            return conexao;
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao abrir conexão com o banco de dados.", e);
        }
    }

    public static void inicializar() {
        try (Statement st = get().createStatement()) {
            for (String comando : DDL) st.execute(comando);
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao criar o esquema do banco de dados.", e);
        }
    }

    public static void fechar() {
        try {
            if (conexao != null && !conexao.isClosed()) conexao.close();
        } catch (SQLException ignored) {
        }
    }

    public static void setData(PreparedStatement ps, int indice, Date data) throws SQLException {
        if (data == null) ps.setNull(indice, Types.INTEGER);
        else ps.setLong(indice, data.getTime());
    }

    public static Date getData(ResultSet rs, String coluna) throws SQLException {
        long valor = rs.getLong(coluna);
        return rs.wasNull() ? null : new Date(valor);
    }
}
