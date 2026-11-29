## Enunciado do trabalho

<img src="./M2.jpg" width="100%">

---

## T3 (M3) – Algoritmo Genético no PCV

**Como rodar:** menu `4` → `2` (carrega o grafo do enunciado, montado à mão em `GrafoTeste.criarT3()`) → menu `20`.
O mesmo grafo também está salvo em `Arquivos/pcv_t3.json` (menu `21` → `pcv_t3` carrega e já roda o AG).

**Arquivos novos/alterados**
- `aplicacoes/PCVGenetico.java` – o algoritmo genético (não lê teclado).
- `Main.java` – opção 20 (pergunta parâmetros, mostra a população e chama o desenho).
- `GrafoTeste.java` – `criarT3()`, o grafo do enunciado (10 cidades, 21 arestas).
- `visual/GraphStreamView.java` – `exibirRotaPCV()`, desenha a melhor rota e o custo.

**Como o AG funciona**
| Item do enunciado | Como foi feito |
|---|---|
| Indivíduo | Rota `1, ..., 1`. Os genes são só as cidades do meio; o depósito fica fixo. |
| Custo | Soma dos pesos. Ligação que não existe custa `INFINITO = 100000`, então a rota impossível vai para o fim da população. |
| População inicial | Aleatória (embaralha as cidades). Mínimo 100, padrão 200. |
| Seleção para cruzamento | **Torneio** de 3: sorteia 3 e fica o de menor custo. |
| Cruzamento | **PMX** com 2 pontos de corte aleatórios (taxa 60%–80%, padrão 70%). |
| Mutação | Cada gene tem a taxa (0,5%–1%, padrão 1%) de trocar de lugar com outro. |
| Nova população | **Elitista**: os melhores ficam; os piores (intervalo de geração, padrão 50%) são trocados pelos filhos. Filho repetido não entra. |
| Parada | Máximo de gerações (mínimo 50) com a opção de seguir mais 20. |
| Acompanhamento | Antes de cada geração pergunta se quer ver a população (todos, 10 ou 20 melhores). |

**Resultado no grafo do T3:** melhor rota `1,2,3,4,9,10,14,13,8,12,1` com custo **249**
(conferido por força bruta, testando as 9! = 362.880 ordens possíveis).
Com os parâmetros padrão, o AG achou o 249 em 297 de 300 execuções.
