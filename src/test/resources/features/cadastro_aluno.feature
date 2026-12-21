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

  # ---------- Estresse bloco 2: CPF, RG, e-mail e telefone ----------

  @estresse @cpf
  Cenário: CPF não aceita letras
    Quando abro o cadastro de aluno
    E digito no CPF do aluno "abc123"
    Então o CPF do aluno deve ficar só com números

  @estresse @cpf
  Esquema do Cenário: CPF inválido é recusado: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E digito no CPF do aluno "<cpf>"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

    Exemplos:
      | caso                    | cpf         |
      | todos os dígitos iguais | 11111111111 |
      | incompleto              | 123456      |

  @estresse @rg
  Cenário: RG com sigla de estado é aceito
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o RG do aluno para "MG-12.345.678"
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos

  @estresse @email
  Esquema do Cenário: E-mail inválido é recusado: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o e-mail do aluno para "<email>"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

    Exemplos:
      | caso                  | email                |
      | sem arroba            | qa.aluno.example.com |
      | sem domínio           | qa.aluno@            |
      | com espaço            | qa aluno@example.com |
      | sem nome antes do @   | @example.com         |

  @estresse @email
  Cenário: E-mail em letras maiúsculas é aceito
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o e-mail do aluno para letras maiúsculas
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos

  @estresse @telefone
  Cenário: Telefone não aceita letras
    Quando abro o cadastro de aluno
    E digito no telefone do aluno "abc51999990000"
    Então o telefone do aluno deve ficar só com números

  @estresse @telefone
  Cenário: Telefone fixo com 10 dígitos é aceito
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E troco o telefone do aluno para "5133334444"
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos

  @estresse @telefone @bug
  Cenário: Telefone com DDD 00 é recusado
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E digito no telefone do aluno "00999990000"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

  # ---------- Estresse bloco 3: peso, altura e responsável ----------

  @estresse @peso
  Cenário: Peso não aceita sinal de menos nem letras
    Quando abro o cadastro de aluno
    E digito no peso do aluno "-50abc"
    Então o peso do aluno deve ficar "50"

  @estresse @peso @bug
  Cenário: Peso com vírgula não vira outro número
    Quando abro o cadastro de aluno
    E digito no peso do aluno "72,5"
    Então o peso do aluno não deve ficar "725"

  @estresse @peso
  Esquema do Cenário: Peso impossível é recusado: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E digito no peso do aluno "<peso>"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

    @bug
    Exemplos:
      | caso     | peso |
      | zero     | 0    |
      | absurdo  | 999  |

  @estresse @altura
  Esquema do Cenário: Altura impossível é recusada: <caso>
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade com responsável
    E digito na altura do aluno "<altura>"
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

    Exemplos:
      | caso     | altura |
      | absurda  | 99999  |

    @bug
    Exemplos:
      | caso     | altura |
      | zero     | 0      |

  @estresse @responsavel
  Cenário: Adulto sem responsável é cadastrado
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno adulto sem responsável
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos

  @estresse @responsavel
  Cenário: Menor sem responsável é recusado
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno menor de idade sem responsável
    E salvo o cadastro
    Então o aluno não deve ser cadastrado

  @estresse @responsavel
  Cenário: Aluno que faz 18 anos hoje não precisa de responsável
    Quando abro o cadastro de aluno
    E preencho o cadastro de um aluno que faz 18 anos hoje sem responsável
    E salvo o cadastro
    Então devo ver a mensagem de aluno cadastrado com sucesso
    E o aluno cadastrado deve aparecer na lista
    Quando removo o aluno cadastrado
    Então o aluno cadastrado não deve aparecer na lista de ativos