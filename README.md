# Grafos – T1, T2 e T3 (UNIVALI 2026/2)

Ferramenta em Java, feita ao longo do semestre na disciplina de **Grafos** (Prof.ª Fernanda Cunha).
Os três trabalhos ficam no mesmo programa, com menu no terminal e desenho dos grafos em janela (GraphStream).

| Trabalho | Assunto | O que entrou na ferramenta |
|---|---|---|
| **T1 (M1)** | Representação e algoritmos básicos | Grafo em lista de adjacência, edição, matrizes, AGM (Prim), DFS e Roy |
| **T2 (M2)** | Coloração e caminho mínimo | DSATUR e A* com heurística de Haversine (mapa do Paraná) |
| **T3 (M3)** | Algoritmos Genéticos | Problema do Caixeiro Viajante (PCV) resolvido com AG |

Dupla: Ana Clara Duarte de Oliveira e Eduardo H. Cardoso

---

## T1 – Representação do grafo e algoritmos básicos

<img src="./TrabalhoM1.jpg" width="100%">

### O que fizemos

**Representação:** classe `Grafo` com **lista de adjacência** obrigatória. Cada vértice (`Node`) tem identificador e cada ligação (`Ligacao`) tem identificador e peso. Funciona para grafos **direcionados e não direcionados**.

| Requisito | Onde está | Menu |
|---|---|---|
| Inserir vértice isolado | `Main.adicionarVertice()` | 6 |
| Inserir aresta/arco | `Main.adicionarAresta()` | 9 |
| Remover vértice (e suas ligações) | `Main.removerVerticeSeguro()` | 7 |
| Remover aresta/arco | `Main.removerAresta()` | 10 |
| Mostrar o grafo graficamente | `GraphStreamView.exibir()` | 12 |
| Matriz de adjacência e de incidência | `Matrizes` | 14 |
| AGM com Prim, desenho e custo | `Agm` + `GraphStreamView.exibirAgm()` | 15 |
| Busca em profundidade e árvore gerada | `BuscaProfundidade` + `exibirDFS()` | 16 |
| Roy: componentes conexas / fortemente conexas | `Roy` + `exibirRoy()` | 17 |

**Resultados conferidos:**
| Grafo | AGM (Prim) | DFS a partir do 1º vértice | Roy |
|---|---|---|---|
| A..G não direcionado | peso **19** | A, B, C, D, E, G, F | 1 componente |
| A..G direcionado | (não se aplica) | A, B, C, D, E, G, F | 7 componentes |
| Grafo do T3 | peso **218** | 1, 2, 3, 4, 9, 10, 14, 13, 8, 12 | 1 componente |

O peso da AGM foi conferido com o algoritmo de Kruskal.

---

## T2 – DSATUR e A*

<img src="./TrabalhoM2.jpg" width="100%">

### O que fizemos

#### DSATUR (coloração) – menu 18
- Colore o grafo escolhendo sempre o vértice com **maior grau de saturação** (mais cores diferentes entre os vizinhos). Em caso de empate, escolhe o de maior grau.
- Desenha o grafo original e depois o grafo colorido.
- Funciona com qualquer grafo: montado na hora (menu 6 e 9) ou carregado de arquivo (`dsatur_bipartido`, `dsatur_petersen`, `dsatur_roda`).
- O menu 22 roda uma bateria de testes comparando o número de cores esperado com o obtido.

#### A* (caminho mínimo) – menu 19
- `f(n) = g(n) + h(n)`, com **h(n) calculado pela fórmula de Haversine** a partir da latitude e da longitude de cada cidade, sempre em relação à cidade de destino.
- Mostra na tela a tabela de h(n), os passos do algoritmo e o caminho com o custo.
- Desenha o grafo com o caminho mínimo destacado.
- O mapa do enunciado está em `mapa_parana.json` (menu 5), com as coordenadas das 12 cidades.
- Funciona com qualquer grafo. Sem coordenadas, h(n) = 0 e o A* se comporta como Dijkstra (o caminho continua correto).

---

## T3 (M3) – Algoritmo Genético no Problema do Caixeiro Viajante

<img src="./TrabalhoM3.jpg" width="100%">

### O que fizemos

**Objetivo:** sair do depósito (cidade 1), visitar todas as cidades uma única vez e voltar à cidade 1 com o menor custo.

**Como rodar:** menu `4` → `2` (carrega o grafo do enunciado, montado em `GrafoTeste.criarT3()`) e depois menu `20`.
O mesmo grafo está em `Arquivos/pcv_t3.json`: menu `21` → `pcv_t3` carrega o arquivo e já roda o AG.

#### Como o AG foi feito (`aplicacoes/PCVGenetico.java`)

| Item do enunciado | Como foi feito |
|---|---|
| Indivíduo | Uma rota `1, ..., 1`. Os genes são só as cidades do meio; o depósito fica fixo no começo e no fim. |
| Rotas impossíveis | Ligação que não existe custa `INFINITO = 100000`. A rota impossível continua na população, mas vai para o fim e logo sai. |
| População inicial | Aleatória (embaralha as cidades). Mínimo 100, padrão 200. |
| Seleção para cruzamento | **Torneio** de 3: sorteia 3 rotas e fica a de menor custo. |
| Cruzamento | **PMX** com 2 pontos de corte aleatórios. Taxa de 60% a 80% (padrão 70%). |
| Mutação | Cada cidade tem a taxa de mutação (0,5% a 1%, padrão 1%) de trocar de lugar com outra. |
| Intervalo de geração | % da população trocada pelos filhos a cada geração: 20% a 100% (padrão 50%). |
| Nova população | **Elitista**: os melhores ficam e os piores são trocados pelos filhos. O melhor sempre sobrevive. Filho repetido não entra, para a população não virar cópias da mesma rota. |
| Critério de parada | Número máximo de gerações (mínimo 50), com a opção de seguir mais 20. |
| Acompanhamento | Antes de cada geração pergunta se quer ver a população: todos, os 10 ou os 20 melhores. |
| Resultado final | Melhor rota no terminal e desenhada na janela (`exibirRotaPCV`), com o custo destacado. |

#### Uma geração

```
população ordenada → torneio escolhe os pais → PMX → mutação
      ↑                                                   ↓
      └──── próxima geração ←── elitismo (piores saem) ←──┘
```

#### Resultado no grafo do T3

- Melhor rota: **1, 2, 3, 4, 9, 10, 14, 13, 8, 12, 1** (ou o mesmo ciclo ao contrário)
- Custo: **20 + 25 + 25 + 23 + 26 + 30 + 24 + 22 + 25 + 29 = 249**
- Conferido por força bruta: das 9! = 362.880 ordens possíveis, só 80 são rotas que existem, e a mais barata custa 249.
- Com os parâmetros padrão, o AG encontrou o 249 em 297 de 300 execuções. Nas outras, ficou entre 254 e 272.

---

## Como rodar

- Java 21 e Maven (dependências `gs-core` e `gs-ui-swing` 2.0 no `pom.xml`).
- Execute a classe `Main` (pasta `src/main/java`).
- Os grafos salvos ficam em `src/main/java/Arquivos/` (formato `.json`).

### Menu

```
 ARQUIVO
  1  - Carregar grafo de arquivo
  2  - Salvar grafo em arquivo
  3  - Novo grafo vazio
  4  - Grafo feito no codigo (teste A..G ou grafo do T3/PCV)
  5  - Mapa do Parana (arquivo mapa_parana.json)
 EDITAR
  6  - Adicionar vertice     9  - Adicionar aresta
  7  - Remover vertice       10 - Remover aresta
  8  - Editar vertice        11 - Editar aresta
 VISUALIZAR
  12 - Desenhar grafo
  13 - Listar vertices e arestas (texto)
  14 - Mostrar matrizes
 ALGORITMOS
  15 - AGM (Prim)
  16 - DFS (busca em profundidade)
  17 - Roy (componentes fortemente conexos)
  18 - DSATUR (coloracao)
  19 - Caminho minimo (A*)
  20 - PCV com Algoritmo Genetico (T3)
 TESTES
  21 - Testar um arquivo (carrega e roda o algoritmo do nome)
  22 - Bateria de testes do DSATUR (esperado x obtido)
  0  - Sair
```

### Estrutura do projeto

```
src/main/java/
├── Main.java                 menu e leitura do teclado
├── GrafoTeste.java           grafos montados no codigo: A..G e o grafo do T3
├── ArquivoGrafo.java         salvar e carregar .json
├── grafo/
│   ├── Grafo.java            lista de adjacencia, direcionado ou nao
│   ├── Node.java             vertice (id, nome, latitude, longitude, cor)
│   └── Ligacao.java          aresta/arco (origem, destino, peso)
├── aplicacoes/
│   ├── Matrizes.java         matriz de adjacencia e de incidencia      (T1)
│   ├── Agm.java              Prim                                      (T1)
│   ├── BuscaProfundidade.java DFS                                      (T1)
│   ├── Roy.java              componentes conexas / fortemente conexas  (T1)
│   ├── CaminhoMinimo.java    A* com Haversine                          (T2)
│   └── PCVGenetico.java      Algoritmo Genetico para o PCV             (T3)
├── Coloracao/
│   └── Dsatur.java           DSATUR                                    (T2)
├── visual/
│   └── GraphStreamView.java  todos os desenhos
└── Arquivos/                 grafos de exemplo (.json)
```

---

## Arquivos de exemplo (`Arquivos/`)

O prefixo do nome diz qual algoritmo o menu 21 roda.

| Arquivo | Usado para |
|---|---|
| `agm_prim.json` | AGM (T1) |
| `roy_componentes.json` | Roy (T1) |
| `dsatur_bipartido.json`, `dsatur_petersen.json`, `dsatur_roda.json` | DSATUR (T2) |
| `mapa_parana.json` | A* com o mapa do enunciado do T2 |
| `astar_santa_catarina.json` | A* em outro mapa (T2) |
| `pcv_t3.json` | Algoritmo Genético no PCV (T3) |

---

## Declaração de uso de IA

_Os enunciados pedem que o uso de IA seja declarado: ferramenta, finalidade e em quais etapas. Preencher antes da entrega._

| Trabalho | Ferramenta | Para que foi usada |
|---|---|---|
| T1 | Claude | Para auxílio e resolução de código |
| T2 | Claude | Para auxílio, resolução, refatoração, codificação do `Main` e integração do `GraphStreamView` |
| T3 | Claude |Para auxílio e resolução de código |

## API usada para exibição do grafo

[GraphStream](https://graphstream-project.org)
