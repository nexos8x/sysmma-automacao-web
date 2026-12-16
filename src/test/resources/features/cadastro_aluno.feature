# language: pt
@cadastro-aluno
Funcionalidade: Cadastro de aluno

  Contexto:
    Dado que estou logado no sistema
    E abro a lista de alunos

  Cenário: Cadastrar aluno menor de idade com responsável
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista