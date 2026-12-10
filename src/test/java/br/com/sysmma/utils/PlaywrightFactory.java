package br.com.sysmma.utils;

import com.microsoft.playwright.*;

public class PlaywrightFactory {
    private static Playwright playwright;
    private static Browser browser;
    private static BrowserContext context;
    private static Page page;

    public static void start() {
        playwright = Playwright.create();
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless"));
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1366, 768));
        page = context.newPage();
        page.setDefaultTimeout(Double.parseDouble(ConfigReader.get("timeout")));
    }

    public static Page getPage() { return page; }

    public static void quit() {
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}