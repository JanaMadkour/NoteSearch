package com.jana.search;

import java.util.*;

public class Scorer {

    public static record Scored(int docId, double score) {}

    public static List<Scored> rank(Indexer.Index idx, List<String> 
queryTokens, int k) {
        if (idx.N == 0 || queryTokens.isEmpty()) return List.of();

        // IDF for query terms
        Map<String, Double> idf = new HashMap<>();
        for (String q : new HashSet<>(queryTokens)) {
            Map<Integer, Integer> post = idx.postings.get(q);
            int df = (post == null) ? 0 : post.size();
            if (df > 0) {
                // smoothed idf
                idf.put(q, Math.log((idx.N + 1.0) / (df + 1.0)) + 1.0);
            }
        }
        if (idf.isEmpty()) return List.of();

        // query vector (tf * idf)
        Map<String, Integer> qtf = new HashMap<>();
        for (String q : queryTokens) if (idf.containsKey(q)) qtf.put(q, 
qtf.getOrDefault(q, 0) + 1);

        Map<String, Double> qVec = new HashMap<>();
        for (var e : qtf.entrySet()) qVec.put(e.getKey(), e.getValue() * 
idf.get(e.getKey()));

        double qnorm = 0.0;
        for (double v : qVec.values()) qnorm = Math.hypot(qnorm, v);

        // accumulate dot products and doc norms
        Map<Integer, Double> dot = new HashMap<>();
        Map<Integer, Double> dnorm = new HashMap<>();

        for (String term : qVec.keySet()) {
            Map<Integer, Integer> post = idx.postings.get(term);
            if (post == null) continue;
            double idfTerm = idf.get(term);
            double qWeight = qVec.get(term);

            for (var pe : post.entrySet()) {
                int d = pe.getKey();
                int tf = pe.getValue();
                double dWeight = (1.0 + Math.log(tf)) * idfTerm; // log tf
                dot.put(d, dot.getOrDefault(d, 0.0) + qWeight * dWeight);
                dnorm.put(d, Math.hypot(dnorm.getOrDefault(d, 0.0), 
dWeight));
            }
        }

        List<Scored> out = new ArrayList<>();
        for (var e : dot.entrySet()) {
            int d = e.getKey();
            double denom = qnorm * (dnorm.getOrDefault(d, 1e-9));
            double score = denom == 0 ? 0 : e.getValue() / denom;
            out.add(new Scored(d, score));
        }

        out.sort((a, b) -> Double.compare(b.score(), a.score()));
        return out.size() > k ? out.subList(0, k) : out;
    }
}

