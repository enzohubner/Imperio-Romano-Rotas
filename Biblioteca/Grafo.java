package Biblioteca;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
/**
 * Implementado de forma para suportar os quatro tipos de grafos mais comuns, conforme os parâmetros
 * passados no construtor:
 *   - DIRECIONADO (dígrafo) ou NÃO-DIRECIONADO;
 *   - PONDERADO ou NÃO-PONDERADO.
 *
 * Em grafos não-direcionados, cada aresta adicionada é replicada nos dois
 * sentidos (origem->destino e destino->origem), pois fisicamente são listas
 * de adjacência "forward"; isso simula uma ligação simétrica sem precisar de
 * uma estrutura de dados diferente.
 *
 * Em grafos não-ponderados, o peso informado é ignorado e todas as arestas
 * recebem peso 1, para manter a mesma estrutura de dados em ambos os casos.
 */
public class Grafo<T> {

    private List<Vertice<T>> vertices;
    private boolean direcionado;
    private boolean ponderado;

    public Grafo(boolean direcionado, boolean ponderado) {
        this.vertices = new ArrayList<>();
        this.direcionado = direcionado;
        this.ponderado = ponderado;
    }

    public boolean isDirecionado() {
        return direcionado;
    }

    public boolean isPonderado() {
        return ponderado;
    }

    // Número de vértices do grafo.
    public int getOrdem() {
        return vertices.size();
    }

    public List<Vertice<T>> getVertices() {
        return vertices;
    }

    // (i) ADICIONAR VÉRTICE
    public Vertice<T> adicionarVertice(T valor) {
        Vertice<T> existente = obterVertice(valor);
        if (existente != null) {
            return existente;
        }
        Vertice<T> novo = new Vertice<>(valor);
        this.vertices.add(novo);
        return novo;
    }


    private Vertice<T> obterVertice(T valor) {

        for (Vertice<T> v : this.vertices) {
            if (v.getValor().equals(valor)) {
                return v;
            }
        }
        return null;
    }
    
    public boolean existeVertice(T valor) {
        return obterVertice(valor) != null;
    }


    // (ii) ADICIONAR ARESTA
    public void adicionarAresta(T origem, T destino, float peso) {
        Vertice<T> verticeOrigem = obterVertice(origem);
        if (verticeOrigem == null) {
            verticeOrigem = adicionarVertice(origem);
        }
        Vertice<T> verticeDestino = obterVertice(destino);
        if (verticeDestino == null) {
            verticeDestino = adicionarVertice(destino);
        }

        float pesoReal = this.ponderado ? peso : 1f;

        if (!verticeOrigem.possuiArestaPara(verticeDestino)) {
            verticeOrigem.adicionarAresta(new Aresta<>(verticeDestino, pesoReal));
        }

        // Em grafo não-direcionado, a ligação vale nos dois sentidos.
        if (!this.direcionado && !verticeOrigem.equals(verticeDestino)) {
            if (!verticeDestino.possuiArestaPara(verticeOrigem)) {
                verticeDestino.adicionarAresta(new Aresta<>(verticeOrigem, pesoReal));
            }
        }
    }


    // ---------------------------------------------------------------
    public boolean removerVertice(T valor) {
        Vertice<T> vertice = obterVertice(valor);
        if (vertice == null) {
            return false;
        }
        // Remove, em todos os vértices do grafo, qualquer aresta que aponte
        // para o vértice que está sendo removido.
        for (Vertice<T> outro : this.vertices) {
            outro.removerArestaPara(vertice);
        }
        this.vertices.remove(vertice);
        return true;
    }

    public boolean removerAresta(T origem, T destino) {
        Vertice<T> verticeOrigem = obterVertice(origem);
        Vertice<T> verticeDestino = obterVertice(destino);
        if (verticeOrigem == null || verticeDestino == null) {
            return false;
        }
        boolean removida = verticeOrigem.removerArestaPara(verticeDestino);
        if (!this.direcionado) {
            verticeDestino.removerArestaPara(verticeOrigem);
        }
        return removida;
    }

    // quantidade de arestas que partem do vértice. 
    public int grauEmissao(T valor) {
        Vertice<T> v = obterVertice(valor);
        if (v == null) {
            return -1;
        }
        return v.getArestas().size();
    }

    // quantidade de arestas de todo o grafo que chegam neste vértice.
    public int grauRecepcao(T valor) {
        Vertice<T> v = obterVertice(valor);
        if (v == null) {
            return -1;
        }
        int grau = 0;
        for (Vertice<T> outro : this.vertices) {
            for (Aresta<T> aresta : outro.getArestas()) {
                if (aresta.getDestino().equals(v)) {
                    grau++;
                }
            }
        }
        return grau;
    }


    // (iii) BUSCA EM LARGURA
    public void buscaEmLargura() {
        Set<Vertice<T>> marcados = new HashSet<>();
        for (Vertice<T> inicio : this.vertices) {
            if (!marcados.contains(inicio)) {
                buscaEmLarguraAPartirDe(inicio, marcados);
            }
        }
    }

    private void buscaEmLarguraAPartirDe(Vertice<T> inicio, Set<Vertice<T>> marcados) {
        Queue<Vertice<T>> fila = new LinkedList<>();
        fila.add(inicio);
        marcados.add(inicio);

        System.out.println("Busca em largura a partir do vértice: " + inicio.getValor());
        while (!fila.isEmpty()) {
            Vertice<T> atual = fila.poll();
            System.out.println("  " + atual.getValor());

            for (Aresta<T> aresta : atual.getArestas()) {
                Vertice<T> vizinho = aresta.getDestino();
                if (!marcados.contains(vizinho)) {
                    marcados.add(vizinho);
                    fila.add(vizinho);
                }
            }
        }
    }

    // CAMINHAMENTO A PARTIR DOS VÉRTICES COM GRAU DE RECEPÇÃO ZERO
    /**
     * Percorre todos os vértices do grafo partindo daqueles que não possuem
     * predecessores (grau de recepção = 0). É a base do algoritmo conhecido
     * como Ordenação Topológica (algoritmo de Kahn) e é especialmente útil
     * para representar problemas com relação de precedência entre tarefas
     * (ex: montagem de grade curricular evitando ciclos de dependência,
     * conforme sugerido no enunciado do trabalho).
     *
     * Funciona corretamente em grafos não-conexos: como o ponto de partida
     * não é um único vértice fixo, e sim TODOS os vértices de grau de
     * recepção zero, cada "ilha" desconexa do grafo que tenha sua própria
     * raiz será visitada.
     *
     * Caso o grafo possua algum ciclo, pode haver vértices que nunca
     * atingem grau de recepção zero durante o processo; esses vértices são
     * reportados ao final como não alcançados (sinal de dependência
     * circular, que deveria ser tratada/evitada pelo problema modelado).
     */
    public void caminhamentoPorGrauRecepcaoZero() {
        Map<Vertice<T>, Integer> grauRecepcaoAtual = new HashMap<>();
        for (Vertice<T> v : this.vertices) {
            grauRecepcaoAtual.put(v, 0);
        }
        for (Vertice<T> v : this.vertices) {
            for (Aresta<T> aresta : v.getArestas()) {
                Vertice<T> destino = aresta.getDestino();
                grauRecepcaoAtual.put(destino, grauRecepcaoAtual.get(destino) + 1);
            }
        }

        Queue<Vertice<T>> fila = new LinkedList<>();
        for (Vertice<T> v : this.vertices) {
            if (grauRecepcaoAtual.get(v) == 0) {
                fila.add(v);
            }
        }

        Set<Vertice<T>> visitados = new HashSet<>();
        System.out.println("Caminhamento a partir dos vértices sem predecessores:");
        while (!fila.isEmpty()) {
            Vertice<T> atual = fila.poll();
            if (visitados.contains(atual)) {
                continue;
            }
            visitados.add(atual);
            System.out.println("  " + atual.getValor());

            for (Aresta<T> aresta : atual.getArestas()) {
                Vertice<T> destino = aresta.getDestino();
                int novoGrau = grauRecepcaoAtual.get(destino) - 1;
                grauRecepcaoAtual.put(destino, novoGrau);
                if (novoGrau == 0) {
                    fila.add(destino);
                }
            }
        }
        List<Vertice<T>> naoVisitados = new ArrayList<>();
        for (Vertice<T> v : this.vertices) {
            if (!visitados.contains(v)) {
                naoVisitados.add(v);
            }
        }
        if (!naoVisitados.isEmpty()) {
            System.out.println("Aviso: os vértices a seguir não foram alcançados "
                    + "(provável existência de ciclo no grafo):");
            for (Vertice<T> v : naoVisitados) {
                System.out.println("  " + v.getValor());
            }
        }
    }


    // ---------------------------------------------------------------
    public boolean possuiCiclo() {
        if (this.direcionado) {
            return possuiCicloDirecionado();
        } else {
            return possuiCicloNaoDirecionado();
        }
    }

    private boolean possuiCicloDirecionado() {
        Set<Vertice<T>> visitados = new HashSet<>();
        Set<Vertice<T>> emProcessamento = new HashSet<>();

        for (Vertice<T> v : this.vertices) {
            if (!visitados.contains(v)) {
                if (dfsCicloDirecionado(v, visitados, emProcessamento)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCicloDirecionado(Vertice<T> atual, Set<Vertice<T>> visitados,
                                         Set<Vertice<T>> emProcessamento) {
        visitados.add(atual);
        emProcessamento.add(atual);

        for (Aresta<T> aresta : atual.getArestas()) {
            Vertice<T> vizinho = aresta.getDestino();
            if (emProcessamento.contains(vizinho)) {
                // Vizinho ainda está na pilha de recursão -> achamos um circuito
                // (isso também cobre o caso de laço: vizinho == atual).
                return true;
            }
            if (!visitados.contains(vizinho)) {
                if (dfsCicloDirecionado(vizinho, visitados, emProcessamento)) {
                    return true;
                }
            }
        }

        emProcessamento.remove(atual);
        return false;
    }

    /**
     * Detecção de ciclo em grafo não-direcionado via DFS, controlando o
     * vértice "pai" (de onde viemos), para não confundir a própria aresta de
     * volta (que existe nos dois sentidos na lista de adjacências) com um
     * ciclo real.
     */
    private boolean possuiCicloNaoDirecionado() {
        Set<Vertice<T>> visitados = new HashSet<>();
        for (Vertice<T> v : this.vertices) {
            if (!visitados.contains(v)) {
                if (dfsCicloNaoDirecionado(v, null, visitados)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCicloNaoDirecionado(Vertice<T> atual, Vertice<T> pai, Set<Vertice<T>> visitados) {
        visitados.add(atual);

        for (Aresta<T> aresta : atual.getArestas()) {
            Vertice<T> vizinho = aresta.getDestino();

            if (vizinho.equals(atual)) {
                return true;
            }
            if (!visitados.contains(vizinho)) {
                if (dfsCicloNaoDirecionado(vizinho, atual, visitados)) {
                    return true;
                }
            } else if (!vizinho.equals(pai)) { // Vizinho já visitado e diferente do vértice de onde viemos
                return true;
            }
        }
        return false;
    }

    

    // ALGORITMO DE DIJKSTRA (Caminho Mínimo)
    public List<T> dijkstra(T origem, T destino) {
        Vertice<T> vOrigem = obterVertice(origem);
        Vertice<T> vDestino = obterVertice(destino);

        List<T> caminho = new ArrayList<>();

        if (vOrigem == null || vDestino == null) {
            System.out.println("Erro: Origem ou destino não encontrados no grafo.");
            return caminho;
        }

        // Mapeia a menor distância conhecida da origem até cada vértice
        Map<Vertice<T>, Float> distancias = new HashMap<>();
        // Mapeia de onde viemos para chegar a cada vértice (para reconstruir o caminho no final)
        Map<Vertice<T>, Vertice<T>> predecessores = new HashMap<>();
        
        // Fila de prioridade para processar sempre o vértice mais próximo primeiro
        PriorityQueue<NoDijkstra> fila = new PriorityQueue<>();

  
        for (Vertice<T> v : this.vertices) {
            distancias.put(v, Float.MAX_VALUE); 
        }
        distancias.put(vOrigem, 0f);
        fila.add(new NoDijkstra(vOrigem, 0f));

     
        while (!fila.isEmpty()) {
            NoDijkstra atual = fila.poll();
            Vertice<T> u = atual.vertice;

            if (u.equals(vDestino)) {
                break;
            }

            if (atual.distancia > distancias.get(u)) {
                continue;
            }

            for (Aresta<T> aresta : u.getArestas()) {
                Vertice<T> v = aresta.getDestino();
                float pesoAresta = aresta.getPeso();
                float novaDistancia = distancias.get(u) + pesoAresta;

                if (novaDistancia < distancias.get(v)) {
                    distancias.put(v, novaDistancia);
                    predecessores.put(v, u);

                    fila.add(new NoDijkstra(v, novaDistancia));
                }
            }
        }

        
        if (distancias.get(vDestino) == Float.MAX_VALUE) {
            System.out.println("Não existe caminho de " + origem + " para " + destino);
            return caminho;
        }

        Vertice<T> passo = vDestino;
        while (passo != null) {
            caminho.add(0, passo.getValor()); 
            passo = predecessores.get(passo);
        }

        System.out.println("Distância mínima (custo) de " + origem + " até " + destino + ": " + distancias.get(vDestino));
        return caminho;
    }

    // encapsula um vértice e a distância atual dele para permitir a ordenação.
    private class NoDijkstra implements Comparable<NoDijkstra> {
        Vertice<T> vertice;
        float distancia;

        NoDijkstra(Vertice<T> vertice, float distancia) {
            this.vertice = vertice;
            this.distancia = distancia;
        }

        @Override
        public int compareTo(NoDijkstra outro) {
            return Float.compare(this.distancia, outro.distancia);
        }
    }



    public void imprimirGrafo() {
        
        String tipo = (this.direcionado ? "direcionado" : "não-direcionado") + ", " + (this.ponderado ? "ponderado" : "não-ponderado");
        System.out.println("Grafo (" + tipo + ") com " + getOrdem() + " vértice(s):");

        for (Vertice<T> v : this.vertices) {
            StringBuilder sb = new StringBuilder();
            sb.append("  ").append(v.getValor()).append(" -> [");
            List<Aresta<T>> arestas = v.getArestas();

            for (int i = 0; i < arestas.size(); i++) {
                Aresta<T> a = arestas.get(i);
                sb.append(a.getDestino().getValor());

                if (this.ponderado) {
                    sb.append("(").append(a.getPeso()).append(")");
                }
                if (i < arestas.size() - 1) {
                    sb.append(", ");
                }
            }
            sb.append("]");
            System.out.println(sb);
        }
    }
}
