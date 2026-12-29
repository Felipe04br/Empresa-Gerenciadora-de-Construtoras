package Main;

import Cliente.ClientePanel;
import Construtora.ConstrutoraPanel;
import Funcionario.FuncionarioPanel;
import Projeto.ProjetoPanel;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Qualquer erro não tratado (ex.: CPF duplicado) vira uma mensagem na tela
        Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> {
            erro.printStackTrace();
            JOptionPane.showMessageDialog(null, erro.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        });

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Corporate System - Construtora & Engenharia");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setSize(900, 700);
            janela.setLocationRelativeTo(null);

            JTabbedPane abas = new JTabbedPane();
            abas.addTab("Clientes", new ClientePanel());
            abas.addTab("Construtoras", new ConstrutoraPanel());
            abas.addTab("Funcionários", new FuncionarioPanel());
            abas.addTab("Projetos de Obra", new ProjetoPanel());

            janela.add(abas);
            janela.setVisible(true);
        });
    }
}
