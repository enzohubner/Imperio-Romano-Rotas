package Biblioteca;

import java.util.List;
import java.util.Scanner;

public class ImperioRomano {

    private static Grafo<String> imperio;

    public static void main(String[] args) {

        imperio = new Grafo<>(false, true);

        carregarMapa();

        Scanner sc = new Scanner(System.in);

        int opcao;

        do {

            System.out.println("\n===== IMPÉRIO ROMANO =====");
            System.out.println("1 - Mostrar cidades");
            System.out.println("2 - Mostrar mapa");
            System.out.println("3 - Simular deslocamento militar");
            System.out.println("4 - Ranking estratégico");
            System.out.println("5 - Perder cidade");
            System.out.println("6 - Analisar cidade estratégica");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");

            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {

                case 1:
                    listarCidades();
                    break;

                case 2:
                    imperio.imprimirGrafo();
                    break;

                case 3:
                    simularAtaque(sc);
                    break;

                case 4:
                    rankingEstrategico();
                    break;

                case 5:
                    perderCidade(sc);
                    break;
                
                case 6:
                    analisarCidade(sc);
                    break;
                case 0:
                    System.out.println("Encerrando...");
                    break;

                default:
                    System.out.println("Opção inválida.");
            }

        } while (opcao != 0);

        sc.close();
    }

    private static void carregarMapa() {

        imperio.adicionarAresta("Roma", "Brundisium", 15);

        imperio.adicionarAresta("Brundisium", "Bizancio", 20);

        imperio.adicionarAresta("Bizancio", "Antioquia", 25);

        imperio.adicionarAresta("Antioquia", "Jerusalem", 8);

        imperio.adicionarAresta("Roma", "Mediolanum", 12);

        imperio.adicionarAresta("Mediolanum", "Lugdunum", 18);

        imperio.adicionarAresta("Roma", "Cartago", 18);

        imperio.adicionarAresta("Cartago", "Alexandria", 22);

        imperio.adicionarAresta("Alexandria", "Jerusalem", 10);

        imperio.adicionarAresta("Lugdunum", "Londinium", 15);

        imperio.adicionarAresta("Cartago", "Tarraco", 12);

        imperio.adicionarAresta("Tarraco", "Roma", 18);
    }

    private static void listarCidades() {

        System.out.println();

        for (Vertice<String> v : imperio.getVertices()) {
            System.out.println(v.getValor());
        }
    }

    private static void simularAtaque(Scanner sc) {

        System.out.println();

        listarCidades();

        System.out.print("\nCidade de origem: ");
        String origem = sc.nextLine();

        System.out.print("Cidade alvo: ");
        String destino = sc.nextLine();

        List<String> rota = imperio.dijkstra(origem, destino);

        if (rota.isEmpty()) {
            return;
        }

        float custo = calcularDistancia(rota);

        System.out.println("\nROTA ENCONTRADA");

        for (String cidade : rota) {
            System.out.println(cidade);
        }

        System.out.println("\nTempo estimado: " + custo + " dias");
    }

    private static float calcularDistancia(List<String> caminho) {

        float total = 0;

        for (int i = 0; i < caminho.size() - 1; i++) {

            String atual = caminho.get(i);

            String proximo = caminho.get(i + 1);

            for (Vertice<String> v : imperio.getVertices()) {

                if (v.getValor().equals(atual)) {

                    for (Aresta<String> a : v.getArestas()) {

                        if (a.getDestino().getValor().equals(proximo)) {

                            total += a.getPeso();
                            break;
                        }
                    }
                }
            }
        }

        return total;
    }

    private static void rankingEstrategico() {

        System.out.println("\n===== RANKING ESTRATÉGICO =====\n");

        String melhorCidade = "";
        int maiorPontuacao = -1;

        for (Vertice<String> v : imperio.getVertices()) {

            String cidade = v.getValor();

            int conexoes = imperio.grauEmissao(cidade);

            int bonusHistorico = 0;
            int impactoPerda = 0;

            switch (cidade) {

                case "Roma":
                    bonusHistorico = 100;
                    impactoPerda = 100;
                    break;

                case "Bizancio":
                    bonusHistorico = 80;
                    impactoPerda = 90;
                    break;

                case "Alexandria":
                    bonusHistorico = 70;
                    impactoPerda = 80;
                    break;

                case "Antioquia":
                    bonusHistorico = 60;
                    impactoPerda = 70;
                    break;

                case "Cartago":
                    bonusHistorico = 50;
                    impactoPerda = 50;
                    break;

                case "Jerusalem":
                    bonusHistorico = 40;
                    impactoPerda = 40;
                    break;

                case "Mediolanum":
                    bonusHistorico = 30;
                    impactoPerda = 30;
                    break;

                default:
                    bonusHistorico = 10;
                    impactoPerda = 10;
            }

            int pontuacao =
                    (conexoes * 20)
                    + bonusHistorico
                    + impactoPerda;

            System.out.println(
                    cidade
                    + " | Conexões: " + conexoes
                    + " | Bônus Histórico: " + bonusHistorico
                    + " | Impacto da Perda: " + impactoPerda
                    + " | Pontuação Final: " + pontuacao
            );

            if (pontuacao > maiorPontuacao) {

                maiorPontuacao = pontuacao;
                melhorCidade = cidade;
            }
        }

        System.out.println(
                "\nCidade mais estratégica do Império: "
                + melhorCidade
                + " (" + maiorPontuacao + " pontos)"
        );
    }

    private static void perderCidade(Scanner sc) {

        listarCidades();

        System.out.print("\nCidade perdida: ");

        String cidade = sc.nextLine();

        if (!imperio.existeVertice(cidade)) {

            System.out.println("Cidade não encontrada.");
            return;
        }

        int conexoesAntes = imperio.grauEmissao(cidade);

        int totalArestasAntes = 0;

        for (Vertice<String> v : imperio.getVertices()) {
            totalArestasAntes += v.getArestas().size();
        }

        imperio.removerVertice(cidade);

        int totalArestasDepois = 0;

        for (Vertice<String> v : imperio.getVertices()) {
            totalArestasDepois += v.getArestas().size();
        }

        int rotasPerdidas =
                totalArestasAntes -
                totalArestasDepois;

        System.out.println("\n===== RELATÓRIO DE IMPACTO =====");

        System.out.println("Cidade perdida: " + cidade);

        System.out.println(
                "Conexões estratégicas perdidas: "
                + conexoesAntes
        );

        System.out.println(
                "Rotas removidas do império: "
                + rotasPerdidas
        );

        if (conexoesAntes >= 4) {

            System.out.println(
                    "Impacto: CRÍTICO"
            );

        } else if (conexoesAntes >= 2) {

            System.out.println(
                    "Impacto: MODERADO"
            );

        } else {

            System.out.println(
                    "Impacto: BAIXO"
            );
        }

        System.out.println(
                "Cidades restantes: "
                + imperio.getOrdem()
        );
    }

    private static void analisarCidade(Scanner sc) {

        listarCidades();

        System.out.print("\nCidade: ");

        String cidade = sc.nextLine();

        int grau = imperio.grauEmissao(cidade);

        if (grau == -1) {

            System.out.println("Cidade não encontrada.");
            return;
        }

        System.out.println("\n===== ANÁLISE =====");

        System.out.println("Cidade: " + cidade);

        System.out.println(
                "Conexões: " + grau
        );

        if (grau >= 4) {

            System.out.println(
                    "Função: HUB PRINCIPAL"
            );

        } else if (grau >= 2) {

            System.out.println(
                    "Função: CENTRO REGIONAL"
            );

        } else {

            System.out.println(
                    "Função: CIDADE SECUNDÁRIA"
            );
        }
    }
}