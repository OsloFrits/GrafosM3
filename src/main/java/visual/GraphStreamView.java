package visual;

import grafo.Grafo;
import grafo.Ligacao;
import grafo.Node;

import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.MultiGraph;
import org.graphstream.ui.swing_viewer.SwingViewer;
import org.graphstream.ui.swing_viewer.ViewPanel;
import org.graphstream.ui.view.Viewer;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import java.awt.Color;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class GraphStreamView {
    public static int LARGURA_JANELA = 1200;
    public static int ALTURA_JANELA  = 900;
    public static double ESPACAMENTO = 2.0;
    public static Color COR_CAMINHO = new Color(0xE5, 0x39, 0x35);
    public static int ESPESSURA_CAMINHO = 5;
    public static boolean USAR_COORDENADAS = true;

    private static final String CSS =
            "graph { padding: 100px; fill-color: white; }" +
                    "node { size-mode: fit; padding: 9px; fill-color: #4a90d9; stroke-mode: plain; stroke-color: #1f4e79;" +
                    "       text-size: 16px; text-color: white; text-style: bold; text-alignment: center; }" +
                    "node.claro { text-color: black; }" +
                    "node.inicio { fill-color: #e53935; }" +
                    "node.caminho { fill-color: #e53935; stroke-color: #7f0000; }" +
                    "edge { size: 2px; fill-color: #555; text-size: 14px; text-background-mode: plain;" +
                    "       text-background-color: white; arrow-size: 12px, 6px; }" +
                    "edge.destaque { size: 5px; fill-color: #e53935; }" +
                    "edge.apagada  { fill-color: #ccc; text-color: #bbb; }";

    static {
        System.setProperty("org.graphstream.ui", "swing");
    }

    public static Graph converter(Grafo grafo, String titulo, boolean usarCores) {
        Graph g = new MultiGraph(titulo);
        g.setStrict(false);
        g.setAttribute("ui.stylesheet", CSS);
        g.setAttribute("ui.quality");
        g.setAttribute("ui.antialias");
        g.setAttribute("ui.title", titulo);

        boolean noMapa = USAR_COORDENADAS && temCoordenadas(grafo);
        double fatorLongitude = Math.cos(Math.toRadians(latitudeMedia(grafo)));

        for (Node v : grafo.getListaDeAdjacencia()) {
            org.graphstream.graph.Node n = g.addNode(String.valueOf(v.getId()));
            n.setAttribute("ui.label", v.getNome());
            if (noMapa) {
                n.setAttribute("xy", v.getLongitude() * fatorLongitude, v.getLatitude());
            }
            if (usarCores && v.getCor() != null) {
                pintar(n, v.getCor());
            }
        }
        if (noMapa) g.setAttribute("posicao.fixa", true);

        Set<Ligacao> vistas = Collections.newSetFromMap(new IdentityHashMap<>());
        int contador = 0;
        for (Node v : grafo.getListaDeAdjacencia()) {
            for (Ligacao l : v.getAdjacencia()) {
                if (!vistas.add(l)) continue;
                String origem = String.valueOf(l.getOrigem().getId());
                String destino = String.valueOf(l.getDestino().getId());
                if (g.getNode(origem) == null || g.getNode(destino) == null) continue;
                Edge e = g.addEdge("e" + (contador++), origem, destino, grafo.isDirecionada());
                e.setAttribute("ui.label", String.valueOf(l.getPeso()));
                e.setAttribute("layout.weight", ESPACAMENTO);
            }
        }
        return g;
    }

    public static Viewer exibir(Grafo grafo) {
        return mostrar(converter(grafo, "Grafo", false));
    }

    public static Viewer exibirColoracao(Grafo grafo, int quantidadeCores) {
        return mostrar(converter(grafo, "DSATUR - " + quantidadeCores + " cores", true));
    }

    public static Viewer exibirCaminho(Grafo grafo, List<Node> caminho, double custoTotal) {
        return exibirCaminho(grafo, caminho, custoTotal, COR_CAMINHO);
    }

    public static Viewer exibirCaminho(Grafo grafo, List<Node> caminho, double custoTotal, Color cor) {
        Graph g = converter(grafo, String.format("Caminho minimo - custo %.1f", custoTotal), false);
        destacarCaminho(g, grafo, caminho, cor);
        return mostrar(g);
    }

    public static Viewer exibirRotaPCV(Grafo grafo, List<Node> rota, int custo) {
        Graph g = converter(grafo, "PCV (Algoritmo Genetico) - melhor rota - custo " + custo, false);
        destacarCaminho(g, grafo, rota, COR_CAMINHO);
        for (int i = 1; i < rota.size() - 1; i++) {
            Node v = rota.get(i);
            g.getNode(String.valueOf(v.getId())).setAttribute("ui.label", v.getNome() + " (" + i + ")");
        }
        Node deposito = rota.get(0);
        org.graphstream.graph.Node d = g.getNode(String.valueOf(deposito.getId()));
        d.setAttribute("ui.label", deposito.getNome() + " (deposito) | custo total = " + custo);
        d.setAttribute("ui.style", "fill-color: #7f0000;");
        return mostrar(g);
    }

    public static void destacarCaminho(Graph g, Grafo grafo, List<Node> caminho, Color cor) {
        if (caminho == null || caminho.isEmpty()) return;
        for (Node v : caminho) {
            org.graphstream.graph.Node n = g.getNode(String.valueOf(v.getId()));
            if (n != null) pintar(n, cor);
        }
        for (int i = 0; i + 1 < caminho.size(); i++) {
            Edge e = arestaEntre(g, caminho.get(i), caminho.get(i + 1), grafo.isDirecionada());
            if (e != null) {
                e.setAttribute("ui.style", "fill-color: " + hex(cor) + "; size: " + ESPESSURA_CAMINHO + "px;");
            }
        }
    }

    public static Viewer exibirAgm(Grafo original, Grafo agm) {
        Graph g = converter(original, "AGM - peso total: " + agm.getPesoTotal(), false);
        for (int i = 0; i < g.getEdgeCount(); i++) {
            Edge e = g.getEdge(i);
            boolean naAgm = existeAresta(agm,
                    Integer.parseInt(e.getSourceNode().getId()),
                    Integer.parseInt(e.getTargetNode().getId()));
            e.setAttribute("ui.class", naAgm ? "destaque" : "apagada");
        }
        return mostrar(g);
    }

    public static Viewer exibirDFS(Grafo grafo, List<Node> ordem) {
        Graph g = converter(grafo, "DFS", false);
        for (int i = 0; i < ordem.size(); i++) {
            Node v = ordem.get(i);
            org.graphstream.graph.Node n = g.getNode(String.valueOf(v.getId()));
            n.setAttribute("ui.label", v.getNome() + " (" + (i + 1) + ")");
            if (i == 0) n.setAttribute("ui.class", "inicio");
        }
        return mostrar(g);
    }

    public static Viewer exibirRoy(Grafo grafo, List<List<Node>> componentes) {
        Graph g = converter(grafo, "Roy - " + componentes.size() + " componentes", false);
        for (int c = 0; c < componentes.size(); c++) {
            float matiz = (float) c / Math.max(1, componentes.size());
            Color cor = Color.getHSBColor(matiz, 0.65f, 0.85f);
            for (Node v : componentes.get(c)) {
                pintar(g.getNode(String.valueOf(v.getId())), cor);
            }
        }
        return mostrar(g);
    }

    private static Viewer mostrar(Graph g) {
        SwingViewer viewer = new SwingViewer(g, Viewer.ThreadingModel.GRAPH_IN_ANOTHER_THREAD);
        if (!g.hasAttribute("posicao.fixa")) {
            viewer.enableAutoLayout();
        }
        ViewPanel painel = (ViewPanel) viewer.addDefaultView(false);

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame(String.valueOf(g.getAttribute("ui.title")));
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            janela.add(painel);
            janela.setSize(LARGURA_JANELA, ALTURA_JANELA);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
        return viewer;
    }

    public static boolean temCoordenadas(Grafo grafo) {
        if (grafo.getListaDeAdjacencia().isEmpty()) return false;
        for (Node v : grafo.getListaDeAdjacencia()) {
            if (v.getLatitude() == 0 && v.getLongitude() == 0) return false;
        }
        return true;
    }

    private static double latitudeMedia(Grafo grafo) {
        double soma = 0;
        for (Node v : grafo.getListaDeAdjacencia()) soma += v.getLatitude();
        return grafo.getListaDeAdjacencia().isEmpty() ? 0 : soma / grafo.getListaDeAdjacencia().size();
    }

    private static void pintar(org.graphstream.graph.Node n, Color cor) {
        n.setAttribute("ui.style", "fill-color: " + hex(cor) + ";");
        double luminancia = 0.299 * cor.getRed() + 0.587 * cor.getGreen() + 0.114 * cor.getBlue();
        if (luminancia > 160) n.setAttribute("ui.class", "claro");
    }

    private static Edge arestaEntre(Graph g, Node a, Node b, boolean direcionado) {
        String ia = String.valueOf(a.getId()), ib = String.valueOf(b.getId());
        Edge melhor = null;
        for (int i = 0; i < g.getEdgeCount(); i++) {
            Edge e = g.getEdge(i);
            String s = e.getSourceNode().getId(), t = e.getTargetNode().getId();
            boolean liga = (s.equals(ia) && t.equals(ib)) || (!direcionado && s.equals(ib) && t.equals(ia));
            if (!liga) continue;
            if (melhor == null || peso(e) < peso(melhor)) melhor = e;
        }
        return melhor;
    }

    private static int peso(Edge e) {
        return Integer.parseInt(String.valueOf(e.getAttribute("ui.label")));
    }

    private static boolean existeAresta(Grafo grafo, int idA, int idB) {
        for (Node v : grafo.getListaDeAdjacencia()) {
            for (Ligacao l : v.getAdjacencia()) {
                int o = l.getOrigem().getId(), d = l.getDestino().getId();
                if ((o == idA && d == idB) || (o == idB && d == idA)) return true;
            }
        }
        return false;
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}