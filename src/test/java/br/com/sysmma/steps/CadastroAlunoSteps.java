package br.com.sysmma.steps;

import br.com.sysmma.pages.AlunosPage;
import br.com.sysmma.pages.CadastroAlunoPage;
import br.com.sysmma.utils.GeradorDados;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cucumber.java.pt.*;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CadastroAlunoSteps {
// Nome único do aluno criado (pra achar e apagar depois)
    private String nomeCadastrado;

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
}