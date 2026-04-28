import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Deque;
import java.util.ArrayDeque;

public class ContactManager {
    private PhoneIndex phoneIndex;
    private Trie nameIndex;
    private BirthdayBST birthdayIndex;
    private Deque<Operation> undoStack;
    private static final int UNDO_LIMIT = 5;

    public ContactManager() {
        phoneIndex = new PhoneIndex();
        nameIndex = new Trie();
        birthdayIndex = new BirthdayBST();
        undoStack = new ArrayDeque<>();
    }

    // Add contact to all structures
    public boolean addContact(Contact contact) {
        return addContact(contact, true);
    }

    private boolean addContact(Contact contact, boolean recordUndo) {
        if (contact == null) {
            System.out.println("Contact is null.");
            return false;
        }

        if (contact.getFullName() == null || contact.getFullName().trim().isEmpty()) {
            System.out.println("Full name is required.");
            return false;
        }

        if (contact.getPhoneNumber() == null || contact.getPhoneNumber().trim().isEmpty()) {
            System.out.println("Phone number is required.");
            return false;
        }

        if (phoneIndex.containsPhone(contact.getPhoneNumber())) {
            System.out.println("Duplicate phone number. Contact not added.");
            return false;
        }

        boolean added = phoneIndex.addContact(contact);

        if (added) {
            nameIndex.insert(contact.getFullName(), contact);
            birthdayIndex.insert(contact);

            if (recordUndo) {
                recordOperation(new Operation(Operation.Type.ADD, contact));
            }

            return true;
        }

        return false;
    }

    // Delete contact from all structures using phone number
    public boolean deleteContactByPhone(String phoneNumber) {
        return deleteContactByPhone(phoneNumber, true);
    }

    private boolean deleteContactByPhone(String phoneNumber, boolean recordUndo) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            System.out.println("Phone number is required.");
            return false;
        }

        Contact contact = phoneIndex.searchByPhone(phoneNumber);

        if (contact == null) {
            System.out.println("Contact not found.");
            return false;
        }

        phoneIndex.deleteByPhone(phoneNumber);
        nameIndex.delete(contact.getFullName(), contact);
        birthdayIndex.delete(contact);

        if (recordUndo) {
            recordOperation(new Operation(Operation.Type.DELETE, contact));
        }

        return true;
    }

    // Exact lookup by phone number
    public Contact searchByPhone(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return null;
        }

        return phoneIndex.searchByPhone(phoneNumber);
    }

    // Prefix search by name
    public List<Contact> searchByNamePrefix(String prefix) {
        if (prefix == null || prefix.isEmpty()) {
            return new ArrayList<>();
        }

        return nameIndex.searchPrefix(prefix);
    }

    // Birthday range search
    public List<Contact> searchByBirthdayRange(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            return new ArrayList<>();
        }

        if (start.isAfter(end)) {
            System.out.println("Invalid range: start date is after end date.");
            return new ArrayList<>();
        }

        return birthdayIndex.searchRange(start, end);
    }

    // Return all contacts
    public Collection<Contact> getAllContacts() {
        return phoneIndex.getAllContacts();
    }

    // Print all contacts
    public void listAllContacts() {
        Collection<Contact> contacts = phoneIndex.getAllContacts();

        if (contacts.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        for (Contact contact : contacts) {
            System.out.println(contact);
            System.out.println("--------------------");
        }
    }

    // Number of contacts
    public int size() {
        return phoneIndex.size();
    }

    // Load contacts from file
    public void loadFromFile(String filename) {
        int loadedCount = 0;
        int skippedCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    Contact contact = Contact.fromFileString(line);
                    boolean added = addContact(contact);

                    if (added) {
                        loadedCount++;
                    } else {
                        skippedCount++;
                    }
                } catch (Exception e) {
                    skippedCount++;
                    System.out.println("Skipped invalid line: " + line);
                }
            }

            System.out.println("Load complete.");
            System.out.println("Loaded contacts: " + loadedCount);
            System.out.println("Skipped contacts: " + skippedCount);

        } catch (IOException e) {
            System.out.println("Error reading file: " + filename);
        }
    }

    // Save contacts to file
    public void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Contact contact : getAllContacts()) {
                writer.write(contact.toFileString());
                writer.newLine();
            }

            System.out.println("Contacts saved successfully to " + filename);

        } catch (IOException e) {
            System.out.println("Error writing file: " + filename);
        }
    }

    //Clear all Contacts
    public void clearAll() {
        phoneIndex = new PhoneIndex();
        nameIndex = new Trie();
        birthdayIndex = new BirthdayBST();
        undoStack.clear();
        System.out.println("All contacts have been cleared.");
    }

    //export CSV
    public void exportSortedByNameToCSV(String filename) {
        List<Contact> contacts = nameIndex.getAllContactsSorted();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Full Name,Phone Number,Email,Birthday,Notes");
            writer.newLine();

            for (Contact contact : contacts) {
                String birthdayText = (contact.getBirthday() == null) ? "" : contact.getBirthday().toString();

                writer.write("\"" + safe(contact.getFullName()) + "\","
                        + "\"" + safe(contact.getPhoneNumber()) + "\","
                        + "\"" + safe(contact.getEmail()) + "\","
                        + "\"" + birthdayText + "\","
                        + "\"" + safe(contact.getNotes()) + "\"");
                writer.newLine();
            }

            System.out.println("Contacts exported successfully to " + filename);

        } catch (IOException e) {
            System.out.println("Error writing CSV file: " + filename);
        }
    }

    private String safe(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\"", "\"\"");
    }

    private void recordOperation(Operation operation) {
        if (undoStack.size() == UNDO_LIMIT) {
            undoStack.removeLast();
        }
        undoStack.push(operation);
    }

    public boolean undoLastOperation() {
        if (undoStack.isEmpty()) {
            System.out.println("No operations to undo.");
            return false;
        }

        Operation operation = undoStack.pop();

        if (operation.getType() == Operation.Type.ADD) {
            return deleteContactByPhone(operation.getContact().getPhoneNumber(), false);
        } else if (operation.getType() == Operation.Type.DELETE) {
            return addContact(operation.getContact(), false);
        }

        return false;
    }
}