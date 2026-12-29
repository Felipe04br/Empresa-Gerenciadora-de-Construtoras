package Cliente;

import Util.Telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ClientePanel extends JPanel {
    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtTelefone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtEndereco = new JTextField();

    private final DefaultTableModel modelo = Telas.modelo("Nome", "CPF", "Telefone", "Email", "Endereço");
    private final JTable tabela = new JTable(modelo);
    private final RepositoryCliente repo = RepositoryCliente.getInstancia();

    public ClientePanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = Telas.formulario("Cadastro de Cliente");
        Telas.campo(form, "Nome:", txtNome);
        Telas.campo(form, "CPF:", txtCpf);
        Telas.campo(form, "Telefone:", txtTelefone);
        Telas.campo(form, "Email:", txtEmail);
        Telas.campo(form, "Endereço:", txtEndereco);
        Telas.botoes(form, this::salvar, this::remover);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela();
    }

    private void salvar() {
        if (Telas.texto(txtNome).isEmpty() || Telas.texto(txtCpf).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e CPF são obrigatórios!");
            return;
        }
        Cliente c = new Cliente();
        c.setNome(Telas.texto(txtNome));
        c.setCpf(Telas.texto(txtCpf));
        c.setNumero_telefone(Telas.texto(txtTelefone));
        c.setEmail(Telas.texto(txtEmail));
        c.setEndereco(Telas.texto(txtEndereco));
        repo.salvar(c);

        atualizarTabela();
        Telas.limpar(txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco);
    }

    private void remover() {
        Telas.removerSelecionado(tabela, 1, cpf -> {
            repo.deletar(cpf);
            atualizarTabela();
        });
    }

    private void atualizarTabela() {
        modelo.setRowCount(0);
        for (Cliente c : repo.buscarTodos()) {
            modelo.addRow(new Object[]{c.getNome(), c.getCpf(), c.getNumero_telefone(), c.getEmail(), c.getEndereco()});
        }
    }
}
