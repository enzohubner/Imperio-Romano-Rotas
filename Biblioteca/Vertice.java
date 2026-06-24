package Biblioteca;

import java.util.ArrayList;
import java.util.List;

/**
 * LISTA DE ADJACÊNCIAS.
 * Cada vértice guarda, dentro de si, a lista das arestas que partem dele em
 * direção aos vértices vizinhos (lista "forward"). Essa escolha é eficiente
 * em memória para grafos esparsos (poucas arestas em relação a n²) e permite
 * percorrer rapidamente os vizinhos de um vértice, o que é essencial para os
 * algoritmos de caminhamento (busca em largura, detecção de ciclo, etc).
 */
public class Vertice<T> {

    private T valor;
    private List<Aresta<T>> arestas; // lista forward

    public Vertice(T valor) {
        this.valor = valor;
        this.arestas = new ArrayList<>();
    }

    public T getValor() {
        return valor;
    }


    public List<Aresta<T>> getArestas() {
        return arestas;
    }

    public void adicionarAresta(Aresta<T> aresta) {
        this.arestas.add(aresta);
    }

    public boolean removerArestaPara(Vertice<T> destino) {
        return this.arestas.removeIf(a -> a.getDestino().equals(destino));
    }

    public boolean possuiArestaPara(Vertice<T> destino) {
        for (Aresta<T> a : arestas) {
            if (a.getDestino().equals(destino)) {
                return true;
            }
        }
        return false;
    }



    // EVITAR DUPLICATAS DE VÉRTICE
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Vertice<?> outro = (Vertice<?>) obj;
        return valor != null ? valor.equals(outro.valor) : outro.valor == null;
    }

    @Override
    public int hashCode() {
        return valor != null ? valor.hashCode() : 0;
    }


    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}