package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import java.util.*;

public class HyponymsHandler extends NgordnetQueryHandler {

    private WordNet wn;
    private NGramMap ngm;

    public HyponymsHandler(WordNet wn, NGramMap ngm) {
        this.wn = wn;
        this.ngm = ngm;
    }

    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();

        Set<String> result = null;

        for (String word : words) {
            Set<String> current = wn.hyponyms(word);

            if (result == null) {
                result = new HashSet<>(current);
            } else {
                result.retainAll(current);
            }
        }

        if (result == null) {
            return "[]";
        }

        if (q.k() == 0) {
            List<String> sorted = new ArrayList<>(result);
            Collections.sort(sorted);
            return sorted.toString();
        }

        Map<String, Double> counts = new HashMap<>();

        for (String word : result) {
            TimeSeries ts = ngm.countHistory(word, q.startYear(), q.endYear());
            double total = 0.0;

            for (double value : ts.values()) {
                total += value;
            }

            if (total > 0) {
                counts.put(word, total);
            }
        }

        List<String> topWords = new ArrayList<>(counts.keySet());
        topWords.sort((a, b) -> Double.compare(counts.get(b), counts.get(a)));

        if (topWords.size() > q.k()) {
            topWords = new ArrayList<>(topWords.subList(0, q.k()));
        }

        Collections.sort(topWords);
        return topWords.toString();
    }
}
