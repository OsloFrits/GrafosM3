import grafo.Grafo;
import grafo.Node;

import java.util.ArrayList;

public class GrafoTeste {

    public static Grafo criar(boolean direcionado) {

        Grafo grafo = new Grafo(new ArrayList<>(), direcionado);

        Node a = new Node(1, "A");
        Node b = new Node(2, "B");
        Node c = new Node(3, "C");
        Node d = new Node(4, "D");
        Node e = new Node(5, "E");
        Node f = new Node(6, "F");
        Node g = new Node(7, "G");

        grafo.addVertice(a);
        grafo.addVertice(b);
        grafo.addVertice(c);
        grafo.addVertice(d);
        grafo.addVertice(e);
        grafo.addVertice(f);
        grafo.addVertice(g);

        grafo.addAresta(a, b, 7);
        grafo.addAresta(a, c, 4);
        grafo.addAresta(a, d, 9);

        grafo.addAresta(b, c, 2);
        grafo.addAresta(b, e, 6);

        grafo.addAresta(c, d, 3);
        grafo.addAresta(c, f, 5);

        grafo.addAresta(d, e, 1);
        grafo.addAresta(e, g, 4);

        return grafo;
    }

    /**
     * Grafo do enunciado do T3 (PCV com Algoritmo Genetico).
     * 10 cidades (nao existem as cidades 5, 6, 7 e 11) e 21 estradas, nao direcionado.
     * O deposito e a cidade 1.
     */
    public static Grafo criarT3() {

        Grafo grafo = new Grafo(new ArrayList<>(), false);

        Node c1  = new Node(1, "1");
        Node c2  = new Node(2, "2");
        Node c3  = new Node(3, "3");
        Node c4  = new Node(4, "4");
        Node c8  = new Node(8, "8");
        Node c9  = new Node(9, "9");
        Node c10 = new Node(10, "10");
        Node c12 = new Node(12, "12");
        Node c13 = new Node(13, "13");
        Node c14 = new Node(14, "14");

        grafo.addVertice(c1);
        grafo.addVertice(c2);
        grafo.addVertice(c3);
        grafo.addVertice(c4);
        grafo.addVertice(c8);
        grafo.addVertice(c9);
        grafo.addVertice(c10);
        grafo.addVertice(c12);
        grafo.addVertice(c13);
        grafo.addVertice(c14);

        grafo.addAresta(c1, c2, 20);
        grafo.addAresta(c1, c8, 29);
        grafo.addAresta(c1, c12, 29);
        grafo.addAresta(c1, c13, 37);

        grafo.addAresta(c2, c3, 25);
        grafo.addAresta(c2, c8, 28);
        grafo.addAresta(c2, c12, 39);

        grafo.addAresta(c3, c4, 25);
        grafo.addAresta(c3, c8, 30);
        grafo.addAresta(c3, c13, 54);

        grafo.addAresta(c4, c9, 23);
        grafo.addAresta(c4, c10, 33);
        grafo.addAresta(c4, c14, 56);

        grafo.addAresta(c8, c12, 25);
        grafo.addAresta(c8, c13, 22);

        grafo.addAresta(c9, c10, 26);
        grafo.addAresta(c9, c13, 34);
        grafo.addAresta(c9, c14, 32);

        grafo.addAresta(c10, c14, 30);

        grafo.addAresta(c12, c13, 27);
        grafo.addAresta(c13, c14, 24);

        return grafo;
    }
}
