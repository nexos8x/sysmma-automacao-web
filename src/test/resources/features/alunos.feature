# language: pt
@alunos
Funcionalidade: Alunos da academia

  Contexto:
    Dado que estou logado no sistema
    E abro a lista de alunos

  @navegacao
  Cenário: Chegar na lista de alunos pelo menu
    Dado abro a lista de alunos pelo menu
    Então a lista de alunos deve ser exibida

  @busca
  Cenário: Buscar aluno pelo nome
    Quando busco pelo nome do primeiro aluno da lista
    Então todos os alunos exibidos devem conter o termo buscado

  @busca
  Cenário: Buscar por parte do nome em minúsculas
    Quando busco por parte do nome do primeiro aluno em minúsculas
    Então todos os alunos exibidos devem conter o termo buscado

  @busca
  Cenário: Buscar pelo número de registro
    Quando busco pelo número de registro do primeiro aluno
    Então todos os alunos exibidos devem conter o termo buscado

  @busca
  Cenário: Apagar a busca mostra a lista inteira de novo
    Quando busco pelo nome do primeiro aluno da lista
    E apago o texto da busca
    Então a lista deve voltar a mostrar todos os alunos

  @busca
  Cenário: Buscar aluno que não existe
    Quando busco por "zzqa-nao-existe"
    Então devo ver a mensagem "No matching records found"

  @ordenacao @bug
  Cenário: A lista de alunos vem em ordem alfabética
    Então os nomes devem estar em ordem alfabética

  @ordenacao
  Esquema do Cenário: Ordenar a lista clicando no título "<coluna>"
    Quando clico no título da coluna "<coluna>"
    Então a coluna "<coluna>" deve estar ordenada
    Quando clico no título da coluna "<coluna>"
    Então a coluna "<coluna>" deve inverter a ordem

    
    Exemplos:
      | coluna             |
      | Número de registro |
      | Graduação          |

    @bug
    Exemplos:
      | coluna        |
      | Aluno         |
      | Adicionado em |

  @cadastro
  Cenário: Abrir o formulário de cadastro
    Quando abro o cadastro de aluno
    Então devo ver o formulário de cadastro

  @cadastro
  Cenário: Salvar com o formulário vazio não envia o cadastro
    Quando abro o cadastro de aluno
    E clico em salvar sem preencher nada
    Então o cadastro não deve ser enviado

  @cadastro
  Cenário: Federação já vem preenchida
    Quando abro o cadastro de aluno
    Então a federação deve vir preenchida

  @cadastro @bug
  Cenário: Voltar do cadastro para a lista
    Quando abro o cadastro de aluno
    E clico em voltar
    Então devo voltar para a lista de alunos

  @busca @bug
  Cenário: Botão X limpa a busca
    Quando busco pelo nome do primeiro aluno da lista
    E clico no X do campo Buscar
    Então o campo Buscar deve ficar vazio
    E a lista deve voltar a mostrar todos os alunos