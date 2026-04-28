import java.util.ArrayList;
import java.util.List;

public class Trie {
    private TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    public void insert(String fullName, Contact contact) {
        if (fullName == null || fullName.isEmpty() || contact == null) {
            return;
        }

        String normalized = fullName.toLowerCase();
        TrieNode current = root;

        for (char ch : normalized.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }

        current.isEndOfName = true;
        current.contacts.add(contact);
    }

    public List<Contact> searchPrefix(String prefix) {
        List<Contact> result = new ArrayList<>();

        if (prefix == null || prefix.isEmpty()) {
            return result;
        }

        String normalized = prefix.toLowerCase();
        TrieNode current = root;

        for (char ch : normalized.toCharArray()) {
            if (!current.children.containsKey(ch)) {
                return result;
            }
            current = current.children.get(ch);
        }

        collectAllContacts(current, result);
        return result;
    }

    private void collectAllContacts(TrieNode node, List<Contact> result) {
        if (node == null) {
            return;
        }

        if (node.isEndOfName) {
            result.addAll(node.contacts);
        }

        for (TrieNode child : node.children.values()) {
            collectAllContacts(child, result);
        }
    }

    public List<Contact> getAllContactsSorted() {
        List<Contact> result = new ArrayList<>();
        collectAllContacts(root, result);
        return result;
    }

    public void delete(String fullName, Contact contact) {
        if (fullName == null || fullName.isEmpty() || contact == null) {
            return;
        }

        deleteHelper(root, fullName.toLowerCase(), 0, contact);
    }

    private boolean deleteHelper(TrieNode current, String fullName, int index, Contact contact) {
        if (current == null) {
            return false;
        }

        if (index == fullName.length()) {
            if (!current.isEndOfName) {
                return false;
            }

            current.contacts.remove(contact);

            if (current.contacts.isEmpty()) {
                current.isEndOfName = false;
            }

            return current.children.isEmpty() && !current.isEndOfName;
        }

        char ch = fullName.charAt(index);
        TrieNode childNode = current.children.get(ch);

        if (childNode == null) {
            return false;
        }

        boolean shouldDeleteChild = deleteHelper(childNode, fullName, index + 1, contact);

        if (shouldDeleteChild) {
            current.children.remove(ch);
            return current.children.isEmpty() && !current.isEndOfName;
        }

        return false;
    }
}