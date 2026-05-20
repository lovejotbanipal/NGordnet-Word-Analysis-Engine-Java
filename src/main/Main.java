package main;

import browser.NgordnetServer;
import org.slf4j.LoggerFactory;

public class Main {
    private static final String PREFIX = "data/";

    public static final String SYNSETS_SIZE16_FILE = PREFIX + "synsets_size16.txt";
    public static final String HYPONYMS_SIZE16_FILE = PREFIX + "hyponyms_size16.txt";

    public static final String SYNSETS_SIZE82191_FILE = PREFIX + "synsets_size82191.txt";
    public static final String HYPONYMS_SIZE82191_FILE = PREFIX + "hyponyms_size82191.txt";

    public static final String WORDS_FILE = PREFIX + "word_history_size14377.csv";
    public static final String COUNTS_FILE = PREFIX + "year_history.csv";

    static {
        LoggerFactory.getLogger(Main.class).info("\033[1;38mChanging text color to white");
    }

    public static void main(String[] args) {
        NgordnetServer hns = new NgordnetServer();

        hns.startUp();

        WordNet wn = new WordNet(SYNSETS_SIZE82191_FILE, HYPONYMS_SIZE82191_FILE);
        NGramMap ngm = new NGramMap(WORDS_FILE, COUNTS_FILE);

        hns.register("hyponyms", new HyponymsHandler(wn, ngm));

        System.out.println("Finished server startup! Visit http://localhost:4567/ngordnet.html");
    }
}
