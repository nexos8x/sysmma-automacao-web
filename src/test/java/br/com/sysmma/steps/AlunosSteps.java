package br.com.sysmma.steps;

import br.com.sysmma.pages.AlunosPage;
import br.com.sysmma.pages.CadastroAlunoPage;
import br.com.sysmma.utils.PlaywrightFactory;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.java.pt.*;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class AlunosSteps {
    private String termoBuscado;
    private int linhasAntesDaBusca;
    private String urlDoCadastro;
// Sentido do 1º clique (null = indefinido)
    private Boolean ordemCrescente;

    private AlunosPage alunos() { return new AlunosPage(); }
    private CadastroAlunoPage cadastro() { return new CadastroAlunoPage(); }

// Abrir a lista
    @Dado("abro a lista de alunos")
    public void abrirLista() { alunos().abrirDireto(); }

    @Dado("abro a lista de alunos pelo menu")
    public void abrirListaPeloMenu() { alunos().abrirPeloMenu(); }

    @Então("a lista de alunos deve ser exibida")
    public void listaExibida() {
        assertThat(alunos().campoBuscar()).isVisible();
        assertThat(alunos().primeiraLinha()).isVisible();
    }

// Busca
    @Quando("busco pelo nome do primeiro aluno da lista")
    public void buscarPrimeiro() {
        buscar(alunos().textoDaCelula(0, 0));
    }

    @Quando("busco por parte do nome do primeiro aluno em minúsculas")
    public void buscarParteMinusculas() {
        String nome = alunos().textoDaCelula(0, 0);
        buscar(nome.substring(0, Math.min(4, nome.length())).toLowerCase());
    }

    @Quando("busco pelo número de registro do primeiro aluno")
    public void buscarRegistro() {
        buscar(alunos().textoDaCelula(0, 1));
    }

    @Quando("busco por {string}")
    public void buscarPor(String termo) { buscar(termo); }

    @Quando("apago o texto da busca")
    public void apagarBusca() { alunos().limparBusca(); }

// Guarda o total antes da busca
    private void buscar(String termo) {
        linhasAntesDaBusca = alunos().quantidadeDeLinhas();
        termoBuscado = termo;
        alunos().buscar(termo);
    }

// Espera o filtro e confere cada linha
    @Então("todos os alunos exibidos devem conter o termo buscado")
    public void conferirResultado() {
        assertThat(alunos().primeiraLinha()).containsText(termoBuscado,
                new LocatorAssertions.ContainsTextOptions().setIgnoreCase(true));
        List<String> linhas = alunos().textosDasLinhas();
        assertFalse(linhas.isEmpty(), "A busca não retornou nenhum aluno");
        String termo = termoBuscado.toLowerCase();
        for (String linha : linhas) {
            assertTrue(linha.toLowerCase().contains(termo), "Aluno fora da busca: " + linha.trim());
        }
    }

    @Então("a lista deve voltar a mostrar todos os alunos")
    public void listaVoltou() {
        assertThat(alunos().primeiraLinha()).not().containsText("No matching records found");
        PlaywrightFactory.getPage().waitForCondition(
                () -> alunos().quantidadeDeLinhas() == linhasAntesDaBusca);
        assertEquals(linhasAntesDaBusca, alunos().quantidadeDeLinhas());
    }

// Ordenação
    @Então("os nomes devem estar em ordem alfabética")
    public void conferirOrdem() {
        List<String> nomes = alunos().nomesExibidos();
        assertTrue(estaEmOrdem(nomes, comparadorDaColuna("Aluno")),
                "Lista fora de ordem alfabética: " + nomes);
    }

    @Quando("clico no título da coluna {string}")
    public void clicarNoTitulo(String coluna) {
        alunos().clicarNoTitulo(indiceDaColuna(coluna));
        PlaywrightFactory.getPage().waitForTimeout(500); // tabela reordenar
    }

// 1º clique: crescente ou decrescente
    @Então("a coluna {string} deve estar ordenada")
    public void colunaOrdenada(String coluna) {
        List<String> valores = alunos().valoresDaColuna(indiceDaColuna(coluna));
        Comparator<String> comparador = comparadorDaColuna(coluna);
        boolean crescente = estaEmOrdem(valores, comparador);
        boolean decrescente = estaEmOrdem(valores, comparador.reversed());
        assertTrue(crescente || decrescente, "Coluna " + coluna + " fora de ordem: " + valores);
        ordemCrescente = (crescente == decrescente) ? null : crescente;
    }

// 2º clique: sentido contrário
    @Então("a coluna {string} deve inverter a ordem")
    public void colunaInvertida(String coluna) {
        if (ordemCrescente == null) { // valores iguais
            colunaOrdenada(coluna);
            return;
        }
        List<String> valores = alunos().valoresDaColuna(indiceDaColuna(coluna));
        Comparator<String> comparador = comparadorDaColuna(coluna);
        Comparator<String> esperado = ordemCrescente ? comparador.reversed() : comparador;
        assertTrue(estaEmOrdem(valores, esperado),
                "A ordem não inverteu na coluna " + coluna + ": " + valores);
    }

    private int indiceDaColuna(String coluna) {
        switch (coluna) {
            case "Aluno": return 0;
            case "Número de registro": return 1;
            case "Graduação": return 2;
            case "Adicionado em": return 3;
            default: throw new IllegalArgumentException("Coluna desconhecida: " + coluna);
        }
    }

// Data como data; texto sem acento
    private Comparator<String> comparadorDaColuna(String coluna) {
        if (coluna.equals("Adicionado em")) {
            return Comparator.comparing(AlunosSteps::paraData);
        }
        return Comparator.comparing(AlunosSteps::semAcento);
    }

// "CÁSSIO" -> "cassio"
    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }

// "22/10/2026" -> data; inválido -> menor data
    private static LocalDate paraData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            return LocalDate.MIN;
        }
    }

    private boolean estaEmOrdem(List<String> valores, Comparator<String> comparador) {
        for (int i = 1; i < valores.size(); i++) {
            if (comparador.compare(valores.get(i - 1), valores.get(i)) > 0) return false;
        }
        return true;
    }

// Formulário de cadastro
    @Quando("abro o cadastro de aluno")
    public void abrirCadastro() {
        alunos().abrirCadastro();
        assertThat(cadastro().primeiroNome()).isVisible();
        urlDoCadastro = PlaywrightFactory.getPage().url();
    }

    @Quando("clico em salvar sem preencher nada")
    public void salvarVazio() { cadastro().salvar(); }

    @Quando("clico em voltar")
    public void voltar() { cadastro().voltar(); }

    @Então("devo ver o formulário de cadastro")
    public void verFormulario() { assertThat(cadastro().primeiroNome()).isVisible(); }

// Mesma página + algum campo inválido
    @Então("o cadastro não deve ser enviado")
    public void naoEnviou() {
        assertEquals(urlDoCadastro, PlaywrightFactory.getPage().url(), "A página mudou: o formulário foi enviado");
        assertTrue(cadastro().quantidadeDeCamposInvalidos() > 0,
                "Nenhum campo foi marcado como inválido");
    }

    @Então("a federação deve vir preenchida")
    public void federacaoPreenchida() {
        assertFalse(cadastro().federacao().inputValue().isBlank(), "Federação veio vazia");
    }

    @Então("devo voltar para a lista de alunos")
    public void voltouParaLista() { assertThat(alunos().campoBuscar()).isVisible(); }

    @Quando("clico no X do campo Buscar")
    public void clicarNoX() { alunos().clicarNoXDaBusca(); }

    @Então("o campo Buscar deve ficar vazio")
    public void buscaVazia() { assertThat(alunos().campoBuscar()).hasValue(""); }
}