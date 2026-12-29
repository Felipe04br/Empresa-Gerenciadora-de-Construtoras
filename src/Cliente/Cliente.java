package Cliente;

public class Cliente {

    private String nome;
    private String cpf;
    private String numero_telefone;
    private String email;
    private String endereco;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getNumero_telefone() { return numero_telefone; }
    public void setNumero_telefone(String numero_telefone) { this.numero_telefone = numero_telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
}
