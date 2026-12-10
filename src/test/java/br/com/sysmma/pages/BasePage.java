package br.com.sysmma.pages;

import br.com.sysmma.utils.PlaywrightFactory;
import com.microsoft.playwright.Page;

public abstract class BasePage {
    protected final Page page = PlaywrightFactory.getPage();
}