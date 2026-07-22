# Diagrama de Classes - Sistema Academico de Gerenciamento de Entregas de Atividades

O diagrama abaixo esta escrito em Mermaid. Para exportar como imagem, cole o
conteudo do bloco em https://mermaid.live e utilize a opcao de exportar
PNG/SVG, ou use a extensao Mermaid do VS Code.

```mermaid
classDiagram
    class ISistemaAcademico {
        <<interface>>
        +cadastrarAluno(Aluno aluno) void
        +removerAluno(String matricula) void
        +pesquisarAlunoPorMatricula(String matricula) Aluno
        +pesquisarAlunoPorNome(String nome) List~Aluno~
        +cadastrarAtividade(Atividade atividade) void
        +removerAtividade(String codigo) void
        +listarAtividadesPorDisciplina(String disciplina) List~Atividade~
        +registrarEntrega(Entrega entrega) void
        +cancelarEntrega(String idEntrega) void
        +avaliarEntrega(String idEntrega, double nota) void
        +listarEntregasPorAluno(String matricula) List~Entrega~
        +listarEntregasAtrasadas() List~Entrega~
        +calcularMediaAlunoDisciplina(String matricula, String disciplina) double
        +salvarDados(String caminhoArquivo) void
        +recuperarDados(String caminhoArquivo) void
    }

    class SistemaAcademico {
        -Map~String, Aluno~ alunos
        -Map~String, Atividade~ atividades
        -Map~String, Entrega~ entregas
        -GravadorDeDados gravadorDeDados
        +cadastrarAluno(Aluno aluno) void
        +removerAluno(String matricula) void
        +pesquisarAlunoPorMatricula(String matricula) Aluno
        +pesquisarAlunoPorNome(String nome) List~Aluno~
        +cadastrarAtividade(Atividade atividade) void
        +removerAtividade(String codigo) void
        +listarAtividadesPorDisciplina(String disciplina) List~Atividade~
        +registrarEntrega(Entrega entrega) void
        +cancelarEntrega(String idEntrega) void
        +avaliarEntrega(String idEntrega, double nota) void
        +listarEntregasPorAluno(String matricula) List~Entrega~
        +listarEntregasAtrasadas() List~Entrega~
        +calcularMediaAlunoDisciplina(String matricula, String disciplina) double
        +salvarDados(String caminhoArquivo) void
        +recuperarDados(String caminhoArquivo) void
    }

    class Aluno {
        -String matricula
        -String nome
        -String curso
        -String email
        +getMatricula() String
        +getNome() String
        +getCurso() String
        +getEmail() String
    }

    class Atividade {
        -String codigo
        -String titulo
        -String disciplina
        -String professor
        -LocalDateTime prazoEntrega
        +getCodigo() String
        +getTitulo() String
        +getDisciplina() String
        +getProfessor() String
        +getPrazoEntrega() LocalDateTime
    }

    class Entrega {
        -String id
        -String matriculaAluno
        -String codigoAtividade
        -LocalDateTime dataHoraEntrega
        -String conteudo
        -Double nota
        -StatusEntrega status
        +getId() String
        +getMatriculaAluno() String
        +getCodigoAtividade() String
        +getDataHoraEntrega() LocalDateTime
        +getConteudo() String
        +getNota() Double
        +getStatus() StatusEntrega
    }

    class StatusEntrega {
        <<enumeration>>
        ENTREGUE
        ATRASADA
        AVALIADA
    }

    class EntidadeNaoEncontradaException {
        +EntidadeNaoEncontradaException(String mensagem)
    }

    class DadosSistema {
        -Map~String, Aluno~ alunos
        -Map~String, Atividade~ atividades
        -Map~String, Entrega~ entregas
        +getAlunos() Map~String, Aluno~
        +getAtividades() Map~String, Atividade~
        +getEntregas() Map~String, Entrega~
    }

    class GravadorDeDados {
        +gravar(String caminhoArquivo, DadosSistema dados) void
        +recuperar(String caminhoArquivo) DadosSistema
    }

    class SistemaAcademicoGUI {
        -ISistemaAcademico sistema
        -String perfilAtual
        +main(String[] args) void
    }

    ISistemaAcademico <|.. SistemaAcademico
    SistemaAcademico "1" o-- "*" Aluno
    SistemaAcademico "1" o-- "*" Atividade
    SistemaAcademico "1" o-- "*" Entrega
    SistemaAcademico --> GravadorDeDados
    SistemaAcademico ..> EntidadeNaoEncontradaException
    GravadorDeDados ..> DadosSistema
    DadosSistema "1" o-- "*" Aluno
    DadosSistema "1" o-- "*" Atividade
    DadosSistema "1" o-- "*" Entrega
    Entrega --> StatusEntrega
    SistemaAcademicoGUI --> ISistemaAcademico
```
