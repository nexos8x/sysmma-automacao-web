package br.com.sysmma.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;

public class CadastroAlunoPage extends BasePage {
// Dados do aluno
    private final Locator primeiroNome = page.locator("input[name=\"firstname\"]");
    private final Locator sobrenome = page.locator("input[name=\"lastname\"]");
    private final Locator nascimento = page.locator("#dob-person");
    private final Locator cpf = page.locator("#inputDocumentNumber");
    private final Locator rg = page.locator("#inputRg");
    private final Locator nacionalidade = page.locator("#inputNationality");
    private final Locator masculino = page.getByLabel("Masculino");
// Contato
    private final Locator email = page.locator("#inputPersonEmail");
    private final Locator ddiAluno = page.getByLabel("DDI do país").first();
    private final Locator telefone = page.locator("[name=\"inputPhoneNumber\"], #inputPhoneNumber").first();
// Antropometria
    private final Locator peso = page.locator("input[name=\"current_weight\"]");
    private final Locator altura = page.locator("input[name=\"current_height\"]");
// Responsável
    private final Locator nomeResponsavel = page.locator("#responsible_fullname");
    private final Locator emailResponsavel = page.locator("#responsible_email");
    private final Locator telefoneResponsavel = page.locator("[name=\"responsible_phone_number\"], #responsible_phone_number").first();
    private final Locator rgResponsavel = page.locator("#responsible_rg");
    private final Locator cpfResponsavel = page.locator("#responsible_document_number");
    private final Locator nascimentoResponsavel = page.locator("#dob-resp");
// Informações gerais
    private final Locator federacao = page.locator("#federation_id");
    private final Locator graduacao = page.locator("#graduation_id");
// Botões e avisos
    private final Locator botaoSalvar = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Salvar"));
    private final Locator botaoVoltar = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Voltar"));
    private final Locator mensagemSucesso = page.getByText("cadastrado com sucesso");
// Campos inválidos
    private final Locator camposInvalidos = page.locator("form :invalid");

    public void preencherDadosDoAluno(String nome, String sobrenomeAluno, String dataNascimento, String cpfAluno) {
        primeiroNome.fill(nome);
        sobrenome.fill(sobrenomeAluno);
        digitar(nascimento, dataNascimento);
        digitar(cpf, cpfAluno);
        rg.fill("123456789");
        nacionalidade.fill("Brasileira");
        masculino.check();
    }

    public void preencherContato(String emailAluno, String telefoneAluno) {
        email.fill(emailAluno);
        ddiAluno.selectOption(new SelectOption().setLabel("Brasil (+55)"));
        digitar(telefone, telefoneAluno);
    }

    public void preencherAntropometria(String pesoKg, String alturaCm) {
        peso.fill(pesoKg);
        altura.fill(alturaCm);
    }

    public void preencherResponsavel(String nome, String emailResp, String telefoneResp,
                                     String cpfResp, String dataNascimento) {
        nomeResponsavel.fill(nome);
        emailResponsavel.fill(emailResp);
        digitar(telefoneResponsavel, telefoneResp);
        rgResponsavel.fill("987654321");
        digitar(cpfResponsavel, cpfResp);
        digitar(nascimentoResponsavel, dataNascimento);
    }

// 1ª graduação válida da lista (pula o "Selecione")
    public void escolherPrimeiraGraduacao() {
        String valor = graduacao.locator("option:not([value=''])").first().getAttribute("value");
        graduacao.selectOption(valor);
    }

// Campo com máscara: digita devagar, confere e tenta de novo se a máscara perder alguma tecla
    private void digitar(Locator campo, String texto) {
        String esperado = texto.replaceAll("\\D", "");
        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            campo.click();
            campo.press("Control+A");
            campo.press("Delete");
            campo.pressSequentially(texto, new Locator.PressSequentiallyOptions().setDelay(100));
            if (campo.inputValue().replaceAll("\\D", "").equals(esperado)) return;
            page.waitForTimeout(300); // dá um respiro pra máscara antes de tentar de novo
        }
        throw new AssertionError("Campo ficou com '" + campo.inputValue() + "', esperado '" + texto + "'");
    }

    // Troca um campo depois de preencher tudo certo
    public void trocarTelefone(String numero) { digitar(telefone, numero); }

    public void trocarCpf(String numero) { digitar(cpf, numero); }

    public void trocarNascimentoResponsavel(String data) { digitar(nascimentoResponsavel, data); }

// Pergunta ao navegador se o telefone ficou inválido
    public boolean telefoneInvalido() {
        return (Boolean) telefone.evaluate("el => !el.validity.valid");
    }

    public Locator primeiroNome() { return primeiroNome; }

    public Locator federacao() { return federacao; }

    public Locator mensagemSucesso() { return mensagemSucesso; }

    public void salvar() { botaoSalvar.click(); }

    public void voltar() { botaoVoltar.click(); }

    public int quantidadeDeCamposInvalidos() { return camposInvalidos.count(); }

    private final Locator mensagemAlterado = page.getByText("alterado com sucesso");

    public void alterarAltura(String alturaCm) { altura.fill(alturaCm); }

    public Locator altura() { return altura; }

    public Locator mensagemAlterado() { return mensagemAlterado; }

// Estresse: troca o campo sem conferir (o valor pode ser recusado de propósito)
    public void trocarPrimeiroNome(String valor) { primeiroNome.fill(valor); }

    public void trocarNascimentoAluno(String data) { digitarLivre(nascimento, data); }

// Estresse bloco 2: CPF, RG, e-mail e telefone
    public void trocarCpfSemConferir(String valor) { digitarLivre(cpf, valor); }

    public void trocarTelefoneSemConferir(String valor) { digitarLivre(telefone, valor); }

    public void trocarRg(String valor) { rg.fill(valor); }

    public void trocarEmail(String valor) { email.fill(valor); }

    public Locator cpf() { return cpf; }

    public Locator telefone() { return telefone; }

// Estresse bloco 3: digita tecla por tecla -> o campo decide o que fica
    public void trocarPesoSemConferir(String valor) { digitarLivre(peso, valor); }

    public void trocarAlturaSemConferir(String valor) { digitarLivre(altura, valor); }

    public Locator peso() { return peso; }

// Digita como uma pessoa, sem exigir que o campo aceite tudo
    private void digitarLivre(Locator campo, String texto) {
        campo.click();
        campo.press("Control+A");
        campo.press("Delete");
        campo.pressSequentially(texto, new Locator.PressSequentiallyOptions().setDelay(100));
    }

}