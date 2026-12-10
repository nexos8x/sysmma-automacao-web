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

  @vazio
  Esquema do Cenário: Login com campo obrigatório vazio
    Quando faço login com e-mail "<email>" e senha "<senha>"
    Então devo ver a mensagem "<mensagem>"

    Exemplos:
      | email                  | senha    | mensagem                  |
      |                        |          | Preencha o campo email    |
      |                        |          | Preencha o campo password |
      | qa.naoexiste@teste.com |          | Preencha o campo password |
      |                        | senha123 | Preencha o campo email    |

  @seguranca
  Cenário: Senha digitada fica escondida
    Quando digito a senha "senha123"
    Então a senha deve ficar escondida

  @seguranca
  Cenário: Acessar página interna sem estar logado
    Quando acesso a página "/dashboard" sem estar logado
    Então devo ver a mensagem "Necessário fazer login para acessar essa área"
    E devo voltar para a tela de login