package Cliente;

import Persistencia.BancoDeDados;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class RepositoryCliente {
    private static final RepositoryCliente INSTANCIA = new RepositoryCliente();

    private RepositoryCliente() {}

    public static RepositoryCliente getInstancia() {
        return INSTANCIA;
    }

    public void salvar(Cliente c) {
        BancoDeDados.executar(
                "INSERT INTO clientes (cpf, nome, telefone, email, endereco) VALUES (?, ?, ?, ?, ?)",
                c.getCpf(), c.getNome(), c.getNumero_telefone(), c.getEmail(), c.getEndereco());
    }

    public List<Cliente> buscarTodos() {
        return BancoDeDados.consultar("SELECT * FROM clientes ORDER BY nome", this::mapear);
    }

    public Cliente buscarPorCpf(String cpf) {
        return BancoDeDados.consultar("SELECT * FROM clientes WHERE cpf = ?", this::mapear, cpf)
                .stream().findFirst().orElse(null);
    }

    public boolean deletar(String cpf) {
        return BancoDeDados.executar("DELETE FROM clientes WHERE cpf = ?", cpf) > 0;
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setCpf(rs.getString("cpf"));
        c.setNome(rs.getString("nome"));
        c.setNumero_telefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setEndereco(rs.getString("endereco"));
        return c;
    }
}
