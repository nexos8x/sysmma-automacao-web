package br.com.sysmma.steps;

import br.com.sysmma.pages.DashboardPage;
import br.com.sysmma.pages.LoginPage;
import br.com.sysmma.utils.ConfigReader;
import br.com.sysmma.utils.PlaywrightFactory;
import io.cucumber.java.pt.*;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginSteps {

    private LoginPage login() { return new LoginPage(); }
    private DashboardPage dashboard() { return new DashboardPage(); }

    @Dado("que estou na tela de login")
    public void abrirLogin() { login().abrir(); }

    @Dado("que estou logado no sistema")
    public void estouLogado() {
        login().abrir();
        loginValido();
        assertThat(dashboard().menuUsuario()).isVisible();
    }

    @Quando("faço login com credenciais válidas")
    public void loginValido() {
        login().entrar(ConfigReader.get("login.usuario"), ConfigReader.get("login.senha"));
    }

    @Quando("faço login com o e-mail válido e a senha {string}")
    public void loginSenhaErrada(String senha) {
        login().entrar(ConfigReader.get("login.usuario"), senha);
    }

    @Quando("faço login com e-mail {string} e senha {string}")
    public void loginCom(String email, String senha) { login().entrar(email, senha); }

    @Quando("digito a senha {string}")
    public void digitarSenha(String senha) { login().digitarSenha(senha); }

    @Quando("acesso a página {string} sem estar logado")
    public void acessarSemLogin(String caminho) { login().acessar(caminho); }

    @Quando("saio do sistema")
    public void sair() { dashboard().sair(); }

    @Então("devo ver o painel do sistema")
    public void verPainel() {
        assertThat(PlaywrightFactory.getPage()).not().hasURL(Pattern.compile(".*/login.*"));
        assertThat(dashboard().menuUsuario()).isVisible();
    }

    @Então("devo ver a mensagem {string}")
    public void verMensagem(String mensagem) {
        assertThat(PlaywrightFactory.getPage().getByText(mensagem)).isVisible();
    }

    @Então("devo voltar para a tela de login")
    public void voltouAoLogin() { assertThat(login().campoEmail()).isVisible(); }

    @Então("a senha deve ficar escondida")
    public void senhaEscondida() {
        assertThat(login().campoSenha()).hasAttribute("type", "password");
    }
}