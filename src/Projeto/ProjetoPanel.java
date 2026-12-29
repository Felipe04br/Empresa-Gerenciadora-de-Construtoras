package Projeto;

import Util.Telas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProjetoPanel extends JPanel {
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Casa", "Prédio", "Reforma"});
    private final JTextField txtNome = new JTextField();
    private final JTextField txtEndereco = new JTextField();
    private final JTextField txtOrcamento = new JTextField();
    private final JTextField txtParcelas = new JTextField();
    private final JTextField txtMetragem = new JTextField();
    private final JTextField txtComodos = new JTextField();
    private final JTextField txtPavimentos = new JTextField();
    private final JTextField txtArquivoPlanta = new JTextField();
    private final JCheckBox chkPiscina = new JCheckBox("Terá Piscina?");

    // Campos que mudam conforme o tipo de obra
    private final JPanel painelEspecifico = Telas.formulario("Especificidades do Tipo");
    private final JTextField txtEsp1 = new JTextField();
    private final JTextField txtEsp2 = new JTextField();
    private final JCheckBox chkB1 = new JCheckBox();
    private final JCheckBox chkB2 = new JCheckBox("Gerador");
    private final JCheckBox chkB3 = new JCheckBox("Área de Lazer");
    private final JCheckBox chkB4 = new JCheckBox("Salão de Festas");

    private final DefaultTableModel modelo =
            Telas.modelo("ID", "Tipo", "Nome", "Orçamento", "Status", "Previsão");
    private final JTable tabela = new JTable(modelo);
    private final ProjetoRepository repo = ProjetoRepository.getInstancia();

    public ProjetoPanel() {
        setLayout(new BorderLayout(10, 10));

        // Dois pares rótulo/campo por linha, para sobrar espaço para a tabela
        JPanel form = new JPanel(new GridLayout(0, 4, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Informações Gerais do Projeto e Planta"));
        Telas.campo(form, "Tipo de Obra:", cbTipo);
        Telas.campo(form, "Nome do Projeto:", txtNome);
        Telas.campo(form, "Endereço:", txtEndereco);
        Telas.campo(form, "Orçamento Total (R$):", txtOrcamento);
        Telas.campo(form, "Número de Parcelas:", txtParcelas);
        Telas.campo(form, "Metragem Total (m²):", txtMetragem);
        Telas.campo(form, "Qtd. Cômodos:", txtComodos);
        Telas.campo(form, "Qtd. Pavimentos:", txtPavimentos);
        Telas.campo(form, "Desenho da Planta:", txtArquivoPlanta);
        form.add(chkPiscina);

        JButton btnSalvar = new JButton("Cadastrar Projeto");
        JButton btnRemover = new JButton("Remover selecionado");
        JButton btnStatus = new JButton("Alterar Status");
        btnSalvar.addActionListener(e -> salvar());
        btnRemover.addActionListener(e -> remover());
        btnStatus.addActionListener(e -> alterarStatus());
        JPanel acoes = new JPanel();
        acoes.add(btnSalvar);
        acoes.add(btnRemover);
        acoes.add(btnStatus);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(acoes, BorderLayout.NORTH);
        norte.add(form, BorderLayout.CENTER);
        norte.add(painelEspecifico, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        cbTipo.addActionListener(e -> configurarCamposEspecificos());
        configurarCamposEspecificos();
        atualizarTabela();
    }

    private void configurarCamposEspecificos() {
        painelEspecifico.removeAll();
        Telas.limpar(txtEsp1, txtEsp2);
        for (JCheckBox chk : new JCheckBox[]{chkB1, chkB2, chkB3, chkB4}) chk.setSelected(false);

        switch (cbTipo.getSelectedIndex()) {
            case 0 -> Telas.campo(painelEspecifico, "Nº Dormitórios:", txtEsp1);
            case 1 -> {
                Telas.campo(painelEspecifico, "Nº Andares:", txtEsp1);
                Telas.campo(painelEspecifico, "Unidades por andar:", txtEsp2);
                chkB1.setText("Elevador");
                painelEspecifico.add(chkB1);
                painelEspecifico.add(chkB2);
                painelEspecifico.add(chkB3);
                painelEspecifico.add(chkB4);
            }
            default -> {
                Telas.campo(painelEspecifico, "Descrição das Alterações:", txtEsp1);
                chkB1.setText("Precisa de Reforço Estrutural?");
                painelEspecifico.add(chkB1);
            }
        }
        painelEspecifico.revalidate();
        painelEspecifico.repaint();
    }

    private void salvar() {
        if (Telas.texto(txtNome).isEmpty()) {
            JOptionPane.showMessageDialog(this, "O nome do projeto é obrigatório!");
            return;
        }
        Projeto projeto;
        try {
            projeto = lerProjeto();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preencha os campos numéricos com valores maiores que zero.");
            return;
        }
        repo.salvar(projeto);
        atualizarTabela();
        Telas.limpar(txtNome, txtEndereco, txtOrcamento, txtParcelas, txtMetragem, txtComodos,
                txtPavimentos, txtArquivoPlanta);
        chkPiscina.setSelected(false);
        configurarCamposEspecificos();
    }

    private Projeto lerProjeto() {
        String nome = Telas.texto(txtNome);
        String endereco = Telas.texto(txtEndereco);
        double valor = decimal(txtOrcamento);
        int parcelas = inteiro(txtParcelas);
        boolean piscina = chkPiscina.isSelected();
        Planta planta = new Planta(decimal(txtMetragem), inteiro(txtComodos), inteiro(txtPavimentos),
                Telas.texto(txtArquivoPlanta));

        return switch (cbTipo.getSelectedIndex()) {
            case 0 -> new ProjetoResidencial(nome, TipoProjeto.CASA, endereco, planta, piscina, valor, parcelas,
                    inteiro(txtEsp1));
            case 1 -> new ProjetoPredio(nome, TipoProjeto.PREDIO, endereco, planta, piscina, valor, parcelas,
                    inteiro(txtEsp2), inteiro(txtEsp1), chkB1.isSelected(), chkB2.isSelected(),
                    chkB3.isSelected(), chkB4.isSelected(), false, false);
            default -> new ProjetoReforma(nome, TipoProjeto.REFORMA, endereco, planta, piscina, valor, parcelas,
                    Telas.texto(txtEsp1), chkB1.isSelected());
        };
    }

    private static int inteiro(JTextField campo) {
        int valor = Integer.parseInt(Telas.texto(campo));
        if (valor <= 0) throw new NumberFormatException();
        return valor;
    }

    /** Aceita "3500.50", "3500,50" e "3.500,50". */
    private static double decimal(JTextField campo) {
        String texto = Telas.texto(campo);
        if (texto.contains(",")) texto = texto.replace(".", "").replace(',', '.');
        double valor = Double.parseDouble(texto);
        if (!Double.isFinite(valor) || valor <= 0) throw new NumberFormatException();
        return valor;
    }

    private void remover() {
        Telas.removerSelecionado(tabela, 0, id -> {
            repo.deletar(Integer.parseInt(id));
            atualizarTabela();
        });
    }

    private void alterarStatus() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um projeto na tabela.");
            return;
        }
        Projeto p = repo.buscarPorId((int) tabela.getValueAt(linha, 0));
        Object escolha = JOptionPane.showInputDialog(this, "Novo status:", "Alterar Status",
                JOptionPane.QUESTION_MESSAGE, null, StatusProjeto.values(), p.getStatus());
        if (escolha != null) {
            p.setStatus((StatusProjeto) escolha);
            repo.atualizar(p);
            atualizarTabela();
        }
    }

    private void atualizarTabela() {
        modelo.setRowCount(0);
        for (Projeto p : repo.buscarTodos()) {
            modelo.addRow(new Object[]{p.getId(), p.getTipo(), p.getNome(),
                    String.format("%.2f", p.getOrcamentoTotal()), p.getStatus(), p.getDataPrevisao()});
        }
    }
}
