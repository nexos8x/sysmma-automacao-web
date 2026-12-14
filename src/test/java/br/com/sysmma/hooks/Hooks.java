package br.com.sysmma.hooks;

import br.com.sysmma.utils.PlaywrightFactory;
import io.cucumber.java.*;

public class Hooks {
    @Before
    public void setUp() { PlaywrightFactory.start(); }

// Print na falha (sem travar se a página estiver lenta)
    @After(order = 30000)
    public void tirarPrintSeFalhou(Scenario scenario) {
        if (scenario.isFailed() && PlaywrightFactory.getPage() != null) {
            try {
                byte[] png = PlaywrightFactory.getPage().screenshot();
                scenario.attach(png, "image/png", "falha");
            } catch (Exception e) {
                System.out.println(">>> Não consegui tirar o print: " + e.getMessage());
            }
        }
    }

    @After(order = 0)
    public void fechar() { PlaywrightFactory.quit(); }
}