package br.com.sysmma.pages;

import br.com.sysmma.utils.ConfigReader;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;

public class LoginPage extends BasePage {
    private final Locator campoEmail = page.getByPlaceholder("Digite seu e-mail");
    private final Locator campoSenha = page.getByPlaceholder("Digite sua senha");
    private final Locator botaoEntrar = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Entrar"));

    public void abrir() { acessar("/login"); }

// Espera só o HTML, não imagens/fontes
    public void acessar(String caminho) {
        page.navigate(ConfigReader.get("base.url") + caminho,
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
    }

    public void entrar(String email, String senha) {
        campoEmail.fill(email);
        campoSenha.fill(senha);
        botaoEntrar.click();
    }

    public void digitarSenha(String senha) { campoSenha.fill(senha); }

    public Locator campoEmail() { return campoEmail; }

    public Locator campoSenha() { return campoSenha; }
}