package br.com.sysmma.utils;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

import java.nio.file.Paths;

public class PlaywrightFactory {
    private static Playwright playwright;
    private static Browser browser;
    private static BrowserContext context;
    private static Page page;

    public static void start() {
        playwright = Playwright.create();
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless"));
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));

        int largura = Integer.parseInt(ConfigReader.get("viewport.largura"));
        int altura = Integer.parseInt(ConfigReader.get("viewport.altura"));
        Browser.NewContextOptions opcoes = new Browser.NewContextOptions().setViewportSize(largura, altura);

        if (Boolean.parseBoolean(ConfigReader.get("gravar.video"))) {
            opcoes.setRecordVideoDir(Paths.get("target/videos"));
            opcoes.setRecordVideoSize(largura, altura);
        }
        context = browser.newContext(opcoes);

        page = context.newPage();
        double timeout = Double.parseDouble(ConfigReader.get("timeout"));
        page.setDefaultTimeout(timeout);
        page.setDefaultNavigationTimeout(timeout * 2); // abrir página: 30 s
        PlaywrightAssertions.setDefaultAssertionTimeout(timeout);
    }

    public static Page getPage() { return page; }

    public static void quit() {
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}