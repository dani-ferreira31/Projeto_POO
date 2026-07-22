# Sistema Academico de Gerenciamento de Entregas de Atividades

Sistema desktop desenvolvido em Java com Swing para a disciplina de
Programacao Orientada a Objetos (Licenciatura em Computacao). O sistema
permite cadastrar alunos e atividades, registrar entregas, avaliar entregas
e acompanhar prazos, com persistencia simples em arquivo binario.

## Objetivo

Demonstrar, em um projeto pratico, os conceitos centrais de POO: classes e
objetos, encapsulamento, interfaces (padrao Facade), colecoes (`Map`),
Streams, tratamento de excecoes (inclusive uma excecao customizada) e
persistencia de objetos com serializacao Java.

## Principais funcionalidades

- Cadastro, remocao e pesquisa de alunos (por matricula e por nome)
- Cadastro, remocao e listagem de atividades por disciplina
- Registro de entregas de atividades, com deteccao automatica de atraso
- Cancelamento e avaliacao de entregas
- Listagem de entregas por aluno e de entregas atrasadas
- Calculo da media de um aluno em uma disciplina
- Persistencia dos dados em arquivo (salvar/recuperar)
- Selecao simples de perfil (Aluno ou Professor) que habilita/desabilita
  opcoes do menu de Entregas — sem autenticacao real

## Tecnologias usadas

- Java 17+ (testado com JDK 21)
- Maven (gerenciamento de build e dependencias)
- Swing (interface grafica)
- Serializacao Java (`ObjectOutputStream` / `ObjectInputStream`)
- JUnit 5 / Jupiter (testes automatizados, via dependencia Maven)

## Estrutura do projeto

Estrutura padrao Maven, igual a gerada pelo IntelliJ IDEA ao criar um
projeto Maven:

```
pom.xml
src/main/java     Classes principais e interface grafica
src/test/java     Classe de testes JUnit 5 (SistemaAcademicoTest)
README.md
DOCUMENTACAO_TECNICA.md
diagrama_classes.md   Diagrama de classes em Mermaid
```

## Como abrir no IntelliJ IDEA

1. `File > Open...` e selecione a pasta raiz do projeto (onde esta o
   `pom.xml`).
2. O IntelliJ reconhece automaticamente o projeto como Maven e baixa a
   dependencia do JUnit 5 sozinho (aguarde o indexador/"Maven" no canto
   inferior direito terminar).
3. Para rodar o sistema: abra `src/main/java/SistemaAcademicoGUI.java` e
   clique no botao verde de "play" ao lado do metodo `main`.
4. Para rodar os testes: abra `src/test/java/SistemaAcademicoTest.java` e
   clique no botao verde de "play" ao lado da classe (ou de um metodo
   `@Test` especifico).

## Como executar pelo terminal (Maven)

Compilar o projeto:

```
mvn compile
```

Executar a interface grafica:

```
mvn exec:java
```

Ao iniciar, uma caixa de dialogo pede para escolher o perfil (Aluno ou
Professor). O perfil pode ser trocado a qualquer momento pelo menu
**Perfil**.

Executar os testes:

```
mvn test
```

Todos os 9 testes de `SistemaAcademicoTest` devem passar (`BUILD SUCCESS`).
