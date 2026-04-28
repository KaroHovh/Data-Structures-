import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BirthdayBSTNode {
    LocalDate birthday;
    List<Contact> contacts;
    BirthdayBSTNode left;
    BirthdayBSTNode right;

    public BirthdayBSTNode(Contact contact) {
        this.birthday = contact.getBirthday();
        this.contacts = new ArrayList<>();
        this.contacts.add(contact);
        this.left = null;
        this.right = null;
    }
}