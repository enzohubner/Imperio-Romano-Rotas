package Biblioteca;

import java.util.List;

/**
 * Classe de testes manuais da biblioteca de grafos.
 *
 * Executa dois exemplos para demonstrar o funcionamento de todos os métodos:
 *
 * 1) Um grafo NÃO-DIRECIONADO e PONDERADO representando distâncias entre
 *    cidades (exemplo de problema citado no enunciado: "calcular a menor
 *    distância entre duas cidades").
 *
 * 2) Um grafo DIRECIONADO e NÃO-PONDERADO representando pré-requisitos entre
 *    disciplinas de uma grade curricular (outro exemplo citado no
 *    enunciado: "montar uma grade curricular evitando ciclos de
 *    dependência"). Esse exemplo evidencia o caminhamento a partir dos
 *    vértices com grau de recepção zero e a detecção de ciclos.
 */
public class TesteGrafo {

    public static void main(String[] args) {
        testeGrafoDeCidades();
        System.out.println();
        testeGrafoDePrerequisitos();
        System.out.println();
        testeRemocao();
        System.out.println();
        testeDeteccaoDeCiclo();
        System.out.println();
        testeDijkstra();
    }

    private static void testeGrafoDeCidades() {
        System.out.println("===== Exemplo 1: grafo de cidades (não-direcionado, ponderado) =====");
        Grafo<String> mapa = new Grafo<>(false, true);

        mapa.adicionarAresta("Vitória", "Vila Velha", 12f);
        mapa.adicionarAresta("Vitória", "Cariacica", 15f);
        mapa.adicionarAresta("Cariacica", "Viana", 20f);
        mapa.adicionarAresta("Vila Velha", "Guarapari", 30f);
        mapa.adicionarAresta("Viana", "Guarapari", 35f);
        // Serra fica isolada (sem ligação com as demais), para demonstrar
        // que a busca em largura também alcança vértices desconexos.
        mapa.adicionarVertice("Serra");

        mapa.imprimirGrafo();
        System.out.println();
        mapa.buscaEmLargura();

        System.out.println();
        System.out.println("Grau de Vitória: " + mapa.grauEmissao("Vitória"));
        System.out.println("O grafo de cidades possui ciclo? " + mapa.possuiCiclo());
    }

    private static void testeGrafoDePrerequisitos() {
        System.out.println("===== Exemplo 2: grade curricular (direcionado, não-ponderado) =====");
        // Uma aresta (A, B) representa "A é pré-requisito de B".
        Grafo<String> grade = new Grafo<>(true, false);

        grade.adicionarAresta("Fundamentos de Programação", "Estrutura de Dados", 0f);
        grade.adicionarAresta("Estrutura de Dados", "Grafos", 0f);
        grade.adicionarAresta("Matemática Discreta", "Grafos", 0f);
        grade.adicionarAresta("Estrutura de Dados", "Banco de Dados", 0f);
        // "Inglês Instrumental" não depende de nada e nada depende dela:
        // disciplina isolada, para reforçar que o caminhamento por grau de
        // recepção zero também funciona em grafos desconexos.
        grade.adicionarVertice("Inglês Instrumental");

        grade.imprimirGrafo();
        System.out.println();
        grade.caminhamentoPorGrauRecepcaoZero();

        System.out.println();
        System.out.println("Grau de recepção de 'Grafos': "
                + grade.grauRecepcao("Grafos") + " (dois pré-requisitos)");
        System.out.println("A grade curricular possui ciclo de dependência? "
                + grade.possuiCiclo());
    }

    private static void testeRemocao() {
        System.out.println("===== Exemplo 3: remoção de vértices e arestas =====");
        Grafo<Integer> g = new Grafo<>(false, false);
        g.adicionarAresta(1, 2, 0f);
        g.adicionarAresta(2, 3, 0f);
        g.adicionarAresta(3, 1, 0f);

        System.out.println("Antes de remover:");
        g.imprimirGrafo();

        g.removerAresta(3, 1);
        System.out.println("Depois de remover a aresta (3,1):");
        g.imprimirGrafo();

        g.removerVertice(2);
        System.out.println("Depois de remover o vértice 2:");
        g.imprimirGrafo();
    }

    private static void testeDeteccaoDeCiclo() {
        System.out.println("===== Exemplo 4: grade curricular COM ciclo de dependência =====");
        Grafo<String> gradeComCiclo = new Grafo<>(true, false);
        gradeComCiclo.adicionarAresta("A", "B", 0f);
        gradeComCiclo.adicionarAresta("B", "C", 0f);
        gradeComCiclo.adicionarAresta("C", "A", 0f); // fecha o ciclo A -> B -> C -> A

        System.out.println("Possui ciclo? " + gradeComCiclo.possuiCiclo());
        gradeComCiclo.caminhamentoPorGrauRecepcaoZero();
    }

    private static void testeDijkstra() {
        System.out.println("===== Exemplo 5: Algoritmo de Dijkstra =====");
        Grafo<String> mapa = new Grafo<>(false, true);

        // Criando um cenário prático: rotas de entrega
        mapa.adicionarAresta("A", "B", 4f);
        mapa.adicionarAresta("A", "C", 2f);
        mapa.adicionarAresta("B", "C", 1f);
        mapa.adicionarAresta("B", "D", 5f);
        mapa.adicionarAresta("C", "D", 8f);
        mapa.adicionarAresta("C", "E", 10f);
        mapa.adicionarAresta("D", "E", 2f);
        mapa.adicionarAresta("D", "Z", 6f);
        mapa.adicionarAresta("E", "Z", 3f);

        System.out.println("Buscando a rota mais curta de A para Z:");
        List<String> caminho = mapa.dijkstra("A", "Z");
        
        System.out.println("Caminho percorrido: " + caminho);
    }
}
