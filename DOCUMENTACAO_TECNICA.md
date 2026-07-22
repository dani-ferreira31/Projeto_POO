# Documentacao Tecnica - Sistema Academico de Gerenciamento de Entregas de Atividades

Este documento explica, classe a classe e metodo a metodo, como o sistema
funciona internamente. O objetivo e servir de material de estudo e apoio
para apresentacao do projeto, ja que o codigo-fonte nao possui comentarios
(por escolha de projeto, para manter o codigo limpo e a explicacao
centralizada aqui).

---

## Visao geral da arquitetura

O sistema segue o padrao **Facade**: a interface `ISistemaAcademico` expoe
um conjunto unico e coeso de operacoes (cadastro de alunos, atividades,
entregas e persistencia), escondendo do restante da aplicacao (a interface
grafica) os detalhes de como os dados sao armazenados e manipulados
internamente. A classe `SistemaAcademico` e a unica implementacao dessa
fachada e concentra toda a logica de negocio.

As entidades do dominio (`Aluno`, `Atividade`, `Entrega`) sao classes
simples (POJOs), responsaveis apenas por guardar dados e fornecer
acesso a eles via getters/setters. Elas implementam `Serializable` para
poderem ser persistidas em disco.

A persistencia e feita por uma classe dedicada, `GravadorDeDados`, que
grava e recupera um unico objeto agregador, `DadosSistema`, contendo os
tres mapas do sistema.

A interface grafica (`SistemaAcademicoGUI`) e a unica camada que conhece o
Swing; ela depende apenas da interface `ISistemaAcademico`, nunca da
implementacao concreta diretamente, respeitando o principio de inversao de
dependencia.

---

## Classe `StatusEntrega`

### Responsabilidade

Enum que representa os possiveis estados de uma entrega de atividade. Existe
para evitar o uso de `String`s soltas ("ENTREGUE", "ATRASADA" etc.) espalhadas
pelo codigo, o que reduziria a seguranca de tipos e abriria margem para erros
de digitacao.

### Valores

- `ENTREGUE`: a entrega foi feita dentro do prazo da atividade.
- `ATRASADA`: a entrega foi feita apos o prazo da atividade.
- `AVALIADA`: a entrega ja recebeu uma nota do professor. Esse estado
  substitui o anterior (`ENTREGUE` ou `ATRASADA`) no momento da avaliacao.

Implementa `Serializable` para poder ser gravado dentro dos objetos
`Entrega` durante a persistencia.

---

## Classe `Aluno`

### Responsabilidade

Representar um aluno do sistema. E uma entidade de dominio pura: nao contem
logica de negocio, apenas dados e acesso a eles.

### Atributos

`matricula`, `nome`, `curso`, `email` — todos `String`.

### Metodos publicos

- **Construtor** `Aluno(String matricula, String nome, String curso, String email)`:
  recebe os quatro dados do aluno e os armazena nos atributos correspondentes.
- **Getters e setters** para cada atributo: acesso controlado (encapsulamento)
  aos dados internos.
- **`equals(Object o)`**: dois objetos `Aluno` sao considerados iguais quando
  possuem a mesma `matricula`, que e a chave natural/identificadora do aluno
  no sistema (tambem e a chave usada no `Map` dentro de `SistemaAcademico`).
- **`hashCode()`**: calculado a partir da `matricula`, coerente com a
  implementacao de `equals`, garantindo o contrato de que objetos iguais
  produzem o mesmo hash (essencial para o correto funcionamento em
  colecoes como `HashMap`/`HashSet`).
- **`toString()`**: gera uma representacao textual com todos os campos,
  usada para exibir os dados do aluno na interface grafica.

---

## Classe `Atividade`

### Responsabilidade

Representar uma atividade academica proposta por um professor, com prazo de
entrega.

### Atributos

`codigo` (identificador unico), `titulo`, `disciplina`, `professor` e
`prazoEntrega` (`LocalDateTime`, data e hora limite para entrega).

### Metodos publicos

- **Construtor** `Atividade(String codigo, String titulo, String disciplina, String professor, LocalDateTime prazoEntrega)`.
- **Getters e setters** para todos os atributos.
- **`equals`/`hashCode`**: baseados no `codigo`, que e a chave natural da
  atividade (mesma chave usada no `Map` de atividades).
- **`toString()`**: representacao textual completa da atividade.

---

## Classe `Entrega`

### Responsabilidade

Representar a entrega de uma atividade por um aluno, incluindo o momento em
que foi entregue, o conteudo enviado, a nota (quando ja avaliada) e o status
atual.

### Atributos

`id` (identificador unico da entrega), `matriculaAluno` (referencia ao
aluno, por matricula), `codigoAtividade` (referencia a atividade, por
codigo), `dataHoraEntrega`, `conteudo`, `nota` (`Double`, pode ser `null`
enquanto a entrega nao for avaliada) e `status` (`StatusEntrega`).

Note que `Entrega` nao guarda referencias diretas aos objetos `Aluno` e
`Atividade`, e sim as suas chaves (`matriculaAluno`, `codigoAtividade`).
Essa escolha evita acoplamento direto entre entidades e mantem a
responsabilidade de "juntar" essas informacoes na camada de servico
(`SistemaAcademico`), que tem acesso aos tres mapas.

### Metodos publicos

- **Construtor** `Entrega(String id, String matriculaAluno, String codigoAtividade, LocalDateTime dataHoraEntrega, String conteudo, StatusEntrega status)`.
  Na interface grafica, a entrega e criada com `status = null` e o proprio
  `SistemaAcademico.registrarEntrega` calcula e define o status correto.
- **Getters e setters** para todos os atributos.
- **`equals`/`hashCode`**: baseados no `id`, chave natural da entrega.
- **`toString()`**: representacao textual completa, incluindo nota e status.

---

## Classe `EntidadeNaoEncontradaException`

### Responsabilidade

Excecao customizada e verificada (`checked exception`, pois estende
`Exception` e nao `RuntimeException`) usada para sinalizar que uma
operacao tentou acessar, remover ou alterar uma entidade (aluno,
atividade ou entrega) que nao existe no sistema.

Ser uma excecao *checked* obriga quem chama os metodos afetados da
interface `ISistemaAcademico` a tratar explicitamente o caso de "entidade
nao encontrada" (via `try/catch` ou propagando com `throws`), o que torna
esse cenario de erro visivel e dificil de ignorar acidentalmente — algo
especialmente didatico para reforcar o conceito de tratamento de excecoes
em POO.

### Onde e lancada

Dentro de `SistemaAcademico`, nos seguintes pontos:

- `removerAluno(String matricula)`: quando a matricula informada nao existe
  no mapa de alunos.
- `pesquisarAlunoPorMatricula(String matricula)`: quando a matricula
  informada nao existe no mapa de alunos.
- `removerAtividade(String codigo)`: quando o codigo informado nao existe no
  mapa de atividades.
- `registrarEntrega(Entrega entrega)`: quando a atividade referenciada pela
  entrega nao existe, ou quando o aluno referenciado pela entrega nao
  existe.
- `cancelarEntrega(String idEntrega)`: quando o id informado nao existe no
  mapa de entregas.
- `avaliarEntrega(String idEntrega, double nota)`: quando o id informado nao
  existe no mapa de entregas.

Em todos os casos, a mensagem da excecao informa qual identificador nao foi
encontrado, facilitando o diagnostico do erro tanto nos testes quanto na
interface grafica (onde a mensagem e exibida diretamente ao usuario).

---

## Classe `DadosSistema`

### Responsabilidade

Agregar, em um unico objeto serializavel, os tres mapas que compoem o
estado completo do sistema (`alunos`, `atividades`, `entregas`). Ela existe
exclusivamente para viabilizar a persistencia: em vez de gravar tres
arquivos separados (um por mapa), `GravadorDeDados` grava e le um unico
objeto `DadosSistema`, o que simplifica o fluxo de E/S e garante que os
tres mapas sejam sempre salvos e recuperados de forma atomica e consistente.

### Metodos publicos

- **Construtor** `DadosSistema(Map<String, Aluno> alunos, Map<String, Atividade> atividades, Map<String, Entrega> entregas)`.
- **`getAlunos()`, `getAtividades()`, `getEntregas()`**: getters que expoem
  os tres mapas para quem recuperou o objeto (no caso, `SistemaAcademico`,
  durante `recuperarDados`).

---

## Classe `GravadorDeDados`

### Responsabilidade

Isolar toda a logica de entrada/saida (I/O) de persistencia em disco,
usando serializacao nativa do Java. Ao concentrar essa responsabilidade em
uma classe propria (Principio da Responsabilidade Unica), `SistemaAcademico`
nao precisa conhecer detalhes de streams de arquivo.

### Metodos publicos

- **`gravar(String caminhoArquivo, DadosSistema dados) throws IOException`**:
  abre um `FileOutputStream` para o caminho informado, envolve esse fluxo em
  um `ObjectOutputStream` (usando `try-with-resources`, que garante o
  fechamento automatico dos streams mesmo em caso de erro) e chama
  `writeObject(dados)`, que serializa recursivamente o objeto `DadosSistema`
  e todos os objetos que ele referencia (os tres mapas e, dentro deles,
  todos os `Aluno`, `Atividade` e `Entrega`). Qualquer falha de E/S (disco
  cheio, caminho invalido, permissao negada etc.) resulta em `IOException`,
  que o metodo declara com `throws` e deixa propagar para quem chamou.
- **`recuperar(String caminhoArquivo) throws IOException`**: abre um
  `FileInputStream` para o caminho informado, envolve em um
  `ObjectInputStream` e chama `readObject()`, fazendo o *cast* do resultado
  para `DadosSistema`. Como `readObject()` declara `ClassNotFoundException`
  (lancada se a classe serializada nao for encontrada no classpath durante a
  desserializacao), esse metodo captura essa excecao e a reempacota como
  `IOException` (`throw new IOException(e)`), padronizando o contrato do
  metodo para que quem o chama so precise tratar um unico tipo de excecao.

### Fluxo completo de gravacao/recuperacao

1. O usuario aciona **Arquivo > Salvar Dados** na interface grafica,
   informando um caminho de arquivo.
2. `SistemaAcademicoGUI` chama `sistema.salvarDados(caminho)`.
3. `SistemaAcademico.salvarDados` monta um `DadosSistema` com os tres mapas
   internos (`alunos`, `atividades`, `entregas`) e delega a gravacao para
   `gravadorDeDados.gravar(caminho, dados)`.
4. `GravadorDeDados.gravar` serializa o objeto inteiro em um unico arquivo
   binario usando `ObjectOutputStream`.
5. Para recuperar, o usuario aciona **Arquivo > Recuperar Dados**.
6. `SistemaAcademicoGUI` chama `sistema.recuperarDados(caminho)`.
7. `SistemaAcademico.recuperarDados` delega a leitura para
   `gravadorDeDados.recuperar(caminho)`, que desserializa o `DadosSistema`
   gravado anteriormente.
8. `SistemaAcademico` limpa (`clear()`) os tres mapas internos e os
   repopula (`putAll()`) com o conteudo lido do arquivo, restaurando o
   estado exatamente como estava no momento em que foi salvo.

---

## Interface `ISistemaAcademico`

### Responsabilidade

Definir o contrato (Facade) de todas as operacoes de negocio disponiveis no
sistema, sem expor detalhes de implementacao (como o uso de `Map`s ou de
Streams). Isso permite, por exemplo, trocar `SistemaAcademico` por outra
implementacao (com banco de dados, por exemplo) sem alterar a interface
grafica, que depende apenas desta interface.

Possui 15 metodos, organizados em quatro grupos: CRUD de Aluno, CRUD de
Atividade, gestao de Entrega e persistencia. A explicacao detalhada de cada
metodo esta na secao da classe `SistemaAcademico`, que e a implementacao
concreta.

---

## Classe `SistemaAcademico`

### Responsabilidade

Implementar toda a logica de negocio do sistema. E o "cerebro" da
aplicacao: mantem o estado em memoria (tres `Map`s) e implementa cada
metodo da interface `ISistemaAcademico`.

### Atributos internos

- `Map<String, Aluno> alunos`: chave = matricula do aluno.
- `Map<String, Atividade> atividades`: chave = codigo da atividade.
- `Map<String, Entrega> entregas`: chave = id da entrega.
- `GravadorDeDados gravadorDeDados`: instancia usada para delegar a
  persistencia.

Os tres mapas sao `LinkedHashMap`, escolhidos para preservar a ordem de
insercao dos dados, o que torna a exibicao das listagens na interface
grafica mais previsivel para o usuario (segue a ordem em que os dados foram
cadastrados).

### Metodos - CRUD de Aluno

- **`cadastrarAluno(Aluno aluno)`**: insere o aluno no mapa `alunos`, usando
  `aluno.getMatricula()` como chave. Se ja existir um aluno com a mesma
  matricula, ele e sobrescrito (comportamento padrao de `Map.put`).
- **`removerAluno(String matricula)`**: verifica se a chave existe no mapa
  (`containsKey`); se nao existir, lanca `EntidadeNaoEncontradaException`;
  caso contrario, remove a entrada do mapa.
- **`pesquisarAlunoPorMatricula(String matricula)`**: busca direta no mapa
  (`get`); se o resultado for `null` (chave inexistente), lanca
  `EntidadeNaoEncontradaException`; caso contrario, retorna o aluno
  encontrado.
- **`pesquisarAlunoPorNome(String nome)`** *(uso de Streams)*: veja secao
  detalhada abaixo.

### Metodos - CRUD de Atividade

- **`cadastrarAtividade(Atividade atividade)`**: insere a atividade no mapa
  `atividades`, usando `atividade.getCodigo()` como chave.
- **`removerAtividade(String codigo)`**: mesma logica de `removerAluno`,
  aplicada ao mapa de atividades.
- **`listarAtividadesPorDisciplina(String disciplina)`** *(uso de Streams)*:
  veja secao detalhada abaixo.

### Metodos - Gestao de Entrega

- **`registrarEntrega(Entrega entrega)`**: primeiro valida que a atividade
  referenciada (`entrega.getCodigoAtividade()`) e o aluno referenciado
  (`entrega.getMatriculaAluno()`) existem nos respectivos mapas — caso
  contrario, lanca `EntidadeNaoEncontradaException`. Em seguida, compara
  `entrega.getDataHoraEntrega()` com `atividade.getPrazoEntrega()`: se a
  entrega foi feita depois do prazo, o status e definido como
  `StatusEntrega.ATRASADA`; caso contrario, `StatusEntrega.ENTREGUE`.
  Por fim, insere a entrega no mapa `entregas`, usando `entrega.getId()`
  como chave.
- **`cancelarEntrega(String idEntrega)`**: mesma logica de remocao usada nos
  outros metodos de remocao, aplicada ao mapa de entregas.
- **`avaliarEntrega(String idEntrega, double nota)`**: busca a entrega pelo
  id; se nao existir, lanca `EntidadeNaoEncontradaException`; caso
  contrario, define a nota (`setNota`) e atualiza o status para
  `StatusEntrega.AVALIADA`, independentemente de o status anterior ser
  `ENTREGUE` ou `ATRASADA` (uma entrega atrasada tambem pode e deve ser
  avaliada).
- **`listarEntregasPorAluno(String matricula)`** *(uso de Streams)*: veja
  secao detalhada abaixo.
- **`listarEntregasAtrasadas()`** *(uso de Streams)*: veja secao detalhada
  abaixo.
- **`calcularMediaAlunoDisciplina(String matricula, String disciplina)`**
  *(uso de Streams)*: veja secao detalhada abaixo.

### Metodos - Persistencia

- **`salvarDados(String caminhoArquivo) throws IOException`**: monta um
  `DadosSistema` com os tres mapas atuais e delega a gravacao a
  `gravadorDeDados.gravar`. Propaga qualquer `IOException` lancada durante
  a gravacao.
- **`recuperarDados(String caminhoArquivo) throws IOException`**: obtem um
  `DadosSistema` de `gravadorDeDados.recuperar` e substitui o conteudo dos
  tres mapas internos pelo conteudo lido (limpando antes de repopular, para
  nao misturar dados antigos da sessao atual com os dados recuperados do
  arquivo). Propaga qualquer `IOException` lancada durante a leitura.

### Explicacao detalhada dos metodos com Streams

O enunciado do projeto exige que pelo menos dois metodos usem Streams (sem
`for`/`if` manual). `SistemaAcademico` usa Streams em cinco metodos, todos
eles metodos de consulta (nenhum deles modifica o estado do sistema), o que
e um bom encaixe conceitual: Streams sao ideais para processar colecoes de
forma declarativa (filtrar, ordenar, transformar, agregar) sem a necessidade
de estruturas de controle explicitas.

#### `pesquisarAlunoPorNome(String nome)`

```java
return alunos.values().stream()
        .filter(aluno -> aluno.getNome().toLowerCase().contains(nome.toLowerCase()))
        .sorted(Comparator.comparing(Aluno::getNome))
        .collect(Collectors.toList());
```

1. `alunos.values().stream()`: obtem todos os alunos cadastrados (os
   valores do mapa, ignorando as chaves) e cria um `Stream<Aluno>` a partir
   deles.
2. `.filter(...)`: mantem apenas os alunos cujo nome (em minusculas) contem
   o texto pesquisado (tambem em minusculas), tornando a busca
   case-insensitive e permitindo busca parcial (substring).
3. `.sorted(Comparator.comparing(Aluno::getNome))`: ordena os alunos
   restantes em ordem alfabetica pelo nome, facilitando a leitura do
   resultado na interface grafica.
4. `.collect(Collectors.toList())`: converte o `Stream<Aluno>` de volta em
   uma `List<Aluno>` concreta, que e o tipo de retorno do metodo.

#### `listarAtividadesPorDisciplina(String disciplina)`

```java
return atividades.values().stream()
        .filter(atividade -> atividade.getDisciplina().equalsIgnoreCase(disciplina))
        .sorted(Comparator.comparing(Atividade::getPrazoEntrega))
        .collect(Collectors.toList());
```

1. `atividades.values().stream()`: cria um `Stream<Atividade>` com todas as
   atividades cadastradas.
2. `.filter(...)`: mantem apenas as atividades cuja disciplina e igual
   (ignorando maiusculas/minusculas) a disciplina pesquisada.
3. `.sorted(Comparator.comparing(Atividade::getPrazoEntrega))`: ordena as
   atividades resultantes pelo prazo de entrega, do mais proximo ao mais
   distante, o que ajuda o usuario a visualizar a urgencia de cada
   atividade.
4. `.collect(Collectors.toList())`: materializa o resultado em uma
   `List<Atividade>`.

#### `listarEntregasPorAluno(String matricula)`

```java
return entregas.values().stream()
        .filter(entrega -> entrega.getMatriculaAluno().equals(matricula))
        .sorted(Comparator.comparing(Entrega::getDataHoraEntrega))
        .collect(Collectors.toList());
```

1. `entregas.values().stream()`: cria um `Stream<Entrega>` com todas as
   entregas registradas no sistema.
2. `.filter(...)`: mantem apenas as entregas cuja `matriculaAluno` e igual
   a matricula pesquisada.
3. `.sorted(Comparator.comparing(Entrega::getDataHoraEntrega))`: ordena as
   entregas do aluno pela data/hora em que foram feitas.
4. `.collect(Collectors.toList())`: materializa o resultado em uma
   `List<Entrega>`.

#### `listarEntregasAtrasadas()`

```java
return entregas.values().stream()
        .filter(entrega -> entrega.getStatus() == StatusEntrega.ATRASADA)
        .sorted(Comparator.comparing(Entrega::getDataHoraEntrega))
        .collect(Collectors.toList());
```

1. `entregas.values().stream()`: cria um `Stream<Entrega>` com todas as
   entregas.
2. `.filter(...)`: mantem apenas as entregas cujo status atual e
   `StatusEntrega.ATRASADA`. Note que, se uma entrega atrasada for
   avaliada, seu status passa para `AVALIADA` e ela deixa de aparecer nesta
   lista — a lista reflete apenas entregas atrasadas que ainda nao foram
   avaliadas.
3. `.sorted(...)`: ordena as entregas atrasadas por data/hora de entrega.
4. `.collect(Collectors.toList())`: materializa o resultado.

#### `calcularMediaAlunoDisciplina(String matricula, String disciplina)`

```java
return entregas.values().stream()
        .filter(entrega -> entrega.getMatriculaAluno().equals(matricula))
        .filter(entrega -> entrega.getNota() != null)
        .filter(entrega -> {
            Atividade atividade = atividades.get(entrega.getCodigoAtividade());
            return atividade != null && atividade.getDisciplina().equalsIgnoreCase(disciplina);
        })
        .mapToDouble(Entrega::getNota)
        .average()
        .orElse(0.0);
```

1. `entregas.values().stream()`: cria um `Stream<Entrega>` com todas as
   entregas.
2. Primeiro `.filter(...)`: mantem apenas as entregas do aluno pesquisado.
3. Segundo `.filter(...)`: mantem apenas as entregas que ja possuem nota
   (`getNota() != null`), ou seja, que ja foram avaliadas. Entregas ainda
   nao avaliadas nao devem influenciar a media.
4. Terceiro `.filter(...)`: para cada entrega restante, busca a atividade
   correspondente no mapa `atividades` (usando `entrega.getCodigoAtividade()`)
   e mantem a entrega apenas se essa atividade pertencer a disciplina
   pesquisada. Essa e a etapa que "junta" (faz o equivalente a um `join`)
   as informacoes de `Entrega` e `Atividade` atraves das chaves.
5. `.mapToDouble(Entrega::getNota)`: transforma o `Stream<Entrega>`
   restante em um `DoubleStream`, extraindo apenas o valor numerico da nota
   de cada entrega (o *unboxing* de `Double` para `double` e feito
   automaticamente pelo metodo de referencia).
6. `.average()`: calcula a media aritmetica dos valores do `DoubleStream`,
   retornando um `OptionalDouble` (que pode estar vazio se nao houver
   nenhuma entrega avaliada que atenda aos filtros).
7. `.orElse(0.0)`: se o `OptionalDouble` estiver vazio (nenhuma entrega
   avaliada encontrada), retorna `0.0` como valor padrao, evitando lancar
   excecao quando o aluno ainda nao tem notas na disciplina.

---

## Classe `SistemaAcademicoGUI`

### Responsabilidade

Prover a interface grafica (Swing) do sistema, traduzindo acoes do usuario
(cliques de menu, preenchimento de formularios) em chamadas aos metodos de
`ISistemaAcademico`. Nao contem logica de negocio: toda validacao de
existencia de entidades, calculo de status/media etc. e delegada ao
`SistemaAcademico`.

### Estrutura da janela

- `JFrame` principal com `JMenuBar` contendo cinco menus: **Perfil**,
  **Alunos**, **Atividades**, **Entregas** e **Arquivo**.
- Uma `JTextArea` central (dentro de um `JScrollPane`) usada para exibir o
  resultado das operacoes (listagens, mensagens de sucesso ou de erro).
- Formularios de cadastro (aluno, atividade, entrega) sao exibidos com
  `JOptionPane.showConfirmDialog`, passando um `JPanel` com `JLabel`s e
  `JTextField`s organizados em `GridLayout`. Operacoes mais simples (que
  pedem um unico dado, como uma matricula) usam
  `JOptionPane.showInputDialog`.

### Logica de diferenciacao de perfil (Aluno / Professor)

O sistema **nao implementa autenticacao real** — nao ha senha nem validacao
de identidade. A "escolha de perfil" e apenas uma preferencia de interface
que determina quais acoes do menu **Entregas** ficam habilitadas, servindo
apenas para guiar o fluxo de uso e simular, de forma simplificada, a
distincao de papeis em um sistema academico.

Fluxo:

1. No metodo `main`, antes de criar a janela principal, o sistema exibe um
   `JOptionPane.showOptionDialog` com duas opcoes: "Aluno" e "Professor".
   A escolha do usuario define o valor inicial do campo `perfilAtual`
   (constante `PERFIL_ALUNO` ou `PERFIL_PROFESSOR`).
2. O menu **Perfil** contem dois `JRadioButtonMenuItem` (agrupados em um
   `ButtonGroup`, garantindo selecao exclusiva) que permitem trocar o
   perfil a qualquer momento durante o uso do sistema, sem precisar
   reiniciar a aplicacao.
3. Toda vez que o perfil muda (na inicializacao ou por um clique no menu
   Perfil), o metodo `atualizarPermissoesMenu()` e chamado. Esse metodo
   verifica se o perfil atual e Aluno (`perfilAtual.equals(PERFIL_ALUNO)`)
   e ajusta o `setEnabled(...)` dos itens do menu Entregas:
   - **Registrar Entrega**: habilitado apenas para o perfil Aluno (e o
     aluno quem entrega uma atividade).
   - **Cancelar Entrega**, **Avaliar Entrega** e **Listar Entregas
     Atrasadas**: habilitados apenas para o perfil Professor (sao acoes de
     gestao/correcao, tipicamente do professor).
   - **Listar Entregas por Aluno** e **Calcular Media do Aluno**:
     permanecem sempre habilitados, pois fazem sentido para os dois perfis
     (o aluno consulta suas proprias entregas/media; o professor consulta
     as de qualquer aluno).

Essa e a unica logica de "controle de acesso" do sistema: puramente visual,
sem qualquer bloqueio no nivel da camada de negocio (`SistemaAcademico`) —
ou seja, se algum item de menu fosse acionado programaticamente, a operacao
correspondente na fachada seria executada normalmente, pois a fachada nao
tem conhecimento nenhum sobre perfis.

### Metodos principais

Cada opcao de menu esta associada a um metodo privado que monta o
formulario necessario (quando aplicavel), chama o metodo correspondente de
`ISistemaAcademico` dentro de um bloco `try/catch` (para tratar
`EntidadeNaoEncontradaException` e `IOException`) e exibe o resultado ou a
mensagem de erro na `JTextArea` central, atraves do metodo auxiliar
`exibirMensagem(String texto)`.

O metodo `main(String[] args)` e o ponto de entrada da aplicacao: pergunta o
perfil inicial, cria uma instancia de `SistemaAcademico` e constroi a
`SistemaAcademicoGUI`, tornando-a visivel.

---

## Resumo dos testes automatizados (`SistemaAcademicoTest`)

A classe de testes usa JUnit 5 e o metodo `@BeforeEach configurar()` cria,
antes de cada teste, uma nova instancia de `SistemaAcademico` com um aluno
base ja cadastrado, garantindo isolamento entre os testes.

Os nove metodos de teste, juntos, exercitam todos os 15 metodos da
interface `ISistemaAcademico` pelo menos uma vez:

1. `cadastroDeAlunoDeveArmazenarAlunoCorretamente`: `cadastrarAluno`,
   `pesquisarAlunoPorMatricula`.
2. `pesquisaDeAlunoPorNomeDeveRetornarAlunosCorrespondentes`:
   `pesquisarAlunoPorNome`.
3. `remocaoDeAlunoInexistenteDeveLancarExcecao`: `removerAluno` (caminho de
   excecao, com `assertThrows`).
4. `remocaoDeAlunoExistenteDeveImpedirPesquisaPosterior`: `removerAluno`
   (caminho de sucesso) seguido de nova tentativa de
   `pesquisarAlunoPorMatricula`, que deve lancar excecao.
5. `cadastroDeAtividadeERegistroDeEntregaDevemFuncionarJuntos`:
   `cadastrarAtividade`, `registrarEntrega`,
   `listarAtividadesPorDisciplina`, `listarEntregasPorAluno`,
   `removerAtividade`.
6. `cancelamentoDeEntregaDeveRemoveLaDaListaDoAluno`: `cadastrarAtividade`,
   `registrarEntrega`, `cancelarEntrega`.
7. `avaliacaoDeEntregaDeveAtualizarNotaEMediaDoAluno`: `registrarEntrega`,
   `avaliarEntrega`, `calcularMediaAlunoDisciplina` (com verificacao do
   valor calculado) e `avaliarEntrega` no caminho de excecao.
8. `entregaForaDoPrazoDeveApareceNaListaDeAtrasadas`: `registrarEntrega`
   (gerando status `ATRASADA`), `listarEntregasAtrasadas`.
9. `salvarERecuperarDadosDevemPreservarEstadoDoSistema`: `salvarDados`,
   `recuperarDados` (usando um diretorio temporario via `@TempDir`).
