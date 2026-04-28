import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BirthdayBST {
    private BirthdayBSTNode root;

    public BirthdayBST() {
        root = null;
    }

    // Insert a contact into the BST
    public void insert(Contact contact) {
        if (contact == null || contact.getBirthday() == null) {
            return;
        }

        root = insertRec(root, contact);
    }

    private BirthdayBSTNode insertRec(BirthdayBSTNode node, Contact contact) {
        if (node == null) {
            return new BirthdayBSTNode(contact);
        }

        LocalDate birthday = contact.getBirthday();

        if (birthday.isBefore(node.birthday)) {
            node.left = insertRec(node.left, contact);
        } else if (birthday.isAfter(node.birthday)) {
            node.right = insertRec(node.right, contact);
        } else {
            node.contacts.add(contact);
        }

        return node;
    }

    // Delete a contact from the BST
    public void delete(Contact contact) {
        if (contact == null || contact.getBirthday() == null) {
            return;
        }

        root = deleteRec(root, contact);
    }

    private BirthdayBSTNode deleteRec(BirthdayBSTNode node, Contact contact) {
        if (node == null) {
            return null;
        }

        LocalDate birthday = contact.getBirthday();

        if (birthday.isBefore(node.birthday)) {
            node.left = deleteRec(node.left, contact);
        } else if (birthday.isAfter(node.birthday)) {
            node.right = deleteRec(node.right, contact);
        } else {
            node.contacts.remove(contact);

            // If there are still contacts with this birthday, keep the node
            if (!node.contacts.isEmpty()) {
                return node;
            }

            // No children
            if (node.left == null && node.right == null) {
                return null;
            }

            // One child
            if (node.left == null) {
                return node.right;
            }

            if (node.right == null) {
                return node.left;
            }

            // Two children: replace with smallest node in right subtree
            BirthdayBSTNode successor = findMin(node.right);
            node.birthday = successor.birthday;
            node.contacts = new ArrayList<>(successor.contacts);
            node.right = deleteNodeByBirthday(node.right, successor.birthday);
        }

        return node;
    }

    // Delete whole node by birthday (used when replacing with successor)
    private BirthdayBSTNode deleteNodeByBirthday(BirthdayBSTNode node, LocalDate birthday) {
        if (node == null) {
            return null;
        }

        if (birthday.isBefore(node.birthday)) {
            node.left = deleteNodeByBirthday(node.left, birthday);
        } else if (birthday.isAfter(node.birthday)) {
            node.right = deleteNodeByBirthday(node.right, birthday);
        } else {
            if (node.left == null && node.right == null) {
                return null;
            }

            if (node.left == null) {
                return node.right;
            }

            if (node.right == null) {
                return node.left;
            }

            BirthdayBSTNode successor = findMin(node.right);
            node.birthday = successor.birthday;
            node.contacts = new ArrayList<>(successor.contacts);
            node.right = deleteNodeByBirthday(node.right, successor.birthday);
        }

        return node;
    }

    // Find the minimum node in a subtree
    private BirthdayBSTNode findMin(BirthdayBSTNode node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    // Search for contacts whose birthdays are between start and end
    public List<Contact> searchRange(LocalDate start, LocalDate end) {
        List<Contact> result = new ArrayList<>();

        if (start == null || end == null) {
            return result;
        }

        searchRangeRec(root, start, end, result);
        return result;
    }

    private void searchRangeRec(BirthdayBSTNode node, LocalDate start, LocalDate end, List<Contact> result) {
        if (node == null) {
            return;
        }

        if (node.birthday.isAfter(start) || node.birthday.isEqual(start)) {
            searchRangeRec(node.left, start, end, result);
        }

        if ((node.birthday.isAfter(start) || node.birthday.isEqual(start)) &&
                (node.birthday.isBefore(end) || node.birthday.isEqual(end))) {
            result.addAll(node.contacts);
        }

        if (node.birthday.isBefore(end) || node.birthday.isEqual(end)) {
            searchRangeRec(node.right, start, end, result);
        }
    }

    // Optional: list all contacts in birthday order
    public void printInOrder() {
        printInOrderRec(root);
    }

    private void printInOrderRec(BirthdayBSTNode node) {
        if (node == null) {
            return;
        }

        printInOrderRec(node.left);

        for (Contact contact : node.contacts) {
            System.out.println(contact);
        }

        printInOrderRec(node.right);
    }
}