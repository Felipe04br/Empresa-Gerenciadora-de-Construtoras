package Util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.function.Consumer;

/** Partes de tela que se repetiam nos painéis. */
public final class Telas {
    private Telas() {}

    public static JPanel formulario(String titulo) {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder(titulo));
        return form;
    }

    public static void campo(JPanel form, String rotulo, JComponent componente) {
        form.add(new JLabel(rotulo));
        form.add(componente);
    }

    public static void botoes(JPanel form, Runnable salvar, Runnable remover) {
        JButton btnSalvar = new JButton("Salvar");
        JButton btnRemover = new JButton("Remover selecionado");
        btnSalvar.addActionListener(e -> salvar.run());
        btnRemover.addActionListener(e -> remover.run());
        form.add(btnSalvar);
        form.add(btnRemover);
    }

    /** Tabela somente leitura: editar a célula não gravaria no banco. */
    public static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    public static void removerSelecionado(JTable tabela, int colunaChave, Consumer<String> remover) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(tabela, "Selecione um registro na tabela.");
            return;
        }
        String chave = tabela.getValueAt(linha, colunaChave).toString();
        int resposta = JOptionPane.showConfirmDialog(tabela, "Remover o registro " + chave + "?",
                "Confirmar remoção", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) remover.accept(chave);
    }

    public static String texto(JTextField campo) {
        return campo.getText().trim();
    }

    public static void limpar(JTextField... campos) {
        for (JTextField campo : campos) campo.setText("");
    }
}
