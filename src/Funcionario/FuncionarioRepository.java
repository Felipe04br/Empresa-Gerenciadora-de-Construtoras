package Funcionario;

import Persistencia.BancoDeDados;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FuncionarioRepository {
    private static final FuncionarioRepository INSTANCIA = new FuncionarioRepository();

    private FuncionarioRepository() {}

    public static FuncionarioRepository getInstancia() {
        return INSTANCIA;
    }

    public void salvar(Funcionario f) {
        Gestao g = f instanceof Gestao x ? x : null;
        Operacional o = f instanceof Operacional x ? x : null;
        if (g == null && o == null) {
            throw new IllegalStateException("Tipo de funcionário não suportado.");
        }
        BancoDeDados.executar("""
                INSERT INTO funcionarios (cpf, tipo, nome, cargo, endereco, salario,
                    setor, formacao, local, supervisor)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                f.getCpf(), g != null ? "GESTAO" : "OPERACIONAL", f.getNome(), f.getCargo(),
                f.getEndereco(), f.getSalario(),
                g != null ? g.getSetor() : null, g != null ? g.getFormacao() : null,
                o != null ? o.getLocal() : null, o != null ? o.getSupervisor() : null);
    }

    public List<Funcionario> buscarTodos() {
        return BancoDeDados.consultar("SELECT * FROM funcionarios ORDER BY nome", this::mapear);
    }

    public Funcionario buscarPorCpf(String cpf) {
        return BancoDeDados.consultar("SELECT * FROM funcionarios WHERE cpf = ?", this::mapear, cpf)
                .stream().findFirst().orElse(null);
    }

    public boolean deletar(String cpf) {
        return BancoDeDados.executar("DELETE FROM funcionarios WHERE cpf = ?", cpf) > 0;
    }

    private Funcionario mapear(ResultSet rs) throws SQLException {
        String nome = rs.getString("nome");
        String cpf = rs.getString("cpf");
        String cargo = rs.getString("cargo");
        String endereco = rs.getString("endereco");
        double salario = rs.getDouble("salario");

        if (rs.getString("tipo").equals("GESTAO")) {
            Gestao g = new Gestao(nome, cpf, cargo, endereco, salario);
            g.setSetor(rs.getString("setor"));
            g.setFormacao(rs.getString("formacao"));
            return g;
        }
        Operacional o = new Operacional(nome, cpf, cargo, endereco, salario);
        o.setLocal(rs.getString("local"));
        o.setSupervisor(rs.getString("supervisor"));
        return o;
    }
}
