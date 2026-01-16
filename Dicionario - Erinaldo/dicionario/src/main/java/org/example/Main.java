package org.example;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // Carrega o dicionário uma vez (otimizado para busca)
            DicionarioDeBusca dicionario = new DicionarioDeBusca("dicionario.txt");

            // Exemplo de uso com foco em busca
            Scanner scanner = new Scanner(System.in);
            System.out.println("Digite uma palavra para buscar (ou 'sair' para terminar):");

            while (true) {
                System.out.print("> ");
                String entrada = scanner.nextLine().trim().toLowerCase();

                if (entrada.equals("sair")) break;

                // Busca principal
                List<String> traducoes = dicionario.buscarTraducoes(entrada);

                if (!traducoes.isEmpty()) {
                    System.out.println("Traduções: " + String.join(", ", traducoes));
                } else {
                    // Sugere palavras similares
                    System.out.println("Palavra não encontrada. Sugestões:");
                    List<String> sugestoes = dicionario.sugerirPalavras(entrada, 5);
                    sugestoes.forEach(System.out::println);
                }
            }

        } catch (IOException e) {
            System.err.println("Erro ao carregar dicionário: " + e.getMessage());
        }
    }
}