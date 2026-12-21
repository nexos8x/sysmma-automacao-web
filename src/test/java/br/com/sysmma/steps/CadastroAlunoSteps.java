package br.com.sysmma.steps;

import br.com.sysmma.pages.AlunosPage;
import br.com.sysmma.pages.CadastroAlunoPage;
import br.com.sysmma.utils.GeradorDados;
import br.com.sysmma.utils.PlaywrightFactory;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.LoadState;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.cucumber.java.pt.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CadastroAlunoSteps {
// Carimbo único (data-hora) no sobrenome -> busca, confere e remove por ele
    private String carimbo;
    private boolean removido = false;

// Só números e a pontuação da máscara -> nenhuma letra
    private static final Pattern SO_NUMEROS = Pattern.compile("^[\\d().\\s-]+$");

    private AlunosPage alunos() { return new AlunosPage(); }
    private CadastroAlunoPage cadastro() { return new CadastroAlunoPage(); }

// Parte comum a todo cadastro: dados, contato e antropometria
    private void preencherBase(String dataNascimento) {
        carimbo = GeradorDados.carimbo();
        String cpfAluno = GeradorDados.cpf();
// E-mail único -> o site não aceita e-mail repetido
        String emailAluno = "qa.aluno." + carimbo + "@example.com";
        System.out.println(">>> Aluno de teste: QA AUTO " + carimbo + " | CPF aluno: " + cpfAluno);

        cadastro().preencherDadosDoAluno("QA AUTO", carimbo, dataNascimento, cpfAluno);
        cadastro().preencherContato(emailAluno, "51999990000");
        cadastro().preencherAntropometria("50", "150");
    }

// Menor de idade -> responsável obrigatório
    @Quando("preencho o cadastro de um aluno menor de idade com responsável")
    public void preencherMenor() {
        preencherBase("03032015");
        String cpfResponsavel = GeradorDados.cpf();
        String emailResponsavel = "qa.responsavel." + carimbo + "@example.com";
        System.out.println(">>> CPF responsável: " + cpfResponsavel);

        cadastro().preencherResponsavel("QA Responsavel", emailResponsavel,
                "51999990001", cpfResponsavel, "25121990");
        cadastro().escolherPrimeiraGraduacao();
    }

// Estresse bloco 3: cadastro sem preencher o responsável
    @Quando("preencho o cadastro de um aluno adulto sem responsável")
    public void preencherAdulto() {
        preencherBase("01011990");
        cadastro().escolherPrimeiraGraduacao();
    }

    @Quando("preencho o cadastro de um aluno menor de idade sem responsável")
    public void preencherMenorSemResponsavel() {
        preencherBase("03032015");
        cadastro().escolherPrimeiraGraduacao();
    }

// Limite: faz 18 anos hoje -> já é adulto (data calculada no dia do teste)
    @Quando("preencho o cadastro de um aluno que faz 18 anos hoje sem responsável")
    public void preencherFaz18Hoje() {
        String data = LocalDate.now().minusYears(18).format(DateTimeFormatter.ofPattern("ddMMyyyy"));
        preencherBase(data);
        cadastro().escolherPrimeiraGraduacao();
    }

    @Quando("salvo o cadastro")
    public void salvar() { cadastro().salvar(); }

    @Então("devo ver a mensagem de aluno cadastrado com sucesso")
    public void verSucesso() { assertThat(cadastro().mensagemSucesso()).isVisible(); }

// Volta pra lista, busca pelo carimbo e confere
    @Então("o aluno cadastrado deve aparecer na lista")
    public void alunoNaLista() {
        alunos().abrirDireto();
        alunos().buscar(carimbo);
        assertThat(alunos().primeiraLinha()).containsText(carimbo,
                new LocatorAssertions.ContainsTextOptions().setIgnoreCase(true));
    }

    @Quando("removo o aluno cadastrado")
    public void removerAluno() {
        alunos().abrirDireto();
        alunos().removerAluno(carimbo);
        removido = true;
    }

// Depois de remover, a busca nos Ativos não acha mais
    @Então("o aluno cadastrado não deve aparecer na lista de ativos")
    public void alunoSaiuDaLista() { alunoNaoCadastrado(); }

// Não salvou = o carimbo não aparece na lista
    @Então("o aluno não deve ser cadastrado")
    public void alunoNaoCadastrado() {
        alunos().abrirDireto();
        alunos().buscar(carimbo);
        assertThat(alunos().primeiraLinha()).containsText("No matching records found");
    }

// Edição
    @Quando("abro a edição do aluno cadastrado")
    public void abrirEdicao() {
        alunos().abrirDireto();
        alunos().abrirEdicao(carimbo);
        assertThat(cadastro().primeiroNome()).isVisible();
    }

    @Quando("altero a altura para {string} cm")
    public void alterarAltura(String alturaCm) { cadastro().alterarAltura(alturaCm); }

// Salvar da edição às vezes demora -> espera até 30 s
    @Então("devo ver a mensagem de aluno alterado com sucesso")
    public void verAlterado() {
        assertThat(cadastro().mensagemAlterado()).isVisible(
                new LocatorAssertions.IsVisibleOptions().setTimeout(30000));
    }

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

// Espera a página responder e confere que o texto NÃO aparece
    @Então("não devo ver a mensagem {string}")
    public void naoVerMensagem(String mensagem) {
        Page page = PlaywrightFactory.getPage();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(page.getByText(mensagem)).not().isVisible();
    }

// Estresse: valores extremos
    @Quando("troco o primeiro nome do aluno para {string}")
    public void trocarPrimeiroNome(String valor) { cadastro().trocarPrimeiroNome(traduzir(valor)); }

    @Quando("troco a data de nascimento do aluno para {string}")
    public void trocarNascimentoAluno(String data) { cadastro().trocarNascimentoAluno(traduzir(data)); }

// Estresse bloco 2: digita sem conferir -> a máscara decide o que fica
    @Quando("digito no CPF do aluno {string}")
    public void digitarCpf(String valor) { cadastro().trocarCpfSemConferir(valor); }

    @Quando("digito no telefone do aluno {string}")
    public void digitarTelefone(String valor) { cadastro().trocarTelefoneSemConferir(valor); }

    @Então("o CPF do aluno deve ficar só com números")
    public void cpfSoNumeros() { assertThat(cadastro().cpf()).hasValue(SO_NUMEROS); }

    @Então("o telefone do aluno deve ficar só com números")
    public void telefoneSoNumeros() { assertThat(cadastro().telefone()).hasValue(SO_NUMEROS); }

    @Quando("troco o RG do aluno para {string}")
    public void trocarRg(String valor) { cadastro().trocarRg(traduzir(valor)); }

    @Quando("troco o e-mail do aluno para {string}")
    public void trocarEmail(String valor) { cadastro().trocarEmail(traduzir(valor)); }

// Mesmo e-mail único, só que em maiúsculas
    @Quando("troco o e-mail do aluno para letras maiúsculas")
    public void trocarEmailMaiusculo() {
        cadastro().trocarEmail(("qa.aluno." + carimbo + "@example.com").toUpperCase());
    }

// Estresse bloco 3: peso e altura
    @Quando("digito no peso do aluno {string}")
    public void digitarPeso(String valor) { cadastro().trocarPesoSemConferir(valor); }

    @Quando("digito na altura do aluno {string}")
    public void digitarAltura(String valor) { cadastro().trocarAlturaSemConferir(valor); }

    @Então("o peso do aluno deve ficar {string}")
    public void pesoFicou(String valor) { assertThat(cadastro().peso()).hasValue(valor); }

    @Então("o peso do aluno não deve ficar {string}")
    public void pesoNaoFicou(String valor) { assertThat(cadastro().peso()).not().hasValue(valor); }

// O Cucumber apaga espaços das pontas -> códigos na tabela viram o valor real
    private String traduzir(String valor) {
        switch (valor) {
            case "[vazio]": return "";
            case "[espaços]": return "     ";
            default: return valor;
        }
    }

// Se o teste falhou depois de criar o aluno -> remove pra não acumular
    @After(value = "@cadastro-aluno", order = 20000)
    public void limparSeFalhou(Scenario scenario) {
        if (!scenario.isFailed() || carimbo == null || removido) return;
        try {
            alunos().abrirDireto();
            alunos().buscar(carimbo);
            if (alunos().quantidadeDeLinhas() > 0
                    && !alunos().primeiraLinha().innerText().contains("No matching")) {
                alunos().removerAluno(carimbo);
                System.out.println(">>> Limpeza: removido o aluno " + carimbo);
            }
        } catch (Exception e) {
            System.out.println(">>> Limpeza falhou, remova na mão o aluno " + carimbo + " (" + e.getMessage() + ")");
        }
    }
}