package main;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import edu.princeton.cs.algs4.In;


import static main.TimeSeries.MAX_YEAR;
import static main.TimeSeries.MIN_YEAR;

/**
 * An object that provides utility methods for making queries on the
 * Google NGrams dataset (or a subset thereof).
 *
 * An NGramMap stores pertinent data from a "words file" and a "counts
 * file". It is not a map in the strict sense, but it does provide additional
 * functionality.
 *
 * @author Josh Hug
 */
public class NGramMap {
    private Map<String, TimeSeries> wordHistories;
    private TimeSeries totalCounts;
    /**
     * Constructs an NGramMap from WORDHISTORYFILENAME and YEARHISTORYFILENAME.
     */
    public NGramMap(String wordHistoryFilename, String yearHistoryFilename) {
        wordHistories = new HashMap<>();
        totalCounts = new TimeSeries();

        In wordIn = new In(wordHistoryFilename);
        while (wordIn.hasNextLine()) {
            String line = wordIn.readLine();
            String[] parts = line.split("\t");

            String word = parts[0];
            int year = Integer.parseInt(parts[1]);
            double count = Double.parseDouble(parts[2]);

            if (!wordHistories.containsKey(word)) {
                wordHistories.put(word, new TimeSeries());
            }
            wordHistories.get(word).put(year, count);
        }

        In yearIn = new In(yearHistoryFilename);
        while (yearIn.hasNextLine()) {
            String line = yearIn.readLine();
            String[] parts = line.split(",");

            int year = Integer.parseInt(parts[0]);
            double count = Double.parseDouble(parts[1]);

            totalCounts.put(year, count);
        }
    }

    /**
     * Provides the history of WORD between STARTYEAR and ENDYEAR, inclusive of both ends. The
     * returned TimeSeries should be a copy, not a link to this NGramMap's TimeSeries. In other
     * words, changes made to the object returned by this function should not also affect the
     * NGramMap. This is also known as a "defensive copy". If the word is not in the data files,
     * returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word, int startYear, int endYear) {
        if (!wordHistories.containsKey(word)) {
            return new TimeSeries();
        }
        return new TimeSeries(wordHistories.get(word), startYear, endYear);
    }

    /**
     * Provides the history of WORD. The returned TimeSeries should be a copy, not a link to this
     * NGramMap's TimeSeries. In other words, changes made to the object returned by this function
     * should not also affect the NGramMap. This is also known as a "defensive copy". If the word
     * is not in the data files, returns an empty TimeSeries.
     */
    public TimeSeries countHistory(String word) {
        if (!wordHistories.containsKey(word)) {
            return new TimeSeries();
        }
        return new TimeSeries(wordHistories.get(word), MIN_YEAR, MAX_YEAR);
    }

    /**
     * Returns a defensive copy of the total number of words recorded per year in all volumes.
     */
    public TimeSeries totalCountHistory() {
        return new TimeSeries(totalCounts, MIN_YEAR, MAX_YEAR);
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD between STARTYEAR
     * and ENDYEAR, inclusive of both ends. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word, int startYear, int endYear) {
        TimeSeries wordCounts = countHistory(word, startYear, endYear);
        TimeSeries totalsInRange = new TimeSeries(totalCounts, startYear, endYear);
        return wordCounts.dividedBy(totalsInRange);
    }

    /**
     * Provides a TimeSeries containing the relative frequency per year of WORD compared to all
     * words recorded in that year. If the word is not in the data files, returns an empty
     * TimeSeries.
     */
    public TimeSeries weightHistory(String word) {
        return countHistory(word).dividedBy(totalCountHistory());
    }

    /**
     * Provides the summed relative frequency per year of all words in WORDS between STARTYEAR and
     * ENDYEAR, inclusive of both ends. If a word does not exist in this time frame, ignore it
     * rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words,
                                          int startYear, int endYear) {
        TimeSeries summedCounts = new TimeSeries();

        for (String word : words) {
            summedCounts = summedCounts.plus(countHistory(word, startYear, endYear));
        }

        TimeSeries totalsInRange = new TimeSeries(totalCounts, startYear, endYear);
        return summedCounts.dividedBy(totalsInRange);
    }

    /**
     * Returns the summed relative frequency per year of all words in WORDS. If a word does not
     * exist in this time frame, ignore it rather than throwing an exception.
     */
    public TimeSeries summedWeightHistory(Collection<String> words) {
        TimeSeries summedCounts = new TimeSeries();

        for (String word : words) {
            summedCounts = summedCounts.plus(countHistory(word));
        }

        return summedCounts.dividedBy(totalCountHistory());
    }

}
