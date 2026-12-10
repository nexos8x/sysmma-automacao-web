package br.com.sysmma.hooks;

import br.com.sysmma.utils.PlaywrightFactory;
import io.cucumber.java.*;

public class Hooks {
    @Before
    public void setUp() { PlaywrightFactory.start(); }

    @After(order = 30000)
    public void tirarPrintSeFalhou(Scenario scenario) {
        if (scenario.isFailed() && PlaywrightFactory.getPage() != null) {
            byte[] png = PlaywrightFactory.getPage().screenshot();
            scenario.attach(png, "image/png", "falha");
        }
    }

    @After(order = 0)
    public void fechar() { PlaywrightFactory.quit(); }
}