package Funcionario;

import Util.Telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FuncionarioPanel extends JPanel {
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Gestão", "Operacional"});
    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtCargo = new JTextField();
    private final JTextField txtEndereco = new JTextField();
    private final JTextField txtSalario = new JTextField();
    private final JTextField txtEspecifico1 = new JTextField();
    private final JTextField txtEspecifico2 = new JTextField();
    private final JLabel lblEsp1 = new JLabel("Setor:");
    private final JLabel lblEsp2 = new JLabel("Formação:");

    private final DefaultTableModel modelo =
            Telas.modelo("Tipo", "Nome", "CPF", "Cargo", "Salário", "Atributos Específicos");
    private final JTable tabela = new JTable(modelo);
    private final FuncionarioRepository repo = FuncionarioRepository.getInstancia();

    public FuncionarioPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = Telas.formulario("Cadastro de Funcionários");
        Telas.campo(form, "Tipo:", cbTipo);
        Telas.campo(form, "Nome:", txtNome);
        Telas.campo(form, "CPF:", txtCpf);
        Telas.campo(form, "Cargo:", txtCargo);
        Telas.campo(form, "Endereço:", txtEndereco);
        Telas.campo(form, "Salário:", txtSalario);
        form.add(lblEsp1);
        form.add(txtEspecifico1);
        form.add(lblEsp2);
        form.add(txtEspecifico2);
        Telas.botoes(form, this::salvar, this::remover);

        cbTipo.addActionListener(e -> {
            boolean gestao = cbTipo.getSelectedIndex() == 0;
            lblEsp1.setText(gestao ? "Setor:" : "Local:");
            lblEsp2.setText(gestao ? "Formação:" : "Supervisor:");
        });

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        atualizarTabela();
    }

    private void salvar() {
        String nome = Telas.texto(txtNome);
        String cpf = Telas.texto(txtCpf);
        if (nome.isEmpty() || cpf.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome e CPF são obrigatórios!");
            return;
        }

        double salario;
        try {
            salario = lerValor(Telas.texto(txtSalario));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Salário inválido. Exemplo: 3500,50");
            return;
        }

        String cargo = Telas.texto(txtCargo);
        String endereco = Telas.texto(txtEndereco);
        if (cbTipo.getSelectedIndex() == 0) {
            Gestao g = new Gestao(nome, cpf, cargo, endereco, salario);
            g.setSetor(Telas.texto(txtEspecifico1));
            g.setFormacao(Telas.texto(txtEspecifico2));
            repo.salvar(g);
        } else {
            Operacional o = new Operacional(nome, cpf, cargo, endereco, salario);
            o.setLocal(Telas.texto(txtEspecifico1));
            o.setSupervisor(Telas.texto(txtEspecifico2));
            repo.salvar(o);
        }

        atualizarTabela();
        Telas.limpar(txtNome, txtCpf, txtCargo, txtEndereco, txtSalario, txtEspecifico1, txtEspecifico2);
    }

    /** Aceita "3500.50", "3500,50" e "3.500,50". */
    static double lerValor(String texto) {
        if (texto.contains(",")) texto = texto.replace(".", "").replace(',', '.');
        double valor = Double.parseDouble(texto);
        if (!Double.isFinite(valor) || valor < 0) throw new NumberFormatException();
        return valor;
    }

    private void remover() {
        Telas.removerSelecionado(tabela, 2, cpf -> {
            repo.deletar(cpf);
            atualizarTabela();
        });
    }

    private void atualizarTabela() {
        modelo.setRowCount(0);
        for (Funcionario f : repo.buscarTodos()) {
            String tipo;
            String detalhe;
            if (f instanceof Gestao g) {
                tipo = "Gestão";
                detalhe = "Setor: " + g.getSetor() + " | Form: " + g.getFormacao();
            } else {
                Operacional o = (Operacional) f;
                tipo = "Operacional";
                detalhe = "Local: " + o.getLocal() + " | Superv: " + o.getSupervisor();
            }
            modelo.addRow(new Object[]{tipo, f.getNome(), f.getCpf(), f.getCargo(),
                    String.format("%.2f", f.getSalario()), detalhe});
        }
    }
}
