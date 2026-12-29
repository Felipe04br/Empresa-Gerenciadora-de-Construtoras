package Persistencia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Ponto único de acesso ao SQLite: cria as tabelas e executa o SQL dos repositórios. */
public final class BancoDeDados {
    private static final String URL = "jdbc:sqlite:sistema.db";

    private static final String[] TABELAS = {
        """
        CREATE TABLE IF NOT EXISTS clientes (
            cpf TEXT NOT NULL PRIMARY KEY CHECK (cpf <> ''),
            nome TEXT NOT NULL,
            telefone TEXT, email TEXT, endereco TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS construtoras (
            cnpj TEXT NOT NULL PRIMARY KEY CHECK (cnpj <> ''),
            razao_social TEXT NOT NULL,
            telefone TEXT, email TEXT, endereco TEXT,
            responsavel_tecnico TEXT, crea TEXT, data_fundacao TEXT,
            ativa INTEGER NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS funcionarios (
            cpf TEXT NOT NULL PRIMARY KEY CHECK (cpf <> ''),
            tipo TEXT NOT NULL CHECK (tipo IN ('GESTAO', 'OPERACIONAL')),
            nome TEXT NOT NULL,
            cargo TEXT, endereco TEXT,
            salario REAL NOT NULL CHECK (salario >= 0),
            setor TEXT, formacao TEXT, local TEXT, supervisor TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS projetos (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            tipo TEXT NOT NULL CHECK (tipo IN ('CASA', 'PREDIO', 'REFORMA')),
            nome TEXT NOT NULL, endereco TEXT,
            metragem REAL NOT NULL, comodos INTEGER NOT NULL, pavimentos INTEGER NOT NULL,
            arquivo_desenho TEXT,
            piscina INTEGER NOT NULL, acordo_assinado INTEGER NOT NULL,
            data_inicio TEXT, data_previsao TEXT,
            orcamento REAL NOT NULL, entrada REAL NOT NULL, parcelas INTEGER NOT NULL,
            status TEXT NOT NULL, status_anterior TEXT,
            tem_reclamacao INTEGER NOT NULL, descricao_reclamacao TEXT,
            dormitorios INTEGER,
            unidades INTEGER, andares INTEGER, elevador INTEGER, gerador INTEGER,
            area_lazer INTEGER, salao_festas INTEGER, condominio INTEGER, gas_canalizado INTEGER,
            alteracoes TEXT, reforco INTEGER
        )"""
    };

    static {
        for (String sql : TABELAS) executar(sql);
    }

    private BancoDeDados() {}

    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    /** INSERT, UPDATE, DELETE e DDL. Retorna o número de linhas afetadas. */
    public static int executar(String sql, Object... parametros) {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = preparar(c, sql, parametros)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(traduzir(e), e);
        }
    }

    public static <T> List<T> consultar(String sql, Mapeador<T> mapeador, Object... parametros) {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement ps = preparar(c, sql, parametros);
             ResultSet rs = ps.executeQuery()) {
            List<T> resultado = new ArrayList<>();
            while (rs.next()) resultado.add(mapeador.mapear(rs));
            return resultado;
        } catch (SQLException e) {
            throw new IllegalStateException(traduzir(e), e);
        }
    }

    private static PreparedStatement preparar(Connection c, String sql, Object[] parametros) throws SQLException {
        PreparedStatement ps = c.prepareStatement(sql);
        for (int i = 0; i < parametros.length; i++) ps.setObject(i + 1, parametros[i]);
        return ps;
    }

    private static String traduzir(SQLException e) {
        String msg = String.valueOf(e.getMessage());
        if (msg.contains("PRIMARYKEY") || msg.contains("UNIQUE")) return "Já existe um cadastro com esse CPF/CNPJ.";
        if (msg.contains("CHECK") || msg.contains("NOTNULL")) return "Há um campo obrigatório vazio ou um valor inválido.";
        return "Erro no banco de dados: " + msg;
    }
}
