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

  @formulario @bug
  Cenário: Celular de 11 dígitos sem o 9 na frente é recusado
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o telefone do aluno para "51896361212"
    E salvo o cadastro
    Então o telefone do aluno deve ficar inválido
    E o aluno não deve ser cadastrado

  @formulario @bug
  Cenário: Aviso do celular inválido aparece na tela
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o telefone do aluno para "51896361212"
    E salvo o cadastro
    Então devo ver a mensagem "Informe o DDD e o número"

  @formulario
  Cenário: CPF inválido é recusado
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o CPF do aluno para "08563259854"
    E salvo o cadastro
    Então devo ver a mensagem "CPF inválido"
    E o aluno não deve ser cadastrado

  @formulario
  Cenário: Data de nascimento do responsável impossível é recusada
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco a data de nascimento do responsável para "25362001"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

  @formulario @bug
  Cenário: Erro da data do responsável aparece em português
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco a data de nascimento do responsável para "25362001"
    E salvo o cadastro
    Então não devo ver a mensagem "does not match the format"

  @estresse
  Esquema do Cenário: Primeiro nome inválido é recusado: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o primeiro nome do aluno para "<valor>"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

    Exemplos:
      | caso       | valor     |
      | vazio      | [vazio]   |
      | só espaços | [espaços] |

    @bug
    Exemplos:
      | caso        | valor |
      | só números  | 12345 |
      | só símbolos | @#$%  |

  @estresse
  Esquema do Cenário: Primeiro nome com caracteres de nomes reais é aceito: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o primeiro nome do aluno para "<valor>"
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos

    Exemplos:
      | caso               | valor        |
      | acento e apóstrofo | JOÃO D'ÁVILA |
      | hífen              | ANA-MARIA    |

  @estresse
  Esquema do Cenário: Data de nascimento inválida é recusada: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco a data de nascimento do aluno para "<data>"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

    Exemplos:
      | caso      | data     |
      | no futuro | 01012030 |
      | ano 1800  | 01011800 |

    @bug
    Exemplos:
      | caso            | data     |
      | 31 de fevereiro | 31022015 |