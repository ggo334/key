package com.dola.qwertykeyboard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tiny prefix Trie over the bundled Indonesian dictionary (assets/words-id.txt).
 * Used to offer word predictions while the user types.
 */
public class WordPredictor {

    private static class Node {
        final Map<Character, Node> children = new HashMap<>();
        boolean end;
    }

    private final Node root = new Node();

    public void add(String word) {
        Node node = root;
        for (int i = 0; i < word.length(); i++) {
            final char c = word.charAt(i);
            node = node.children.computeIfAbsent(c, k -> new Node());
        }
        node.end = true;
    }

    /**
     * Breadth-first completion of the prefix; shorter words come first, which
     * usually matches common Indonesian forms (e.g. "ber" -> "beri", "beri-").
     */
    public List<String> suggest(String prefix, int limit) {
        List<String> result = new ArrayList<>();
        Node node = root;
        for (int i = 0; i < prefix.length(); i++) {
            node = node.children.get(prefix.charAt(i));
            if (node == null) {
                return result;
            }
        }
        Deque<Map.Entry<Node, String>> queue = new ArrayDeque<>();
        queue.add(new java.util.AbstractMap.SimpleEntry<>(node, prefix));
        while (!queue.isEmpty() && result.size() < limit) {
            Map.Entry<Node, String> entry = queue.pollFirst();
            Node current = entry.getKey();
            String word = entry.getValue();
            if (current.end) {
                result.add(word);
            }
            for (Map.Entry<Character, Node> child : current.children.entrySet()) {
                queue.addLast(new java.util.AbstractMap.SimpleEntry<>(
                        child.getValue(), word + child.getKey()));
            }
        }
        return result;
    }
}
