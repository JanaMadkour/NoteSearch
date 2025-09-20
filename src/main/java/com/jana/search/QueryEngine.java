package com.jana.search;

import java.util.*;
import java.util.stream.Collectors;

public class QueryEngine {
    private final Indexer.Index idx;

    public QueryEngine(Indexer.Index idx) {
        this.idx = idx;
    }

    public static String bestSnippet(String text, Set<String> terms) {
        if (text == null || text.isBlank()) return "";
        var sents = Util.sentences(text);
        int bestI = -1, bestHits = -1;
        for (int i = 0; i < sents.size(); i++) {
            String s = sents.get(i).toLowerCase();
            int hits = 0;
            for (String t : terms) if (s.contains(t)) hits++;
            if (hits > bestHits) { bestHits = hits; bestI = i; }
        }
        return bestI >= 0 ? sents.get(bestI).trim() : 
sents.stream().findFirst().orElse("").trim();
    }

    public void searchAndPrint(String rawQuery, int k) {
        List<String> qTokens = Util.tokenize(rawQuery);
        List<Scorer.Scored> top = Scorer.rank(idx, qTokens, k);
        if (top.isEmpty()) {
            System.out.println("No results.");
            return;
        }
        Set<String> tset = new HashSet<>(qTokens);
        for (var s : top) {
            String path = idx.docPath.get(s.docId());
            String snippet = bestSnippet(idx.docText.get(s.docId()), 
tset);
            System.out.printf("[%.3f] %s%n   %s%n", s.score(), path, 
snippet);
        }
    }
}

