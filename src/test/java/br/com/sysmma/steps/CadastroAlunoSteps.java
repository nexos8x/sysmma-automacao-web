package br.com.sysmma.steps;

import br.com.sysmma.pages.AlunosPage;
import br.com.sysmma.pages.CadastroAlunoPage;
import br.com.sysmma.utils.GeradorDados;
import br.com.sysmma.utils.PlaywrightFactory;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.LoadState;
import br.com.sysmma.utils.PlaywrightFactory;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.pt.*;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CadastroAlunoSteps {
// Nome único do aluno criado (pra achar e remover depois)
    private String nomeCadastrado;
    private boolean removido = false;

    private AlunosPage alunos() { return new AlunosPage(); }
    private CadastroAlunoPage cadastro() { return new CadastroAlunoPage(); }

// Menor de idade -> responsável obrigatório
    @Quando("preencho o cadastro de um aluno menor de idade com responsável")
    public void preencherMenor() {
        String sobrenome = GeradorDados.carimbo();
        String cpfAluno = GeradorDados.cpf();
        String cpfResponsavel = GeradorDados.cpf();
// E-mails únicos -> o site não aceita e-mail repetido
        String emailAluno = "qa.aluno." + sobrenome + "@example.com";
        String emailResponsavel = "qa.responsavel." + sobrenome + "@example.com";
        nomeCadastrado = "QA AUTO " + sobrenome;
        System.out.println(">>> Aluno de teste: " + nomeCadastrado
                + " | CPF aluno: " + cpfAluno + " | CPF responsável: " + cpfResponsavel);

        cadastro().preencherDadosDoAluno("QA AUTO", sobrenome, "03032015", cpfAluno);
        cadastro().preencherContato(emailAluno, "51999990000");
        cadastro().preencherAntropometria("50", "150");
        cadastro().preencherResponsavel("QA Responsavel", emailResponsavel,
                "51999990001", cpfResponsavel, "25121990");
        cadastro().escolherPrimeiraGraduacao();
    }

    @Quando("salvo o cadastro")
    public void salvar() { cadastro().salvar(); }

    @Então("devo ver a mensagem de aluno cadastrado com sucesso")
    public void verSucesso() { assertThat(cadastro().mensagemSucesso()).isVisible(); }

// Volta pra lista, busca pelo nome único e confere
    @Então("o aluno cadastrado deve aparecer na lista")
    public void alunoNaLista() {
        alunos().abrirDireto();
        alunos().buscar(nomeCadastrado);
        assertThat(alunos().primeiraLinha()).containsText(nomeCadastrado,
                new LocatorAssertions.ContainsTextOptions().setIgnoreCase(true));
    }

    @Quando("removo o aluno cadastrado")
    public void removerAluno() {
        alunos().abrirDireto();
        alunos().removerAluno(nomeCadastrado);
        removido = true;
    }

// Depois de remover, a busca nos Ativos não acha mais
    @Então("o aluno cadastrado não deve aparecer na lista de ativos")
    public void alunoSaiuDaLista() {
        alunos().abrirDireto();
        alunos().buscar(nomeCadastrado);
        assertThat(alunos().primeiraLinha()).containsText("No matching records found");
    }

// Edição
    @Quando("abro a edição do aluno cadastrado")
    public void abrirEdicao() {
        alunos().abrirDireto();
        alunos().abrirEdicao(nomeCadastrado);
        assertThat(cadastro().primeiroNome()).isVisible();
    }

    @Quando("altero a altura para {string} cm")
    public void alterarAltura(String alturaCm) { cadastro().alterarAltura(alturaCm); }

    @Então("devo ver a mensagem de aluno alterado com sucesso")
    public void verAlterado() { assertThat(cadastro().mensagemAlterado()).isVisible(); }

// Reabre a edição e confere se o valor ficou salvo
    @Então("a altura do aluno deve ser {string} cm")
    public void conferirAltura(String alturaCm) {
        abrirEdicao();
        assertThat(cadastro().altura()).hasValue(alturaCm);
    }


// Formulário: troca um campo por um valor errado
    @Quando("troco o telefone do aluno para {string}")
    public void trocarTelefone(String numero) { cadastro().trocarTelefone(numero); }

    @Quando("troco o CPF do aluno para {string}")
    public void trocarCpf(String numero) { cadastro().trocarCpf(numero); }

    @Quando("troco a data de nascimento do responsável para {string}")
    public void trocarNascimentoResponsavel(String data) { cadastro().trocarNascimentoResponsavel(data); }

    @Então("o telefone do aluno deve ficar inválido")
    public void telefoneInvalido() {
        assertTrue(cadastro().telefoneInvalido(), "O navegador aceitou o telefone");
    }

// Não salvou = o nome único não aparece na lista
    @Então("o aluno não deve ser cadastrado")
    public void alunoNaoCadastrado() {
        alunos().abrirDireto();
        alunos().buscar(nomeCadastrado);
        assertThat(alunos().primeiraLinha()).containsText("No matching records found");
    }


    // Espera a página responder e confere que o texto NÃO aparece
    @Então("não devo ver a mensagem {string}")
    public void naoVerMensagem(String mensagem) {
        Page page = PlaywrightFactory.getPage();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(page.getByText(mensagem)).not().isVisible();
    }


// Se o teste falhou depois de criar o aluno -> remove pra não acumular
    @After(value = "@cadastro-aluno", order = 20000)
    public void limparSeFalhou(Scenario scenario) {
        if (!scenario.isFailed() || nomeCadastrado == null || removido) return;
        try {
            alunos().abrirDireto();
            alunos().removerAluno(nomeCadastrado);
            System.out.println(">>> Limpeza: removido " + nomeCadastrado);
        } catch (Exception e) {
            System.out.println(">>> Limpeza falhou, remova na mão: " + nomeCadastrado + " (" + e.getMessage() + ")");
        }
    }
}