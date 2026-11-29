package aplicacoes;

import grafo.Grafo;
import grafo.Ligacao;
import grafo.Node;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Problema do Caixeiro Viajante (PCV) resolvido com Algoritmo Genetico.
 *
 * Ideia geral:
 *  - Cada INDIVIDUO e uma rota: deposito -> todas as outras cidades (em alguma ordem) -> deposito.
 *  - Os GENES sao so as cidades do meio (o deposito fica fixo no inicio e no fim).
 *  - O CUSTO (fitness) e a soma dos pesos das arestas da rota. Quanto menor, melhor.
 *  - Se duas cidades seguidas NAO tem aresta, o trecho custa INFINITO (numero enorme),
 *    entao a rota impossivel fica no fim da populacao e logo e descartada.
 *
 * Uma geracao:
 *  1. Seleciona pais por TORNEIO.
 *  2. Cruza os pais com PMX (2 pontos de corte aleatorios), conforme a taxa de cruzamento.
 *  3. Aplica MUTACAO (troca de duas cidades), conforme a taxa de mutacao.
 *  4. Nova populacao ELITISTA: os melhores da populacao atual sobrevivem e
 *     os piores (intervalo de geracao %) sao substituidos pelos filhos.
 *     Filho repetido (rota que ja esta na populacao) nao entra.
 *
 * Criterio de parada (no Main): numero maximo de geracoes (minimo 50), com opcao de +20.
 *
 * Esta classe nao le nada do teclado: quem pergunta ao usuario e o Main.
 */
public class PCVGenetico {

    /** Custo de uma ligacao que nao existe ("tendendo ao infinito"). */
    public static final int INFINITO = 100000;

    /** Quantos individuos participam de cada torneio. */
    public static final int TAMANHO_TORNEIO = 3;

    /** Um individuo = uma rota (so as cidades do meio) + o custo dela. */
    public static class Individuo {
        int[] genes;  // indices das cidades na lista de adjacencia (sem o deposito)
        int custo;

        Individuo(int[] genes) {
            this.genes = genes;
        }

        public int getCusto() {
            return custo;
        }
    }

    // ---------------- parametros ----------------
    private final int tamanhoPopulacao;
    private final double intervaloGeracao; // 0.0 a 1.0 (% da populacao substituida)
    private final double taxaCruzamento;   // 0.6 a 0.8
    private final double taxaMutacao;      // 0.005 a 0.01

    // ---------------- dados do grafo ----------------
    private final List<Node> cidades;  // mesma ordem da lista de adjacencia do grafo
    private final int[][] custo;       // matriz de custos (INFINITO onde nao tem aresta)
    private final int deposito;        // indice do deposito na lista
    private final int[] outrasCidades; // todas as cidades menos o deposito

    private final Random random;
    private List<Individuo> populacao = new ArrayList<>();
    private int geracao = 0;

    public PCVGenetico(Grafo grafo, Node deposito, int tamanhoPopulacao, double intervaloGeracao,
                       double taxaCruzamento, double taxaMutacao, Random random) {
        this.cidades = grafo.getListaDeAdjacencia();
        this.deposito = cidades.indexOf(deposito);
        this.tamanhoPopulacao = tamanhoPopulacao;
        this.intervaloGeracao = intervaloGeracao;
        this.taxaCruzamento = taxaCruzamento;
        this.taxaMutacao = taxaMutacao;
        this.random = random;
        this.custo = montarMatrizCustos(grafo);

        outrasCidades = new int[cidades.size() - 1];
        int k = 0;
        for (int i = 0; i < cidades.size(); i++) {
            if (i != this.deposito) outrasCidades[k++] = i;
        }
    }

    // =====================================================================
    // MATRIZ DE CUSTOS
    // =====================================================================

    /** custo[i][j] = peso da aresta i->j, ou INFINITO se ela nao existe. */
    private int[][] montarMatrizCustos(Grafo grafo) {
        int n = cidades.size();
        int[][] m = new int[n][n];
        for (int[] linha : m) Arrays.fill(linha, INFINITO);

        for (Node v : cidades) {
            for (Ligacao l : v.getAdjacencia()) {
                int o = cidades.indexOf(l.getOrigem());
                int d = cidades.indexOf(l.getDestino());
                // se tiver aresta repetida, fica a mais barata
                m[o][d] = Math.min(m[o][d], l.getPeso());
                if (!grafo.isDirecionada()) m[d][o] = Math.min(m[d][o], l.getPeso());
            }
        }
        return m;
    }

    // =====================================================================
    // POPULACAO INICIAL E CUSTO
    // =====================================================================

    /** Cria a populacao inicial com rotas aleatorias (embaralha as cidades). */
    public void gerarPopulacaoInicial() {
        populacao.clear();
        geracao = 0;
        for (int i = 0; i < tamanhoPopulacao; i++) {
            int[] genes = outrasCidades.clone();
            embaralhar(genes);
            populacao.add(avaliar(new Individuo(genes)));
        }
        ordenar();
    }

    /** Calcula o custo da rota: deposito -> genes... -> deposito. */
    private Individuo avaliar(Individuo ind) {
        int total = 0;
        int anterior = deposito;
        for (int cidade : ind.genes) {
            total += custo[anterior][cidade];
            anterior = cidade;
        }
        total += custo[anterior][deposito]; // volta ao deposito
        ind.custo = total;
        return ind;
    }

    /** Ordena do menor custo (melhor) para o maior (pior). */
    private void ordenar() {
        populacao.sort((a, b) -> Integer.compare(a.custo, b.custo));
    }

    // =====================================================================
    // UMA GERACAO
    // =====================================================================

    public void proximaGeracao() {
        // quantos individuos serao substituidos (intervalo de geracao), no minimo 1
        int quantidadeFilhos = (int) Math.round(tamanhoPopulacao * intervaloGeracao);
        quantidadeFilhos = Math.max(1, Math.min(tamanhoPopulacao, quantidadeFilhos));

        int sobreviventes = tamanhoPopulacao - quantidadeFilhos;

        // rotas que ja existem na proxima populacao (para nao deixar entrar copias/clones)
        Set<String> rotasExistentes = new HashSet<>();
        for (int i = 0; i < sobreviventes; i++) rotasExistentes.add(Arrays.toString(populacao.get(i).genes));

        List<Individuo> filhos = new ArrayList<>();
        int tentativas = 0;
        while (filhos.size() < quantidadeFilhos) {
            tentativas++;
            Individuo pai1 = torneio();
            Individuo pai2 = torneio();

            int[] filho1, filho2;
            if (random.nextDouble() < taxaCruzamento) {
                // dois pontos de corte aleatorios, usados nos dois filhos
                int corte1 = random.nextInt(pai1.genes.length);
                int corte2 = random.nextInt(pai1.genes.length);
                if (corte1 > corte2) { int t = corte1; corte1 = corte2; corte2 = t; }

                filho1 = pmx(pai1.genes, pai2.genes, corte1, corte2);
                filho2 = pmx(pai2.genes, pai1.genes, corte1, corte2);
            } else {
                // sem cruzamento: os filhos sao copias dos pais
                filho1 = pai1.genes.clone();
                filho2 = pai2.genes.clone();
            }

            mutacao(filho1);
            mutacao(filho2);

            // Filho repetido e descartado, senao a populacao vira um monte de copias da mesma rota
            // e o AG para de evoluir. (Em grafo muito pequeno nao da para evitar: depois de muitas
            // tentativas aceita repetido.)
            boolean liberado = tentativas > quantidadeFilhos * 50;
            for (int[] filho : new int[][]{filho1, filho2}) {
                if (filhos.size() < quantidadeFilhos
                        && (rotasExistentes.add(Arrays.toString(filho)) || liberado)) {
                    filhos.add(avaliar(new Individuo(filho)));
                }
            }
        }

        // ELITISMO: a populacao ja esta ordenada, entao os melhores ficam e os piores saem
        List<Individuo> nova = new ArrayList<>(populacao.subList(0, sobreviventes));
        nova.addAll(filhos);

        populacao = nova;
        ordenar();
        geracao++;
    }

    /** TORNEIO: sorteia alguns individuos e devolve o de menor custo. */
    private Individuo torneio() {
        Individuo melhor = null;
        for (int i = 0; i < TAMANHO_TORNEIO; i++) {
            Individuo sorteado = populacao.get(random.nextInt(populacao.size()));
            if (melhor == null || sorteado.custo < melhor.custo) melhor = sorteado;
        }
        return melhor;
    }

    /**
     * PMX (Partially Mapped Crossover) com 2 pontos de corte.
     *  1. O filho recebe do pai1 o trecho entre os cortes.
     *  2. Cada cidade do pai2 nesse trecho que ainda nao esta no filho
     *     vai para a posicao "mapeada" (segue a troca pai1 <-> pai2 ate sair do trecho).
     *  3. As posicoes que sobraram vazias sao copiadas do pai2.
     * Assim o filho continua sendo uma rota valida (cada cidade aparece uma vez so).
     */
    public static int[] pmx(int[] pai1, int[] pai2, int corte1, int corte2) {
        int n = pai1.length;
        int[] filho = new int[n];
        Arrays.fill(filho, -1);

        // 1. copia o trecho do pai1
        for (int i = corte1; i <= corte2; i++) filho[i] = pai1[i];

        // 2. encaixa as cidades do trecho do pai2 que ficaram de fora
        for (int i = corte1; i <= corte2; i++) {
            int cidade = pai2[i];
            if (contem(filho, cidade)) continue;

            int posicao = i;
            while (posicao >= corte1 && posicao <= corte2) {
                posicao = indiceDe(pai2, pai1[posicao]);
            }
            filho[posicao] = cidade;
        }

        // 3. o resto vem direto do pai2
        for (int i = 0; i < n; i++) {
            if (filho[i] == -1) filho[i] = pai2[i];
        }
        return filho;
    }

    /** MUTACAO: cada gene tem "taxaMutacao" de chance de trocar de lugar com outro gene. */
    private void mutacao(int[] genes) {
        for (int i = 0; i < genes.length; i++) {
            if (random.nextDouble() < taxaMutacao) {
                int j = random.nextInt(genes.length);
                int t = genes[i]; genes[i] = genes[j]; genes[j] = t;
            }
        }
    }

    // =====================================================================
    // RESULTADOS
    // =====================================================================

    public Individuo getMelhor() {
        return populacao.get(0);
    }

    public List<Individuo> getPopulacao() {
        return populacao;
    }

    public int getGeracao() {
        return geracao;
    }

    /** Rota completa em Nodes: deposito, cidades..., deposito (usada no desenho). */
    public List<Node> rota(Individuo ind) {
        List<Node> rota = new ArrayList<>();
        rota.add(cidades.get(deposito));
        for (int g : ind.genes) rota.add(cidades.get(g));
        rota.add(cidades.get(deposito));
        return rota;
    }

    /** Rota em texto, ex.: "1,2,3,4,9,10,14,13,12,8,1". */
    public String rotaTexto(Individuo ind) {
        StringBuilder sb = new StringBuilder();
        for (Node v : rota(ind)) {
            if (sb.length() > 0) sb.append(",");
            sb.append(v.getNome());
        }
        return sb.toString();
    }

    /** true se a rota so usa arestas que existem. */
    public static boolean rotaValida(Individuo ind) {
        return ind.custo < INFINITO;
    }

    // =====================================================================
    // AUXILIARES
    // =====================================================================

    /** Embaralha o vetor (Fisher-Yates). */
    private void embaralhar(int[] v) {
        for (int i = v.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int t = v[i]; v[i] = v[j]; v[j] = t;
        }
    }

    private static boolean contem(int[] v, int valor) {
        return indiceDe(v, valor) != -1;
    }

    private static int indiceDe(int[] v, int valor) {
        for (int i = 0; i < v.length; i++) {
            if (v[i] == valor) return i;
        }
        return -1;
    }
}
