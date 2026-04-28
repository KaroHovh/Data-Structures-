import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Contact {
    private String fullName;
    private String phoneNumber;
    private String email;
    private LocalDate birthday;
    private String notes;

    // Formatter for file input/output
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Constructor
    public Contact(String fullName, String phoneNumber, String email, LocalDate birthday, String notes) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.birthday = birthday;
        this.notes = notes;
    }

    // Getters
    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public String getNotes() {
        return notes;
    }

    // Setters (optional, but useful)
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Convert object to readable text
    @Override
    public String toString() {
        return "Name: " + fullName + "\n" +
                "Phone: " + phoneNumber + "\n" +
                "Email: " + (email == null || email.isEmpty() ? "-" : email) + "\n" +
                "Birthday: " + (birthday == null ? "-" : birthday) + "\n" +
                "Notes: " + (notes == null || notes.isEmpty() ? "-" : notes) + "\n";
    }

    // Convert contact to file line format
    public String toFileString() {
        String birthdayText = (birthday != null) ? birthday.format(DATE_FORMAT) : "";
        return escape(fullName) + "," +
                escape(phoneNumber) + "," +
                escape(email) + "," +
                birthdayText + "," +
                escape(notes);
    }

    // Create Contact object from one file line
    public static Contact fromFileString(String line) {
        String[] parts = line.split(",", -1);

        if (parts.length < 5) {
            throw new IllegalArgumentException("Invalid contact line: " + line);
        }

        String fullName = parts[0].trim();
        String phoneNumber = parts[1].trim();
        String email = parts[2].trim();
        LocalDate birthday = parts[3].trim().isEmpty() ? null : LocalDate.parse(parts[3].trim(), DATE_FORMAT);
        String notes = parts[4].trim();

        if (fullName.isEmpty() || phoneNumber.isEmpty()) {
            throw new IllegalArgumentException("Name and phone are required.");
        }

        return new Contact(fullName, phoneNumber, email, birthday, notes);
    }

    // Basic escaping for commas
    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", ";");
    }

    private static String unescape(String text) {
        return text;
    }
}