import java.util.Collection;
import java.util.HashMap;

public class PhoneIndex {
    private HashMap<String, Contact> phoneMap;

    public PhoneIndex() {
        phoneMap = new HashMap<>();
    }

    // Add a contact
    public boolean addContact(Contact contact) {
        if (contact == null || contact.getPhoneNumber() == null || contact.getPhoneNumber().isEmpty()) {
            System.out.println("Invalid contact or missing phone number.");
            return false;
        }

        if (phoneMap.containsKey(contact.getPhoneNumber())) {
            System.out.println("Duplicate phone number. Contact not added.");
            return false;
        }

        phoneMap.put(contact.getPhoneNumber(), contact);
        return true;
    }

    // Search by phone number
    public Contact searchByPhone(String phoneNumber) {
        return phoneMap.get(phoneNumber);
    }

    // Delete by phone number
    public Contact deleteByPhone(String phoneNumber) {
        return phoneMap.remove(phoneNumber);
    }

    // Check if phone exists
    public boolean containsPhone(String phoneNumber) {
        return phoneMap.containsKey(phoneNumber);
    }

    // Get all contacts
    public Collection<Contact> getAllContacts() {
        return phoneMap.values();
    }

    // Get size
    public int size() {
        return phoneMap.size();
    }

    // Print all contacts
    public void listAllContacts() {
        if (phoneMap.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }

        for (Contact contact : phoneMap.values()) {
            System.out.println(contact);
        }
    }
}