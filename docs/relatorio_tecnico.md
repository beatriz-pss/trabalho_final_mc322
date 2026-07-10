# Relatório Técnico de Arquitetura — Ludoteca (MC322)


Repositório Git: https://github.com/giovanna-ambrozio/Projeto-Final-Ludodeca

Grupo: <preencher: nome completo e RA de cada integrante> · Disciplina: MC322 — POO

---

## 1. Mapeamento do domínio e justificativa das entidades

### 1.1 O domínio

Uma ludoteca empresta jogos físicos (tabuleiro, cartas, RPG de mesa, quebra-cabeça)
a membros. O ciclo é o de uma biblioteca — empréstimo com prazo, reserva e multa —
mas o acervo de jogos traz regras mais ricas: cada tipo de jogo tem
características próprias, a devolução exige conferência de peças (jogo incompleto vai
para manutenção), e prazo/limite/multa variam conforme o perfil do membro.

O núcleo de regras (`model`) é blindado: ele não conhece como os dados são gravados
(`infra`) nem como o usuário interage (`view`). Essas duas camadas são detalhes de
infraestrutura, ligados ao núcleo por inversão de dependência no `app/Main`.

### 1.2 Entidades e por que existem

| Entidade | Papel no domínio | Justificativa semântica / de modelagem |
|---|---|---|
| `Jogo` (abstract) | Item do acervo que pode ser emprestado | Base de uma relação É-UM real; concentra o que todo jogo tem (código, título, faixa etária, estado) e delega o que varia aos subtipos (LSP). |
| `JogoTabuleiro`, `JogoCartas`, `RPGDeMesa`, `QuebraCabeca` | Tipos concretos de jogo | Cada um tem atributos e regras próprias (nº de jogadores, cartas, sistema, peças); são especializações genuínas, não reuso sintático. |
| `EstadoDeCirculacao` (+ `Disponivel`, `Emprestado`, `EmManutencao`) | Situação do exemplar no ciclo de circulação | Modela o jogo como máquina de estados: as transições válidas são responsabilidade do estado, não de um `if` externo. Fonte única de verdade da disponibilidade. |
| `Membro` | Pessoa que pega jogos emprestados | Máquina de estado (ativo/suspenso) com comportamento próprio (aplicar multa, suspender, reativar); nunca um saco de getters/setters. |
| `PoliticaDeEmprestimo` (+ `Comum`, `Premium`, `Infantil`) | Regras de prazo/limite/faixa por perfil | Encapsula a política de cada perfil como estratégia intercambiável, evitando `if (perfil == ...)` espalhado. |
| `CalculadoraDeMulta` (+ `PorDiaFixa`, `Progressiva`) | Cálculo da multa por atraso | Regra de cobrança é ponto de variação natural; isola cada fórmula atrás de um contrato. |
| `Emprestimo` | Vínculo membro–jogo com datas | Agregado que guarda a invariante do empréstimo; o atraso é derivado da data, não um estado guardado (menos acoplamento temporal). |
| `Reserva<T>` | Fila de espera de um jogo indisponível | Além da fila, é o sujeito do Observer: avisa o próximo quando o jogo volta, desacoplando quem espera de quem devolve. |
| `ObservadorDeReserva` | Quem quer ser avisado quando o jogo libera | Contrato do observador (implementado por `Membro`); permite notificar sem o núcleo saber quem reage. |
| `Repositorio<T>` | Guarda e recupera entidades | Muro de fronteira genérico da persistência; o domínio depende do contrato, não do arquivo/JSON. |
| `Apresentador` | Saída para o usuário | Muro de fronteira da apresentação; troca de CLI por GUI sem tocar no núcleo. |
| `TipoJogo`, `FaixaEtaria` | Enums de apoio | `FaixaEtaria` é um objeto de valor rico (carrega a idade mínima); `TipoJogo` rotula o tipo para a Factory, sem virar `switch` de comportamento. |
| Exceções customizadas | Sinalização de falhas | Separam falha de negócio recuperável (checked) de violação de contrato (unchecked), na filosofia Fail-Fast. |

---

## 2. Matriz de Justificativa de Design

### 2.1 Princípios de POO

| Princípio | Problema original (sem ele) | Onde aplicamos | Ganho arquitetural |
|---|---|---|---|
| TRUE — Transparent | Mudança com efeito colateral escondido | Núcleo isolado por interfaces | O impacto de uma mudança fica contido na camada dela. |
| TRUE — Reasonable | Custo de mudança desproporcional | Contratos estáveis entre pacotes | Trocar JSON→banco ou CLI→GUI custa uma classe nova, não um refactor. |
| TRUE — Usable | Código preso a um só contexto | `Repositorio<T>`, `Emprestavel` genéricos/abstratos | Componentes reaproveitáveis em outro domínio. |
| TRUE — Exemplary | Padrões inconsistentes | Mesma convenção em todos os pacotes | Diretriz de design coerente e previsível. |
| Tell, Don't Ask / Modelo rico | Modelo anêmico (só get/set) e Feature Envy | `jogo.emprestar()`, `membro.suspender()`, estado guardado | O objeto protege a própria invariante; quem chama manda, não bisbilhota. |
| LSP | Herança para reuso quebrando substituibilidade | Hierarquia `Jogo`; estado por composição | Qualquer subtipo de `Jogo` substitui `Jogo` sem surpresa. |
| OCP | `if/switch` crescendo a cada novo caso | State, Strategy, Factory, Observer | Novo tipo de jogo/perfil/multa = nova classe, sem editar o que já funciona. |
| Inversão de dependência / Muros de fronteira | `model` acoplado a arquivo e tela | `infra` e `view` implementam contratos; `Main` injeta | O núcleo de negócio não sabe (nem se importa) como grava ou exibe. |
| Fail-Fast + exceções semânticas | Erro silencioso se propagando | Validação no construtor; 3 exceções customizadas | Objeto inválido não nasce; falha de negócio ≠ bug de contrato. |
| Baixo acoplamento / alta coesão | God Class e estado global estático | Pacotes coesos; sem `static` mutável; serviço fino | Acoplamento de dados/controle (escala de Myers), não de conteúdo. |

### 2.2 Design Patterns (GoF)

| Padrão | Condicional procedural que elimina | Onde | Ganho |
|---|---|---|---|
| State | `switch(status)` para decidir se pode emprestar/devolver | `item/estado/` | Cada estado responde só pelas transições que permite; late binding resolve em runtime. |
| Strategy (perfil) | `if (perfil == PREMIUM) prazo = ...` | `usuario/perfil/` | Política intercambiável por injeção; novo perfil não toca o serviço. |
| Strategy (multa) | `if` de cálculo de multa | `multa/` | Fórmula de multa plugável e testável isoladamente. |
| Factory | `switch(tipo)` ao reconstruir jogo do disco | `infra/JogoFactory` | Gênese do subtipo concentrada num ponto; desserialização sem espalhar `new`. |
| Observer | Checagem manual "tem alguém na fila?" | `reserva/Reserva<T>` | Devolução desacoplada de quem é avisado; o sujeito notifica o próximo. |

### 2.3 Generics

| Onde | Problema evitado | Ganho |
|---|---|---|
| `Repositorio<T extends Identificavel>` | Cast e `ClassCastException` | Um repositório para qualquer entidade, com tipo preservado. |
| `Reserva<T extends Emprestavel>` | Fila heterogênea/insegura | A reserva preserva o tipo do item reservado. |

### 2.4 Estratégia de exceções

| Exceção | Tipo | Significado |
|---|---|---|
| `EmprestimoNaoPermitidoException` | checked | Falha de negócio recuperável (suspenso, limite, faixa etária); a CLI trata e segue. |
| `JogoIncompletoException` | checked | Devolução com peça faltando; o jogo vai para manutenção. |
| `EstadoInvalidoException` | unchecked | Violação de contrato (transição ilegal); é bug, aborta alto. |

---

## 3. Estado atual da implementação

### 3.1 Já implementado e testado (Partes A e C + contratos)

- **Contratos (interfaces) — todos definidos.** `Identificavel`, `Emprestavel`, `EstadoDeCirculacao`,
  `PoliticaDeEmprestimo`, `CalculadoraDeMulta`, `ObservadorDeReserva`, `Repositorio<T extends Identificavel>`
  e `Apresentador`. São as fronteiras entre as pessoas: com elas escritas, as Partes B/C/D já podem
  programar contra as abstrações (com fakes) antes das classes concretas existirem.
- **Hierarquia `Jogo` (herança/LSP).** Classe base `abstract sealed` + os 4 subtipos concretos
  (`JogoTabuleiro`, `JogoCartas`, `RPGDeMesa`, `QuebraCabeca`), todos `final`. O `sealed ... permits`
  fecha o conjunto de subtipos e dá exaustividade verificada pelo compilador (reforço de OCP/LSP).
- **State pattern.** `EstadoDeCirculacao` (`sealed`) + `Disponivel`, `Emprestado`, `EmManutencao`;
  o `Jogo` delega toda transição ao estado corrente (late binding), sem `switch(status)`.
- **Factory pattern.** `JogoFactory` concentra num único `switch(tipo)` a gênese de cada subtipo
  na desserialização; nenhum outro ponto dá `new JogoX(...)` ao ler de arquivo.
- **Membros, Políticas, Multas & Reserva (Parte C).** `Membro` como máquina de estado
  (ativo/suspenso, empréstimos ativos, multa) e Observer (`ObservadorDeReserva`); as 3 políticas de
  perfil (Strategy: `PoliticaComum/Premium/Infantil`); as 2 calculadoras de multa (Strategy:
  `MultaPorDiaFixa/Progressiva`, em `BigDecimal`); e `Reserva<T extends Emprestavel>` (fila + subject do
  Observer, generics). **Tell, Don't Ask:** o `Membro` mantém a política privada e expõe comportamento
  (`podeEmprestar`, `permiteFaixaEtaria`, `prazoDeEmprestimo`, `calcularMulta`). A multa varia por
  perfil — cada política é dona da sua `CalculadoraDeMulta` — sem `if/switch`.
- **Fail-Fast.** Validação de argumentos no construtor de toda entidade já criada
  (`IllegalArgumentException`), e as 3 exceções customizadas com a semântica checked/unchecked correta.
- **Suíte de testes:** 76 testes JUnit 5 passando — transições de estado (todas as linhas da máquina),
  LSP (inclusive o ramo de devolução incompleta → manutenção → reparo, exercitado polimorficamente),
  validação Fail-Fast de cada construtor, ciclo de vida do `Jogo`, reconstrução via `JogoFactory`,
  valor de cada multa, prazo/limite/faixa por perfil, notificação FIFO da fila do Observer e as
  invariantes do `Membro` (limite, multa, suspensão, faixa etária + idade).
- **Comentários do código:** em inglês, conforme o enunciado.

### 3.2 Ainda a implementar (Partes B e D)

- **Parte B — Empréstimo & Serviço:** `Emprestimo` (agregado) e `ServicoDeEmprestimo` (orquestra os
  fluxos da Seção 7 do plano: emprestar/devolver/reservar/renovar). Nota: com a Parte C, a multa passou
  a ser obtida via `membro.calcularMulta(dias, jogo)` — o serviço **não** recebe mais uma
  `CalculadoraDeMulta` injetada (a política de cada perfil é dona da sua).
- **Parte D — Infra, View & App:** `RepositorioEmMemoria<T>`, `RepositorioJson<T>` (Jackson via DTO +
  Factory), `infra/dto/JogoDTO`, `ApresentadorConsole`, `CLI` e `app/Main` (composition root). Enquanto
  `Main` não existir, `mvn clean package` gera o jar mas `java -jar` falha (a manifest do shade já
  aponta para `...app.Main`) — o guia de execução só pode ser validado depois disso.

### 3.3 Pendências do próprio relatório

- Diagrama de Classes UML completo (associação, agregação, composição, herança, realização).
- Seção de divisão detalhada de tarefas por integrante (nomes/RAs) — exigida para a nota individual.
- Guia de execução Maven testado (depende de `app/Main` para o `java -jar` rodar).
- Evidência de cobertura de testes (ex.: relatório JaCoCo).
