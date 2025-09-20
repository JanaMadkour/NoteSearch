package com.jana.search;

import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Util {
    static final Pattern TOKEN = Pattern.compile("[A-Za-z][A-Za-z\\-']+");
    static final Set<String> STOP = Set.of(
        
"a","an","the","and","or","but","of","to","in","on","for","with","by","is","are","was","were","be",
        
"as","at","from","that","this","it","its","into","over","under","between","also","than","then"
    );

    public static List<String> tokenize(String s) {
        Matcher m = TOKEN.matcher(s.toLowerCase());
        List<String> out = new ArrayList<>();
        while (m.find()) {
            String w = m.group();
            if (!STOP.contains(w)) out.add(w);
        }
        return out;
    }

    public static String readFile(Path p) {
        try {
            return Files.readString(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static List<String> sentences(String text) {
        if (text == null || text.isBlank()) return List.of();
        return Arrays.asList(text.split("(?<=[.!?])\\s+"));
    }

    public static void saveObject(Object o, Path path) {
        try (ObjectOutputStream oos = new 
ObjectOutputStream(Files.newOutputStream(path))) {
            oos.writeObject(o);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T loadObject(Path path, Class<T> cls) {
        try (ObjectInputStream ois = new 
ObjectInputStream(Files.newInputStream(path))) {
            Object o = ois.readObject();
            return (T) o;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}


