package com.jana.search;

import java.io.Serializable;
import java.nio.file.*;
import java.io.IOException;
import java.util.*;

public class Indexer {

    public static class Index implements Serializable {
        private static final long serialVersionUID = 1L;

        // term -> (docId -> tf)
        public final Map<String, Map<Integer, Integer>> postings = new 
HashMap<>();
        // docId -> #tokens
        public final Map<Integer, Integer> docLen = new HashMap<>();
        // docId -> absolute file path (String for easy serialization)
        public final Map<Integer, String> docPath = new HashMap<>();
        // docId -> raw text (handy for snippets)
        public final Map<Integer, String> docText = new HashMap<>();

        public int N = 0; // number of docs
        public int vocabSize() { return postings.size(); }
    }

    public Index build(String folder) {
        Index idx = new Index();
        try (var files = Files.walk(Path.of(folder))) {
            for (Path p : (Iterable<Path>) 
files.filter(Files::isRegularFile)::iterator) {
                if (!p.toString().toLowerCase().endsWith(".txt")) 
continue;

                String text = Util.readFile(p);
                List<String> toks = Util.tokenize(text);

                int docId = idx.N++;
                idx.docPath.put(docId, p.toAbsolutePath().toString());
                idx.docText.put(docId, text);
                idx.docLen.put(docId, toks.size());

                // compute local tf
                Map<String, Integer> localTf = new HashMap<>();
                for (String t : toks) {
                    localTf.put(t, localTf.getOrDefault(t, 0) + 1);
                }
                // add to postings
                for (var e : localTf.entrySet()) {
                    idx.postings
                        .computeIfAbsent(e.getKey(), k -> new HashMap<>())
                        .put(docId, e.getValue());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Indexing failed for folder: " + 
folder, e);
        }
        return idx;
    }
}


