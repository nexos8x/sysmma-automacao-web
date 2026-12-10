package br.com.sysmma.pages;

import br.com.sysmma.utils.ConfigReader;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage extends BasePage {
    private final Locator campoEmail = page.getByPlaceholder("Digite seu e-mail");
    private final Locator campoSenha = page.getByPlaceholder("Digite sua senha");
    private final Locator botaoEntrar = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName("Entrar"));

    public void abrir() {
        page.navigate(ConfigReader.get("base.url") + "/login");
    }

    public void entrar(String email, String senha) {
        campoEmail.fill(email);
        campoSenha.fill(senha);
        botaoEntrar.click();
    }

    public Locator campoEmail() { return campoEmail; }
}