package main;

import java.util.*;

public class WordNetGraph {

    private Map<Integer, Set<Integer>> adj;

    public WordNetGraph() {
        adj = new HashMap<>();
    }

    public void addEdge(int v, int w) {
        adj.putIfAbsent(v, new HashSet<>());
        adj.get(v).add(w);
    }

    public Set<Integer> neighbors(int v) {
        return adj.getOrDefault(v, new HashSet<>());
    }

    public Set<Integer> vertices() {
        return adj.keySet();
    }
}
