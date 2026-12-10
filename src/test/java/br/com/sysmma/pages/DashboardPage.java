package br.com.sysmma.pages;

import br.com.sysmma.utils.ConfigReader;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class DashboardPage extends BasePage {
    private final Locator menuUsuario = page.getByRole(AriaRole.BUTTON,
            new Page.GetByRoleOptions().setName(ConfigReader.get("usuario.nome")));
    private final Locator linkSair = page.getByRole(AriaRole.LINK,
            new Page.GetByRoleOptions().setName("Sair"));

    public Locator menuUsuario() { return menuUsuario; }

    public void sair() {
        menuUsuario.click();
        linkSair.click();
    }
}