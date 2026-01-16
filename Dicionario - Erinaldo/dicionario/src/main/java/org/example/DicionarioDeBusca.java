package org.example;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class DicionarioDeBusca {
    private final Map<String, List<String>> tabelaHash;
    private final ArvoreBinaria arvoreSugestoes;
    private final String arquivoDados;

    // Construtor que carrega os dados uma vez (somente leitura)
    public DicionarioDeBusca(String caminhoArquivo) throws IOException {
        this.arquivoDados = caminhoArquivo;
        this.tabelaHash = new HashMap<>();
        this.arvoreSugestoes = new ArvoreBinaria();

        carregarDadosIniciais();
    }

    private void carregarDadosIniciais() throws IOException {
        List<String> linhas = Files.readAllLines(Paths.get(arquivoDados));

        for (String linha : linhas) {
            String[] partes = linha.split(":", 2);
            if (partes.length == 2) {
                String palavra = partes[0].trim().toLowerCase();
                List<String> traducoes = Arrays.stream(partes[1].split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());

                tabelaHash.put(palavra, traducoes);
                arvoreSugestoes.inserir(palavra);
            }
        }
    }

    // Metodo para busca
    public List<String> buscarTraducoes(String palavra) {
        return tabelaHash.getOrDefault(palavra.toLowerCase(), Collections.emptyList());
    }

    // Sugestões com limite para performance
    public List<String> sugerirPalavras(String prefixo, int limite) {
        return arvoreSugestoes.buscarPorPrefixo(prefixo.toLowerCase(), limite);
    }

    static class ArvoreBinaria {
        private No raiz;

        private static class No {
            final String palavra;
            No esquerda, direita;

            No(String palavra) {
                this.palavra = palavra;
            }
        }

        void inserir(String palavra) {
            raiz = inserir(raiz, palavra);
        }

        private No inserir(No no, String palavra) {
            if (no == null) return new No(palavra);

            int cmp = palavra.compareTo(no.palavra);
            if (cmp < 0) no.esquerda = inserir(no.esquerda, palavra);
            else if (cmp > 0) no.direita = inserir(no.direita, palavra);

            return no;
        }

        List<String> buscarPorPrefixo(String prefixo, int limite) {
            List<String> resultado = new ArrayList<>(limite);
            buscarPorPrefixo(raiz, prefixo, resultado, limite);
            return resultado;
        }

        private void buscarPorPrefixo(No no, String prefixo,
                                      List<String> resultado, int limite) {
            if (no == null || resultado.size() >= limite) return;

            // Busca inorder para resultados ordenados
            buscarPorPrefixo(no.esquerda, prefixo, resultado, limite);

            if (no.palavra.startsWith(prefixo) && resultado.size() < limite) {
                resultado.add(no.palavra);
            }

            buscarPorPrefixo(no.direita, prefixo, resultado, limite);
        }
    }
}