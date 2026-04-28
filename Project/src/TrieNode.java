import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class TrieNode {
    TreeMap<Character, TrieNode> children;
    List<Contact> contacts;
    boolean isEndOfName;

    public TrieNode() {
        children = new TreeMap<>();
        contacts = new ArrayList<>();
        isEndOfName = false;
    }
}