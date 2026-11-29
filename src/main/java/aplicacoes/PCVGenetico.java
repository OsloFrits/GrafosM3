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

public class PCVGenetico {
    public static final int INFINITO = 100000;

    public static final int TAMANHO_TORNEIO = 3;

    public static class Individuo {
        int[] genes;
        int custo;

        Individuo(int[] genes) {
            this.genes = genes;
        }

        public int getCusto() {
            return custo;
        }
    }

    private final int tamanhoPopulacao;
    private final double intervaloGeracao;
    private final double taxaCruzamento;
    private final double taxaMutacao;

    private final List<Node> cidades;
    private final int[][] custo;
    private final int deposito;
    private final int[] outrasCidades;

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

    private int[][] montarMatrizCustos(Grafo grafo) {
        int n = cidades.size();
        int[][] m = new int[n][n];
        for (int[] linha : m) Arrays.fill(linha, INFINITO);

        for (Node v : cidades) {
            for (Ligacao l : v.getAdjacencia()) {
                int o = cidades.indexOf(l.getOrigem());
                int d = cidades.indexOf(l.getDestino());
                m[o][d] = Math.min(m[o][d], l.getPeso());
                if (!grafo.isDirecionada()) m[d][o] = Math.min(m[d][o], l.getPeso());
            }
        }
        return m;
    }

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

    private Individuo avaliar(Individuo ind) {
        int total = 0;
        int anterior = deposito;
        for (int cidade : ind.genes) {
            total += custo[anterior][cidade];
            anterior = cidade;
        }
        total += custo[anterior][deposito];
        ind.custo = total;
        return ind;
    }

    private void ordenar() {
        populacao.sort((a, b) -> Integer.compare(a.custo, b.custo));
    }

    public void proximaGeracao() {
        int quantidadeFilhos = (int) Math.round(tamanhoPopulacao * intervaloGeracao);
        quantidadeFilhos = Math.max(1, Math.min(tamanhoPopulacao - 1, quantidadeFilhos));

        int sobreviventes = tamanhoPopulacao - quantidadeFilhos;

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
                int corte1 = random.nextInt(pai1.genes.length);
                int corte2 = random.nextInt(pai1.genes.length);
                if (corte1 > corte2) { int t = corte1; corte1 = corte2; corte2 = t; }

                filho1 = pmx(pai1.genes, pai2.genes, corte1, corte2);
                filho2 = pmx(pai2.genes, pai1.genes, corte1, corte2);
            } else {
                filho1 = pai1.genes.clone();
                filho2 = pai2.genes.clone();
            }

            mutacao(filho1);
            mutacao(filho2);

            boolean liberado = tentativas > quantidadeFilhos * 50;
            for (int[] filho : new int[][]{filho1, filho2}) {
                if (filhos.size() < quantidadeFilhos
                        && (rotasExistentes.add(Arrays.toString(filho)) || liberado)) {
                    filhos.add(avaliar(new Individuo(filho)));
                }
            }
        }

        List<Individuo> nova = new ArrayList<>(populacao.subList(0, sobreviventes));
        nova.addAll(filhos);

        populacao = nova;
        ordenar();
        geracao++;
    }

    private Individuo torneio() {
        Individuo melhor = null;
        for (int i = 0; i < TAMANHO_TORNEIO; i++) {
            Individuo sorteado = populacao.get(random.nextInt(populacao.size()));
            if (melhor == null || sorteado.custo < melhor.custo) melhor = sorteado;
        }
        return melhor;
    }

    public static int[] pmx(int[] pai1, int[] pai2, int corte1, int corte2) {
        int n = pai1.length;
        int[] filho = new int[n];
        Arrays.fill(filho, -1);

        for (int i = corte1; i <= corte2; i++) filho[i] = pai1[i];

        for (int i = corte1; i <= corte2; i++) {
            int cidade = pai2[i];
            if (contem(filho, cidade)) continue;

            int posicao = i;
            while (posicao >= corte1 && posicao <= corte2) {
                posicao = indiceDe(pai2, pai1[posicao]);
            }
            filho[posicao] = cidade;
        }

        for (int i = 0; i < n; i++) {
            if (filho[i] == -1) filho[i] = pai2[i];
        }
        return filho;
    }

    private void mutacao(int[] genes) {
        for (int i = 0; i < genes.length; i++) {
            if (random.nextDouble() < taxaMutacao) {
                int j = random.nextInt(genes.length);
                int t = genes[i]; genes[i] = genes[j]; genes[j] = t;
            }
        }
    }

    public Individuo getMelhor() {
        return populacao.get(0);
    }

    public List<Individuo> getPopulacao() {
        return populacao;
    }

    public int getGeracao() {
        return geracao;
    }

    public List<Node> rota(Individuo ind) {
        List<Node> rota = new ArrayList<>();
        rota.add(cidades.get(deposito));
        for (int g : ind.genes) rota.add(cidades.get(g));
        rota.add(cidades.get(deposito));
        return rota;
    }

    public String rotaTexto(Individuo ind) {
        StringBuilder sb = new StringBuilder();
        for (Node v : rota(ind)) {
            if (sb.length() > 0) sb.append(",");
            sb.append(v.getNome());
        }
        return sb.toString();
    }

    public static boolean rotaValida(Individuo ind) {
        return ind.custo < INFINITO;
    }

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