package main;

import edu.princeton.cs.algs4.In;
import java.util.*;

public class WordNet {

    private Map<Integer, Set<String>> idToWords;
    private Map<String, Set<Integer>> wordToIds;
    private WordNetGraph graph;

    public WordNet(String synsetsFile, String hyponymsFile) {
        idToWords = new HashMap<>();
        wordToIds = new HashMap<>();
        graph = new WordNetGraph();

        parseSynsets(synsetsFile);
        parseHyponyms(hyponymsFile);
    }

    private void parseSynsets(String filename) {
        In in = new In(filename);

        while (in.hasNextLine()) {
            String line = in.readLine();
            String[] parts = line.split(",");

            int id = Integer.parseInt(parts[0]);
            String[] words = parts[1].split(" ");

            Set<String> wordSet = new HashSet<>();
            for (String w : words) {
                wordSet.add(w);

                wordToIds.putIfAbsent(w, new HashSet<>());
                wordToIds.get(w).add(id);
            }

            idToWords.put(id, wordSet);
        }
    }

    private void parseHyponyms(String filename) {
        In in = new In(filename);

        while (in.hasNextLine()) {
            String line = in.readLine();
            String[] parts = line.split(",");

            int parent = Integer.parseInt(parts[0]);

            for (int i = 1; i < parts.length; i++) {
                int child = Integer.parseInt(parts[i]);
                graph.addEdge(parent, child);
            }
        }
    }

    public Set<Integer> getIds(String word) {
        return wordToIds.getOrDefault(word, new HashSet<>());
    }

    public Set<String> getWords(int id) {
        return idToWords.getOrDefault(id, new HashSet<>());
    }

    public Set<Integer> neighbors(int id) {
        return graph.neighbors(id);
    }

    public Set<String> hyponyms(String word) {
        Set<Integer> startIds = getIds(word);

        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();

        for (int id : startIds) {
            queue.add(id);
            visited.add(id);
        }

        while (!queue.isEmpty()) {
            int current = queue.poll();

            for (int neighbor : neighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        Set<String> result = new HashSet<>();
        for (int id : visited) {
            result.addAll(getWords(id));
        }

        return result;
    }
}
