# language: pt
@cadastro-aluno
Funcionalidade: Cadastro de aluno

  Contexto:
    Dado que estou logado no sistema
    E abro a lista de alunos

  Cenário: Cadastrar e remover aluno menor de idade
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos

  Cenário: Editar a altura de um aluno
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    Quando abro a edição do aluno cadastrado
    E altero a altura para "160" cm
    E salvo o cadastro
    Então devo ver a mensagem de aluno alterado com sucesso
    E a altura do aluno deve ser "160" cm
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos