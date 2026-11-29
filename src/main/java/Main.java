import Coloracao.Dsatur;
import aplicacoes.Agm;
import aplicacoes.BuscaProfundidade;
import aplicacoes.CaminhoMinimo;
import aplicacoes.Matrizes;
import aplicacoes.PCVGenetico;
import aplicacoes.Roy;
import grafo.Grafo;
import grafo.Ligacao;
import grafo.Node;
import visual.GraphStreamView;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    // Grafo que o menu esta usando agora (e o nome dele, para mostrar no menu)
    static Grafo grafo = new Grafo(new ArrayList<>(), false);
    static String nomeGrafo = "vazio";

    // Resultado esperado dos arquivos de teste do DSATUR (numero minimo de cores conhecido)
    static final Map<String, Integer> CORES_ESPERADAS = new LinkedHashMap<>();
    static {
        CORES_ESPERADAS.put("dsatur_bipartido.json", 2);
        CORES_ESPERADAS.put("dsatur_roda.json", 4);
        CORES_ESPERADAS.put("dsatur_petersen.json", 3);
    }

    public static void main(String[] args) {

        int opcao;
        do {
            mostrarMenu();
            opcao = lerInteiro("Opcao: ");
            switch (opcao) {
                // ARQUIVO
                case 1 -> carregarArquivo();
                case 2 -> salvarArquivo();
                case 3 -> novoGrafo();
                case 4 -> {
                    System.out.println("  1 - Grafo de teste A..G");
                    System.out.println("  2 - Grafo do T3 (PCV, 10 cidades, deposito = 1)");
                    if (lerInteiro("Qual? ") == 2) {
                        grafo = GrafoTeste.criarT3();
                        nomeGrafo = "grafo do T3 - PCV (codigo)";
                    } else {
                        grafo = GrafoTeste.criar(lerSimNao("Direcionado? (s/n): "));
                        nomeGrafo = "grafo de teste A..G (codigo)";
                    }
                    System.out.println("Grafo carregado: " + nomeGrafo);
                }
                case 5 -> {
                    // atalho: carrega direto o arquivo mapa_parana.json da pasta de arquivos
                    try {
                        grafo = ArquivoGrafo.carregar("mapa_parana");
                        nomeGrafo = "mapa_parana.json";
                        System.out.println("Mapa do Parana carregado: " + grafo.getVertices() + " cidades.");
                    } catch (Exception e) {
                        System.out.println("Nao foi possivel carregar mapa_parana.json: " + e.getMessage());
                    }
                }
                // EDITAR
                case 6 -> adicionarVertice();
                case 7 -> removerVertice();
                case 8 -> editarVertice();
                case 9 -> adicionarAresta();
                case 10 -> removerAresta();
                case 11 -> editarAresta();
                // VISUALIZAR
                case 12 -> mostrarGrafo();
                case 13 -> listarGrafo();
                case 14 -> mostrarMatrizes();
                // ALGORITMOS
                case 15 -> executarAGM();
                case 16 -> executarDFS(false);
                case 17 -> executarRoy();
                case 18 -> executarDsatur();
                case 19 -> executarCaminhoMinimo();
                case 20 -> executarPCV();
                // TESTES
                case 21 -> testarArquivo();
                case 22 -> bateriaDsatur();
                case 0 -> System.out.println("Programa encerrado.");
                default -> System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);

        scanner.close();
        System.exit(0); // fecha tambem as janelas do GraphStream que ficaram abertas
    }

    public static void mostrarMenu() {
        System.out.println("\n================ GRAFO ================");
        System.out.println("Atual: " + nomeGrafo);
        System.out.println("Vertices: " + grafo.getVertices()
                + " | Arestas: " + grafo.getLinhas()
                + " | " + (grafo.isDirecionada() ? "Direcionado" : "Nao direcionado"));
        System.out.println("---------------------------------------");
        System.out.println(" ARQUIVO");
        System.out.println("  1  - Carregar grafo de arquivo (pasta " + ArquivoGrafo.PASTA + ")");
        System.out.println("  2  - Salvar grafo em arquivo");
        System.out.println("  3  - Novo grafo vazio");
        System.out.println("  4  - Grafo feito no codigo (teste A..G ou grafo do T3/PCV)");
        System.out.println("  5  - Mapa do Parana (arquivo mapa_parana.json)");
        System.out.println(" EDITAR");
        System.out.println("  6  - Adicionar vertice     9  - Adicionar aresta");
        System.out.println("  7  - Remover vertice       10 - Remover aresta");
        System.out.println("  8  - Editar vertice        11 - Editar aresta");
        System.out.println(" VISUALIZAR");
        System.out.println("  12 - Desenhar grafo");
        System.out.println("  13 - Listar vertices e arestas (texto)");
        System.out.println("  14 - Mostrar matrizes");
        System.out.println(" ALGORITMOS");
        System.out.println("  15 - AGM (Prim)");
        System.out.println("  16 - DFS (busca em profundidade)");
        System.out.println("  17 - Roy (componentes fortemente conexos)");
        System.out.println("  18 - DSATUR (coloracao)");
        System.out.println("  19 - Caminho minimo (A*)");
        System.out.println("  20 - PCV com Algoritmo Genetico (T3)");
        System.out.println(" TESTES");
        System.out.println("  21 - Testar um arquivo (carrega e roda o algoritmo do nome)");
        System.out.println("  22 - Bateria de testes do DSATUR (esperado x obtido)");
        System.out.println("  0  - Sair");
        System.out.println("=======================================");
    }

    // =====================================================================
    // ARQUIVO
    // =====================================================================

    /** Mostra os .json da pasta e deixa escolher por numero ou nome. Devolve o nome escolhido. */
    public static String escolherArquivo() {
        List<String> arquivos;
        try {
            arquivos = ArquivoGrafo.listarArquivos();
        } catch (Exception e) {
            System.out.println("Nao foi possivel ler a pasta " + ArquivoGrafo.PASTA + ": " + e.getMessage());
            return null;
        }

        if (arquivos.isEmpty()) {
            System.out.println("Nenhum .json na pasta " + ArquivoGrafo.pasta());
        } else {
            System.out.println("Arquivos em " + ArquivoGrafo.pasta() + ":");
            for (int i = 0; i < arquivos.size(); i++) {
                System.out.printf("  %2d - %s%n", i + 1, arquivos.get(i));
            }
        }

        String escolha = lerTexto("Numero ou nome do arquivo: ");
        try {
            int numero = Integer.parseInt(escolha);
            if (numero >= 1 && numero <= arquivos.size()) return arquivos.get(numero - 1);
        } catch (NumberFormatException e) {
            // nao e numero: usa o texto como nome
        }
        return escolha;
    }

    /** Carrega o arquivo e troca o grafo atual. Devolve o nome carregado (ou null se falhou). */
    public static String carregarArquivo() {
        System.out.println("\n--- CARREGAR GRAFO ---");
        String nome = escolherArquivo();
        if (nome == null) return null;

        try {
            grafo = ArquivoGrafo.carregar(nome);
            nomeGrafo = nome;
            System.out.println("Grafo carregado (" + nome + "): " + grafo.getVertices() + " vertices, "
                    + grafo.getLinhas() + " arestas, "
                    + (grafo.isDirecionada() ? "direcionado." : "nao direcionado."));
            return nome;
        } catch (Exception e) {
            System.out.println("Nao foi possivel carregar: " + e.getMessage());
            return null;
        }
    }

    public static void salvarArquivo() {
        System.out.println("\n--- SALVAR GRAFO ---");
        String nome = lerTexto("Nome do arquivo (vai para a pasta " + ArquivoGrafo.PASTA + "): ");
        try {
            System.out.println("Grafo salvo em " + ArquivoGrafo.salvar(grafo, nome));
            nomeGrafo = nome;
        } catch (Exception e) {
            System.out.println("Nao foi possivel salvar: " + e.getMessage());
        }
    }

    public static void novoGrafo() {
        boolean direcionado = lerSimNao("O grafo sera direcionado? (s/n): ");
        grafo = new Grafo(new ArrayList<>(), direcionado);
        nomeGrafo = "novo (nao salvo)";
        System.out.println("Grafo vazio criado.");
    }

    // =====================================================================
    // EDITAR
    // =====================================================================

    public static void adicionarVertice() {
        System.out.println("\n--- ADICIONAR VERTICE ---");

        int id = lerInteiro("ID: ");
        if (buscarVerticePorId(grafo, id) != null) {
            System.out.println("Ja existe um vertice com esse ID.");
            return;
        }

        String nome = lerTexto("Nome: ");
        grafo.addVertice(new Node(id, nome));
        System.out.println("Vertice adicionado.");
    }

    public static void removerVertice() {
        System.out.println("\n--- REMOVER VERTICE ---");
        if (grafoVazio()) return;

        imprimirVertices();
        Node vertice = buscarVerticePorId(grafo, lerInteiro("ID: "));
        if (vertice == null) {
            System.out.println("Vertice nao encontrado.");
            return;
        }

        removerVerticeSeguro(grafo, vertice);
        System.out.println("Vertice removido.");
    }

    public static void editarVertice() {
        System.out.println("\n--- EDITAR VERTICE ---");
        if (grafoVazio()) return;

        imprimirVertices();
        Node vertice = buscarVerticePorId(grafo, lerInteiro("ID: "));
        if (vertice == null) {
            System.out.println("Vertice nao encontrado.");
            return;
        }

        System.out.println("Nome atual: " + vertice.getNome());
        vertice.setNome(lerTexto("Novo nome: "));
        System.out.println("Vertice alterado.");
    }

    public static void adicionarAresta() {
        System.out.println("\n--- ADICIONAR ARESTA ---");
        if (grafo.getVertices() < 1) {
            System.out.println("E necessario ter vertices antes.");
            return;
        }

        imprimirVertices();
        Node origem = buscarVerticePorId(grafo, lerInteiro("ID origem: "));
        if (origem == null) {
            System.out.println("Origem nao encontrada.");
            return;
        }

        Node destino = buscarVerticePorId(grafo, lerInteiro("ID destino: "));
        if (destino == null) {
            System.out.println("Destino nao encontrado.");
            return;
        }

        grafo.addAresta(origem, destino, lerInteiro("Peso: "));
        System.out.println("Aresta adicionada.");
    }

    public static void removerAresta() {
        System.out.println("\n--- REMOVER ARESTA ---");
        Ligacao ligacao = pedirAresta();
        if (ligacao == null) return;

        grafo.removeAresta(ligacao);
        System.out.println("Aresta removida.");
    }

    public static void editarAresta() {
        System.out.println("\n--- EDITAR ARESTA ---");
        Ligacao ligacao = pedirAresta();
        if (ligacao == null) return;

        System.out.println("Peso atual: " + ligacao.getPeso());
        ligacao.setPeso(lerInteiro("Novo peso: "));
        System.out.println("Aresta alterada.");
    }

    /** Pede origem e destino e devolve a aresta entre eles (ou null). */
    private static Ligacao pedirAresta() {
        if (grafo.getLinhas() == 0) {
            System.out.println("Nao existem arestas.");
            return null;
        }

        imprimirVertices();
        Node origem = buscarVerticePorId(grafo, lerInteiro("ID origem: "));
        Node destino = buscarVerticePorId(grafo, lerInteiro("ID destino: "));
        if (origem == null || destino == null) {
            System.out.println("Vertice nao encontrado.");
            return null;
        }

        Ligacao ligacao = buscarAresta(grafo, origem, destino);
        if (ligacao == null) System.out.println("Aresta nao encontrada.");
        return ligacao;
    }

    public static Node buscarVerticePorId(Grafo grafo, int id) {
        for (Node vertice : grafo.getListaDeAdjacencia()) {
            if (vertice.getId() == id) return vertice;
        }
        return null;
    }

    public static Ligacao buscarAresta(Grafo grafo, Node origem, Node destino) {
        for (Node vertice : grafo.getListaDeAdjacencia()) {
            for (Ligacao ligacao : vertice.getAdjacencia()) {
                boolean ida = ligacao.getOrigem() == origem && ligacao.getDestino() == destino;
                boolean volta = ligacao.getOrigem() == destino && ligacao.getDestino() == origem;
                if (ida || (!grafo.isDirecionada() && volta)) return ligacao;
            }
        }
        return null;
    }

    public static void removerVerticeSeguro(Grafo grafo, Node vertice) {
        List<Ligacao> linhasParaRemover = new ArrayList<>();

        for (Node atual : grafo.getListaDeAdjacencia()) {
            for (Ligacao ligacao : atual.getAdjacencia()) {
                if ((ligacao.getOrigem() == vertice || ligacao.getDestino() == vertice)
                        && !linhasParaRemover.contains(ligacao)) {
                    linhasParaRemover.add(ligacao);
                }
            }
        }

        for (Ligacao ligacao : linhasParaRemover) {
            ligacao.getOrigem().removeAdjacencia(ligacao);
            ligacao.getDestino().removeAdjacencia(ligacao);
        }

        grafo.getListaDeAdjacencia().remove(vertice);
        grafo.setVertices(grafo.getListaDeAdjacencia().size());
        grafo.setLinhas(Math.max(0, grafo.getLinhas() - linhasParaRemover.size()));
    }

    // =====================================================================
    // VISUALIZAR
    // =====================================================================

    public static void mostrarGrafo() {
        if (grafoVazio()) return;
        GraphStreamView.exibir(grafo);
    }

    public static void listarGrafo() {
        if (grafoVazio()) return;
        System.out.println("\n--- VERTICES ---");
        imprimirVertices();
        System.out.println("\n--- ARESTAS ---");
        grafo.mostrarLista();
    }

    public static void mostrarMatrizes() {
        if (grafoVazio()) return;

        System.out.println("\n--- MATRIZ DE ADJACENCIA ---");
        imprimirMatriz(Matrizes.matrizAdjacencia(grafo));

        System.out.println("\n--- MATRIZ DE INCIDENCIA ---");
        imprimirMatriz(Matrizes.matrizIncidencia(grafo));
    }

    public static void imprimirMatriz(int[][] matriz) {
        for (int[] linha : matriz) {
            for (int valor : linha) System.out.print(valor + "\t");
            System.out.println();
        }
    }

    /** Mostra "id - nome" de cada vertice (os ids de arquivo sao gerados 1, 2, 3...). */
    public static void imprimirVertices() {
        for (Node v : grafo.getListaDeAdjacencia()) {
            System.out.printf("  %3d - %s%n", v.getId(), v.getNome());
        }
    }

    // =====================================================================
    // ALGORITMOS
    // =====================================================================

    public static void executarAGM() {
        if (grafoVazio()) return;
        if (grafo.isDirecionada()) {
            System.out.println("AGM nao pode ser executada em grafo direcionado.");
            return;
        }

        Grafo agm = Agm.calcularAgm(grafo);
        System.out.println("AGM calculada. Peso total: " + agm.getPesoTotal());
        GraphStreamView.exibirAgm(grafo, agm);
    }

    /** @param automatico true = comeca pelo primeiro vertice sem perguntar (usado nos testes) */
    public static void executarDFS(boolean automatico) {
        if (grafoVazio()) return;
        System.out.println("\n--- BUSCA EM PROFUNDIDADE ---");

        Node inicio;
        if (automatico) {
            inicio = grafo.getListaDeAdjacencia().get(0);
            System.out.println("Comecando por: " + inicio.getNome());
        } else {
            imprimirVertices();
            inicio = buscarVerticePorId(grafo, lerInteiro("ID inicial: "));
            if (inicio == null) {
                System.out.println("Vertice nao encontrado.");
                return;
            }
        }

        int indice = grafo.getListaDeAdjacencia().indexOf(inicio);
        List<Node> ordem = BuscaProfundidade.executar(grafo, indice);
        System.out.println("DFS executada.");
        GraphStreamView.exibirDFS(grafo, ordem);
    }

    public static void executarRoy() {
        if (grafoVazio()) return;
        List<List<Node>> componentes = Roy.executar(grafo);
        System.out.println("Roy executado. Componentes encontrados: " + componentes.size());
        GraphStreamView.exibirRoy(grafo, componentes);
    }

    public static void executarDsatur() {
        if (grafoVazio()) return;

        // O enunciado pede o grafo ORIGINAL e o grafo COLORIDO: abre as duas janelas
        GraphStreamView.exibir(grafo);

        Dsatur dsatur = new Dsatur();
        dsatur.dsatur(null, grafo, null);
        int cores = dsatur.getQuantidadeCores();

        System.out.println("DSATUR executado. Cores usadas: " + cores
                + (coloracaoValida(grafo) ? " (coloracao valida)" : " (ATENCAO: vizinhos com a mesma cor!)"));
        for (Node v : grafo.getListaDeAdjacencia()) {
            System.out.println("  " + v.getNome() + " -> " + nomeCor(v.getCor()));
        }

        GraphStreamView.exibirColoracao(grafo, cores);
    }

    public static void executarCaminhoMinimo() {
        if (grafoVazio()) return;
        System.out.println("\n--- CAMINHO MINIMO (A*) ---");

        if (!GraphStreamView.temCoordenadas(grafo)) {
            System.out.println("Aviso: nem todos os vertices tem latitude/longitude.");
            System.out.println("Sem coordenadas o h(n) fica 0 e o A* funciona como Dijkstra (o caminho continua correto).");
        }

        imprimirVertices();
        Node origem = buscarVerticePorId(grafo, lerInteiro("ID da cidade de ORIGEM: "));
        Node destino = buscarVerticePorId(grafo, lerInteiro("ID da cidade de DESTINO: "));
        if (origem == null || destino == null) {
            System.out.println("Vertice nao encontrado.");
            return;
        }

        CaminhoMinimo cm = new CaminhoMinimo();
        boolean achou = cm.executar(grafo, origem, destino);

        // O enunciado pede o h(n) apresentado na tela, sempre em relacao ao destino
        System.out.println("\nHeuristica h(n) - Haversine ate " + destino.getNome() + " (km):");
        for (Map.Entry<Node, Double> e : cm.getH().entrySet()) {
            System.out.printf("  %-20s %8.1f%n", e.getKey().getNome(), e.getValue());
        }

        System.out.println("\nPassos do A* (ordem em que os vertices foram fechados):");
        for (String passo : cm.getPassos()) System.out.println("  " + passo);

        if (!achou) {
            System.out.println("\nNao existe caminho de " + origem.getNome() + " ate " + destino.getNome() + ".");
            GraphStreamView.exibir(grafo);
            return;
        }

        StringBuilder rota = new StringBuilder();
        for (Node v : cm.getCaminho()) {
            if (rota.length() > 0) rota.append(" -> ");
            rota.append(v.getNome());
        }
        System.out.println("\nCaminho: " + rota);
        System.out.printf("Custo total: %.1f km%n", cm.getCustoTotal());

        GraphStreamView.exibirCaminho(grafo, cm.getCaminho(), cm.getCustoTotal());
    }

    // =====================================================================
    // PCV COM ALGORITMO GENETICO (T3)
    // =====================================================================

    public static void executarPCV() {
        if (grafoVazio()) return;
        if (grafo.getVertices() < 3) {
            System.out.println("O PCV precisa de pelo menos 3 cidades.");
            return;
        }
        System.out.println("\n--- PCV COM ALGORITMO GENETICO ---");

        // Deposito: cidade onde a rota comeca e termina (no T3 e a cidade 1)
        imprimirVertices();
        Node deposito = buscarVerticePorId(grafo, lerInteiro("ID do deposito (no T3 e o 1): "));
        if (deposito == null) {
            System.out.println("Vertice nao encontrado.");
            return;
        }

        // Parametros (padrao ou digitados, sempre dentro das faixas do enunciado)
        int populacao = 200, maxGeracoes = 50;
        double intervalo = 50, cruzamento = 70, mutacao = 1;
        System.out.println("Padrao: populacao 200 | intervalo de geracao 50% | cruzamento 70% | mutacao 1% | 50 geracoes");
        if (!lerSimNao("Usar os parametros padrao? (s/n): ")) {
            populacao   = lerInteiroFaixa("Tamanho da populacao (minimo 100): ", 100, 100000);
            intervalo   = lerDoubleFaixa("Intervalo de geracao - % substituida (1 a 100): ", 1, 100);
            cruzamento  = lerDoubleFaixa("Taxa de cruzamento % (60 a 80): ", 60, 80);
            mutacao     = lerDoubleFaixa("Taxa de mutacao % (0.5 a 1): ", 0.5, 1);
            maxGeracoes = lerInteiroFaixa("Numero maximo de geracoes (minimo 50): ", 50, 100000);
        }

        PCVGenetico ag = new PCVGenetico(grafo, deposito, populacao,
                intervalo / 100, cruzamento / 100, mutacao / 100, new Random());
        ag.gerarPopulacaoInicial();

        boolean perguntar = true;
        int limite = maxGeracoes;

        while (true) {
            // Criterio de parada: numero maximo de geracoes (com opcao de seguir mais 20)
            if (ag.getGeracao() >= limite) {
                if (lerSimNao("Chegou a " + limite + " geracoes. Rodar mais 20? (s/n): ")) {
                    limite += 20;
                } else {
                    break;
                }
            }

            // No inicio de cada geracao: pergunta se quer ver a populacao
            if (perguntar) {
                String r = lerTexto("Geracao " + (ag.getGeracao() + 1) + " - ver populacao?"
                        + " (n = nao | t = todos | 10 | 20 | a = rodar ate o fim sem perguntar): ").toLowerCase();
                if (r.startsWith("t")) mostrarPopulacao(ag, ag.getPopulacao().size());
                else if (r.equals("10")) mostrarPopulacao(ag, 10);
                else if (r.equals("20")) mostrarPopulacao(ag, 20);
                else if (r.startsWith("a")) perguntar = false;
            }

            ag.proximaGeracao();
            System.out.printf("Geracao %3d | melhor custo: %6d | melhor rota: %s%n",
                    ag.getGeracao(), ag.getMelhor().getCusto(), ag.rotaTexto(ag.getMelhor()));
        }

        PCVGenetico.Individuo melhor = ag.getMelhor();
        System.out.println("\n=========== RESULTADO ===========");
        System.out.println("Geracoes executadas: " + ag.getGeracao());
        if (!PCVGenetico.rotaValida(melhor)) {
            System.out.println("Nenhuma rota valida encontrada (todas usam ligacoes que nao existem).");
            return;
        }
        System.out.println("Melhor rota: " + ag.rotaTexto(melhor));
        System.out.println("Custo: " + melhor.getCusto());
        GraphStreamView.exibirRotaPCV(grafo, ag.rota(melhor), melhor.getCusto());
    }

    /** Mostra os "quantidade" melhores individuos (a populacao ja esta ordenada pelo custo). */
    private static void mostrarPopulacao(PCVGenetico ag, int quantidade) {
        List<PCVGenetico.Individuo> pop = ag.getPopulacao();
        for (int i = 0; i < Math.min(quantidade, pop.size()); i++) {
            PCVGenetico.Individuo ind = pop.get(i);
            System.out.printf("  %3d) %-40s custo: %7d%s%n", i + 1, ag.rotaTexto(ind), ind.getCusto(),
                    PCVGenetico.rotaValida(ind) ? "" : "  (rota impossivel)");
        }
    }

    // =====================================================================
    // TESTES
    // =====================================================================

    /**
     * Carrega um arquivo e roda o algoritmo indicado pelo comeco do nome:
     * dsatur_ -> DSATUR | agm_ -> AGM | dfs_ -> DFS | roy_ -> Roy | astar_/mapa_ -> A* | pcv_ -> AG | outro -> so desenha
     */
    public static void testarArquivo() {
        System.out.println("\n--- TESTAR ARQUIVO ---");
        String nome = carregarArquivo();
        if (nome == null || grafoVazio()) return;

        String n = nome.toLowerCase();
        if (n.startsWith("dsatur_")) {
            executarDsatur();
            Integer esperado = CORES_ESPERADAS.get(n.endsWith(".json") ? n : n + ".json");
            if (esperado != null) System.out.println("Esperado: " + esperado + " cores.");
        } else if (n.startsWith("agm_")) {
            executarAGM();
        } else if (n.startsWith("dfs_")) {
            executarDFS(true);
        } else if (n.startsWith("roy_")) {
            executarRoy();
        } else if (n.startsWith("astar_") || n.startsWith("mapa_")) {
            executarCaminhoMinimo();
        } else if (n.startsWith("pcv_")) {
            executarPCV();
        } else {
            System.out.println("Nome sem prefixo de algoritmo: so desenhando o grafo.");
            mostrarGrafo();
        }
    }

    /** Roda o DSATUR em todos os dsatur_*.json e compara com o numero de cores esperado. */
    public static void bateriaDsatur() {
        System.out.println("\n--- BATERIA DE TESTES DO DSATUR ---");
        List<String> arquivos;
        try {
            arquivos = ArquivoGrafo.listarArquivos().stream()
                    .filter(a -> a.toLowerCase().startsWith("dsatur_")).toList();
        } catch (Exception e) {
            System.out.println("Nao foi possivel ler a pasta: " + e.getMessage());
            return;
        }
        if (arquivos.isEmpty()) {
            System.out.println("Nenhum dsatur_*.json na pasta " + ArquivoGrafo.PASTA + ".");
            return;
        }

        System.out.printf("%-26s %4s %4s %8s %8s %8s%n", "Arquivo", "V", "E", "Esperado", "Obtido", "Valida");
        int ok = 0;
        for (String nome : arquivos) {
            try {
                Grafo g = ArquivoGrafo.carregar(nome);
                Dsatur dsatur = new Dsatur();
                dsatur.dsatur(null, g, null);
                int obtido = dsatur.getQuantidadeCores();
                Integer esperado = CORES_ESPERADAS.get(nome);
                boolean valida = coloracaoValida(g);
                if (valida && (esperado == null || esperado == obtido)) ok++;
                System.out.printf("%-26s %4d %4d %8s %8d %8s%n", nome, g.getVertices(), g.getLinhas(),
                        esperado == null ? "-" : esperado, obtido, valida ? "sim" : "NAO");
            } catch (Exception e) {
                System.out.printf("%-26s ERRO: %s%n", nome, e.getMessage());
            }
        }
        System.out.println(ok + " de " + arquivos.size() + " testes OK.");
        System.out.println("(Use a opcao 21 para ver qualquer um deles desenhado.)");
    }

    /** Confere se nenhuma aresta liga dois vertices da mesma cor (lacos sao ignorados). */
    public static boolean coloracaoValida(Grafo g) {
        for (Node v : g.getListaDeAdjacencia()) {
            for (Ligacao l : v.getAdjacencia()) {
                Node a = l.getOrigem(), b = l.getDestino();
                if (a != b && a.getCor() != null && a.getCor().equals(b.getCor())) return false;
            }
        }
        return true;
    }

    private static String nomeCor(Color c) {
        if (c == null) return "sem cor";
        if (c.equals(Color.RED)) return "vermelho";
        if (c.equals(Color.BLUE)) return "azul";
        if (c.equals(Color.GREEN)) return "verde";
        if (c.equals(Color.YELLOW)) return "amarelo";
        if (c.equals(Color.ORANGE)) return "laranja";
        if (c.equals(Color.MAGENTA)) return "magenta";
        if (c.equals(Color.CYAN)) return "ciano";
        return String.format("rgb(%d,%d,%d)", c.getRed(), c.getGreen(), c.getBlue());
    }

    // =====================================================================
    // ENTRADA
    // =====================================================================

    private static boolean grafoVazio() {
        if (grafo.getVertices() == 0) {
            System.out.println("O grafo esta vazio.");
            return true;
        }
        return false;
    }

    public static boolean lerSimNao(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String r = scanner.nextLine().trim().toLowerCase();
            if (r.startsWith("s")) return true;
            if (r.startsWith("n")) return false;
            System.out.println("Responda s ou n.");
        }
    }

    public static int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();
            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro.");
            }
        }
    }

    public static int lerInteiroFaixa(String mensagem, int min, int max) {
        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor >= min && valor <= max) return valor;
            System.out.println("Valor fora da faixa (" + min + " a " + max + ").");
        }
    }

    /** Le numero com casas decimais (aceita 0.5 ou 0,5) dentro da faixa. */
    public static double lerDoubleFaixa(String mensagem, double min, double max) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim().replace(',', '.');
            try {
                double valor = Double.parseDouble(entrada);
                if (valor >= min && valor <= max) return valor;
                System.out.println("Valor fora da faixa (" + min + " a " + max + ").");
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero.");
            }
        }
    }

    public static String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.println("O texto nao pode ficar vazio.");
        }
    }
}