package br.com.sysmma.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class CadastroAlunoPage extends BasePage {
    private final Locator primeiroNome = page.locator("input[name=\"firstname\"]");
    private final Locator federacao = page.locator("#federation_id");
    private final Locator botaoSalvar = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Salvar"));
    private final Locator botaoVoltar = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Voltar"));
// Campos que o navegador marcou como inválidos (obrigatório vazio, formato errado...)
    private final Locator camposInvalidos = page.locator("form :invalid");

    public Locator primeiroNome() { return primeiroNome; }

    public Locator federacao() { return federacao; }

    public void salvar() { botaoSalvar.click(); }

    public void voltar() { botaoVoltar.click(); }

    public int quantidadeDeCamposInvalidos() { return camposInvalidos.count(); }
}