package Construtora;

import Util.Telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ConstrutoraPanel extends JPanel {
    private final JTextField txtRazao = new JTextField();
    private final JTextField txtCnpj = new JTextField();
    private final JTextField txtTel = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtEnd = new JTextField();
    private final JTextField txtResp = new JTextField();
    private final JTextField txtCrea = new JTextField();
    private final JTextField txtFundacao = new JTextField();

    private final DefaultTableModel modelo =
            Telas.modelo("Razão Social", "CNPJ", "Telefone", "Email", "CREA", "Ativa");
    private final JTable tabela = new JTable(modelo);
    private final RepositoryConstrutora repo = RepositoryConstrutora.getInstancia();

    public ConstrutoraPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = Telas.formulario("Cadastro de Construtoras");
        Telas.campo(form, "Razão Social:", txtRazao);
        Telas.campo(form, "CNPJ:", txtCnpj);
        Telas.campo(form, "Telefone:", txtTel);
        Telas.campo(form, "Email:", txtEmail);
        Telas.campo(form, "Endereço:", txtEnd);
        Telas.campo(form, "Resp. Técnico:", txtResp);
        Telas.campo(form, "CREA:", txtCrea);
        Telas.campo(form, "Data Fundação:", txtFundacao);
        Telas.botoes(form, this::salvar, this::remover);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela();
    }

    private void salvar() {
        if (Telas.texto(txtRazao).isEmpty() || Telas.texto(txtCnpj).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Razão Social e CNPJ são obrigatórios!");
            return;
        }
        Construtora c = new Construtora();
        c.setRazaoSocial(Telas.texto(txtRazao));
        c.setCnpj(Telas.texto(txtCnpj));
        c.setTelefone(Telas.texto(txtTel));
        c.setEmail(Telas.texto(txtEmail));
        c.setEndereco(Telas.texto(txtEnd));
        c.setResponsavelTecnico(Telas.texto(txtResp));
        c.setCrea(Telas.texto(txtCrea));
        c.setDataFundacao(Telas.texto(txtFundacao));
        c.setAtiva(true);
        repo.salvar(c);

        atualizarTabela();
        Telas.limpar(txtRazao, txtCnpj, txtTel, txtEmail, txtEnd, txtResp, txtCrea, txtFundacao);
    }

    private void remover() {
        Telas.removerSelecionado(tabela, 1, cnpj -> {
            repo.deletar(cnpj);
            atualizarTabela();
        });
    }

    private void atualizarTabela() {
        modelo.setRowCount(0);
        for (Construtora c : repo.buscarTodos()) {
            modelo.addRow(new Object[]{c.getRazaoSocial(), c.getCnpj(), c.getTelefone(), c.getEmail(),
                    c.getCrea(), c.isAtiva() ? "Sim" : "Não"});
        }
    }
}
