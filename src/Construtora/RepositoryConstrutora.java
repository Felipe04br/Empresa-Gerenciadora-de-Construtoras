package Construtora;

import Persistencia.BancoDeDados;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class RepositoryConstrutora {
    private static final RepositoryConstrutora INSTANCIA = new RepositoryConstrutora();

    private RepositoryConstrutora() {}

    public static RepositoryConstrutora getInstancia() {
        return INSTANCIA;
    }

    public void salvar(Construtora c) {
        BancoDeDados.executar("""
                INSERT INTO construtoras (cnpj, razao_social, telefone, email, endereco,
                    responsavel_tecnico, crea, data_fundacao, ativa)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                c.getCnpj(), c.getRazaoSocial(), c.getTelefone(), c.getEmail(), c.getEndereco(),
                c.getResponsavelTecnico(), c.getCrea(), c.getDataFundacao(), c.isAtiva() ? 1 : 0);
    }

    public List<Construtora> buscarTodos() {
        return BancoDeDados.consultar("SELECT * FROM construtoras ORDER BY razao_social", this::mapear);
    }

    public Construtora buscarPorCnpj(String cnpj) {
        return BancoDeDados.consultar("SELECT * FROM construtoras WHERE cnpj = ?", this::mapear, cnpj)
                .stream().findFirst().orElse(null);
    }

    public boolean deletar(String cnpj) {
        return BancoDeDados.executar("DELETE FROM construtoras WHERE cnpj = ?", cnpj) > 0;
    }

    private Construtora mapear(ResultSet rs) throws SQLException {
        Construtora c = new Construtora();
        c.setCnpj(rs.getString("cnpj"));
        c.setRazaoSocial(rs.getString("razao_social"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setEndereco(rs.getString("endereco"));
        c.setResponsavelTecnico(rs.getString("responsavel_tecnico"));
        c.setCrea(rs.getString("crea"));
        c.setDataFundacao(rs.getString("data_fundacao"));
        c.setAtiva(rs.getBoolean("ativa"));
        return c;
    }
}
