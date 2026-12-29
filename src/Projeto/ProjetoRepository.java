package Projeto;

import Persistencia.BancoDeDados;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ProjetoRepository {
    private static final ProjetoRepository INSTANCIA = new ProjetoRepository();

    // A ordem deve ser a mesma de valores()
    private static final String COLUNAS = """
            tipo, nome, endereco, metragem, comodos, pavimentos, arquivo_desenho, piscina,
            acordo_assinado, data_inicio, data_previsao, orcamento, entrada, parcelas,
            status, status_anterior, tem_reclamacao, descricao_reclamacao, dormitorios,
            unidades, andares, elevador, gerador, area_lazer, salao_festas, condominio,
            gas_canalizado, alteracoes, reforco""";

    private ProjetoRepository() {}

    public static ProjetoRepository getInstancia() {
        return INSTANCIA;
    }

    /** Insere um projeto novo e atribui a ele o ID gerado pelo banco. */
    public void salvar(Projeto p) {
        Object[] valores = valores(p);
        String marcadores = String.join(", ", Collections.nCopies(valores.length, "?"));
        int id = BancoDeDados.consultar(
                "INSERT INTO projetos (" + COLUNAS + ") VALUES (" + marcadores + ") RETURNING id",
                rs -> rs.getInt("id"), valores).get(0);
        p.definirId(id);
    }

    /** Grava as alterações de um projeto já cadastrado. */
    public void atualizar(Projeto p) {
        List<Object> parametros = new ArrayList<>(Arrays.asList(valores(p)));
        parametros.add(p.getId());
        String atribuicoes = String.join(" = ?, ", COLUNAS.split(",\\s*")) + " = ?";
        BancoDeDados.executar("UPDATE projetos SET " + atribuicoes + " WHERE id = ?", parametros.toArray());
    }

    public List<Projeto> buscarTodos() {
        return BancoDeDados.consultar("SELECT * FROM projetos ORDER BY id", this::mapear);
    }

    public Projeto buscarPorId(int id) {
        return BancoDeDados.consultar("SELECT * FROM projetos WHERE id = ?", this::mapear, id)
                .stream().findFirst().orElse(null);
    }

    public boolean deletar(int id) {
        return BancoDeDados.executar("DELETE FROM projetos WHERE id = ?", id) > 0;
    }

    private Object[] valores(Projeto p) {
        Planta planta = p.getPlanta();
        ProjetoResidencial casa = p instanceof ProjetoResidencial x ? x : null;
        ProjetoPredio predio = p instanceof ProjetoPredio x ? x : null;
        ProjetoReforma reforma = p instanceof ProjetoReforma x ? x : null;
        boolean ehPredio = predio != null;

        return new Object[]{
                p.getTipo().name(), p.getNome(), p.getEndereco(),
                planta.getMetragemTotal(), planta.getNumeroComodos(), planta.getNumeroPavimentos(),
                planta.getArquivoDesenho(), p.isTemPiscina() ? 1 : 0, p.isAcordoAssinado() ? 1 : 0,
                p.getDataInicio(), p.getDataPrevisao(), p.getOrcamentoTotal(), p.getValorEntrada(),
                p.getNumeroParcelas(), p.getStatus().name(),
                p.getStatusAnterior() == null ? null : p.getStatusAnterior().name(),
                p.isTemReclamacao() ? 1 : 0, p.getDescricaoReclamacao(),
                casa == null ? null : casa.getNumeroDormitorio(),
                ehPredio ? predio.getNumeroUnidades() : null,
                ehPredio ? predio.getNumeroAndares() : null,
                ehPredio ? (predio.isTemElevador() ? 1 : 0) : null,
                ehPredio ? (predio.isTemGerador() ? 1 : 0) : null,
                ehPredio ? (predio.isTemAreaLazer() ? 1 : 0) : null,
                ehPredio ? (predio.isTemSalaoFestas() ? 1 : 0) : null,
                ehPredio ? (predio.isTemCondominio() ? 1 : 0) : null,
                ehPredio ? (predio.isTemGasCanalizado() ? 1 : 0) : null,
                reforma == null ? null : reforma.getDescricaoAlteracoes(),
                reforma == null ? null : (reforma.isPrecisaReforco() ? 1 : 0)
        };
    }

    private Projeto mapear(ResultSet rs) throws SQLException {
        TipoProjeto tipo = TipoProjeto.valueOf(rs.getString("tipo"));
        String nome = rs.getString("nome");
        String endereco = rs.getString("endereco");
        Planta planta = new Planta(rs.getDouble("metragem"), rs.getInt("comodos"),
                rs.getInt("pavimentos"), rs.getString("arquivo_desenho"));
        boolean piscina = rs.getBoolean("piscina");
        double orcamento = rs.getDouble("orcamento");
        int parcelas = rs.getInt("parcelas");

        Projeto p = switch (tipo) {
            case CASA -> new ProjetoResidencial(nome, tipo, endereco, planta, piscina, orcamento, parcelas,
                    rs.getInt("dormitorios"));
            case PREDIO -> new ProjetoPredio(nome, tipo, endereco, planta, piscina, orcamento, parcelas,
                    rs.getInt("unidades"), rs.getInt("andares"), rs.getBoolean("elevador"),
                    rs.getBoolean("gerador"), rs.getBoolean("area_lazer"), rs.getBoolean("salao_festas"),
                    rs.getBoolean("condominio"), rs.getBoolean("gas_canalizado"));
            case REFORMA -> new ProjetoReforma(nome, tipo, endereco, planta, piscina, orcamento, parcelas,
                    rs.getString("alteracoes"), rs.getBoolean("reforco"));
        };

        String anterior = rs.getString("status_anterior");
        p.restaurar(rs.getInt("id"), rs.getBoolean("acordo_assinado"), rs.getString("data_inicio"),
                rs.getString("data_previsao"), rs.getDouble("entrada"),
                StatusProjeto.valueOf(rs.getString("status")),
                anterior == null ? null : StatusProjeto.valueOf(anterior),
                rs.getBoolean("tem_reclamacao"), rs.getString("descricao_reclamacao"));
        return p;
    }
}
