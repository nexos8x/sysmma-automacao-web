package br.com.sysmma.pages;

import br.com.sysmma.utils.ConfigReader;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.WaitUntilState;
import com.microsoft.playwright.options.WaitUntilState;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class AlunosPage extends BasePage {
    private final Locator campoBuscar = page.getByLabel("Buscar",
            new Page.GetByLabelOptions().setExact(true));
// Linhas da aba Ativos
    private final Locator linhas = page.locator("#datatable tbody tr");
// 0 = Aluno, 1 = Registro, 2 = Graduação, 3 = Adicionado em
    private final Locator titulos = page.locator("#datatable thead th");
    private final Locator botaoCadastrar = page.getByRole(AriaRole.LINK,
            new Page.GetByRoleOptions().setName("Cadastrar Aluno"));

// Abre direto pela URL (só o HTML)
    public void abrirDireto() {
        page.navigate(ConfigReader.get("base.url") + "/academy/" + ConfigReader.get("academia.id") + "/students",
                new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
        esperarTabelaPronta();
    }

// GESTÃO ESCOLA -> Cadastros -> Escolas -> Alunos
    public void abrirPeloMenu() {
        Locator itemCadastros = itemDoMenu("Cadastros", "Escolas");
        rolarEClicar(itemCadastros.locator(":scope > a"));

        rolarEClicar(itemCadastros.getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName(nomeExato("Escolas"))));

// Alunos fica na página de Escolas
// Várias escolas têm botão "Alunos" -> clica no da nossa escola pelo id
        page.locator("a[href$='/academy/" + ConfigReader.get("academia.id") + "/students']").click();

        esperarTabelaPronta();
    }


    private void esperarTabelaPronta() {
        linhas.first().waitFor();
        campoBuscar.waitFor();
    }

    private void rolarEClicar(Locator link) {
        rolarMenuAteAparecer(link);
        link.click();
    }

// Rola o menu com a rodinha até o link aparecer
    private void rolarMenuAteAparecer(Locator link) {
        double alturaTela = page.viewportSize().height;
        double topoUtil = 70; // abaixo da barra do topo
        for (int tentativa = 0; tentativa < 25; tentativa++) {
            BoundingBox caixa = link.boundingBox();
            if (caixa != null && caixa.y >= topoUtil && caixa.y + caixa.height <= alturaTela) {
                return; // visível
            }
            double passo = (caixa != null && caixa.y < topoUtil) ? -200 : 200;
            page.mouse().move(120, alturaTela / 2); // mouse no menu
            page.mouse().wheel(0, passo);
            page.waitForTimeout(250); // animação
        }
    }


    private Locator itemDoMenu(String nome, String filho) {
        return page.locator("li")
                .filter(new Locator.FilterOptions().setHas(linkDoMenu(nome)))
                .filter(new Locator.FilterOptions().setHas(linkDoMenu(filho)))
                .last();
    }

// Acha o link mesmo com o submenu fechado
    private Locator linkDoMenu(String nome) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions()
                .setName(nomeExato(nome))
                .setIncludeHidden(true));
    }

// Nome exato, ignorando ícones
    private Pattern nomeExato(String nome) {
        return Pattern.compile("^\\W*" + nome + "\\W*$");
    }

    public Locator campoBuscar() { return campoBuscar; }

    public void buscar(String termo) { campoBuscar.fill(termo); }

    public void limparBusca() { campoBuscar.fill(""); }

    public String textoDaCelula(int linha, int coluna) {
        return linhas.nth(linha).locator("td").nth(coluna).innerText().trim();
    }

    public Locator primeiraLinha() { return linhas.first(); }

    public int quantidadeDeLinhas() { return linhas.count(); }

    public List<String> textosDasLinhas() { return linhas.allInnerTexts(); }

    public List<String> nomesExibidos() { return valoresDaColuna(0); }

// Clica pela posição da coluna
    public void clicarNoTitulo(int coluna) { titulos.nth(coluna).click(); }

// Textos de uma coluna
    public List<String> valoresDaColuna(int coluna) {
        List<String> valores = new ArrayList<>();
        for (String texto : linhas.locator("td:nth-child(" + (coluna + 1) + ")").allInnerTexts()) {
            valores.add(texto.trim());
        }
        return valores;
    }

    public void abrirCadastro() { botaoCadastrar.click(); }

// X do navegador: clica na ponta direita do Buscar
    public void clicarNoXDaBusca() {
        BoundingBox caixa = campoBuscar.boundingBox();
        campoBuscar.click(new Locator.ClickOptions().setPosition(caixa.width - 12, caixa.height / 2));
    }

    // Remover aluno = cancela a matrícula (abre um confirm do navegador -> aceita)
    public void removerAluno(String nome) {
        buscar(nome);
        Locator linha = linhas.filter(new Locator.FilterOptions().setHasText(nome));
        page.onceDialog(dialogo -> dialogo.accept());
        linha.getByText("Remover aluno").click();
        page.waitForLoadState();
    }

// Lápis da linha: o único link que termina com /edit
    public void abrirEdicao(String nome) {
        buscar(nome);
        Locator linha = linhas.filter(new Locator.FilterOptions().setHasText(nome));
        linha.locator("a[href$='/edit']").click();
    }
}