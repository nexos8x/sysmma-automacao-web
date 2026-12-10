# language: pt
@login
Funcionalidade: Login no SYSMMA

  Contexto:
    Dado que estou na tela de login

  @valido
  Cenário: Login com credenciais válidas
    Quando faço login com credenciais válidas
    Então devo ver o painel do sistema

  @invalido
  Cenário: Login com senha incorreta
    Quando faço login com o e-mail válido e a senha "senhaErrada123"
    Então devo ver a mensagem "Usuário ou senha incorretos"

  @invalido
  Cenário: Login com e-mail não cadastrado
    Quando faço login com e-mail "qa.naoexiste@teste.com" e senha "senha123"
    Então devo ver a mensagem "Usuário inválido"

  @sair
  Cenário: Sair do sistema
    Quando faço login com credenciais válidas
    E saio do sistema
    Então devo voltar para a tela de login