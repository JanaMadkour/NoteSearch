package com.jana.search;

import java.nio.file.*;

public class Main {

    static void usage() {
        System.out.println("Mason Search (TF-IDF) - Commands:");
        System.out.println("  index <notes_folder> <index_file>");
        System.out.println("      Build an index from all .txt files in the folder and save it.");
        System.out.println("  query <index_file> \"<query terms>\" [k]");
        System.out.println("      Load the index and print top-k results with snippets.");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  mvn -q exec:java -Dexec.mainClass=com.jana.search.Main -Dexec.args=\"index notes/ mason.index\"");
        System.out.println("  mvn -q exec:java -Dexec.mainClass=com.jana.search.Main -Dexec.args='query mason.index \"hash tables collisions\" 5'");
    }

    public static void main(String[] args) {
        if (args.length < 1) { usage(); return; }
        String cmd = args[0];

        if ("index".equals(cmd)) {
            if (args.length < 3) { usage(); return; }
            String folder = args[1];
            String outFile = args[2];

            Indexer idxr = new Indexer();
            Indexer.Index idx = idxr.build(folder);
            Util.saveObject(idx, Path.of(outFile));
            System.out.println("Indexed " + idx.N + " docs, vocab=" + idx.vocabSize() + " -> saved to " + outFile);

        } else if ("query".equals(cmd)) {
            if (args.length < 3) { usage(); return; }
            String indexFile = args[1];
            String query = args[2];
            int k = (args.length >= 4) ? Integer.parseInt(args[3]) : 5;

            Indexer.Index idx = Util.loadObject(Path.of(indexFile), Indexer.Index.class);
            new QueryEngine(idx).searchAndPrint(query, k);

        } else {
            usage();
        }
    }
}
