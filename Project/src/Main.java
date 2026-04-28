public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new ContactBookGUI();
        });
    }
}






//import java.time.LocalDate;
//import java.time.format.DateTimeParseException;
//import java.util.List;
//import java.util.Scanner;
//
//public class Main {
//    public static void main(String[] args) {
//        ContactManager manager = new ContactManager();
//        Scanner scanner = new Scanner(System.in);
//
//        System.out.println("=== Contact Book Application ===");
//        System.out.println("Type 'help' to see available commands.");
//
//        while (true) {
//            System.out.print("\n> ");
//            String input = scanner.nextLine().trim();
//
//            if (input.isEmpty()) {
//                continue;
//            }
//
//            String[] parts = input.split(" ", 3);
//            String command = parts[0].toLowerCase();
//
//            switch (command) {
//                case "help":
//                    printHelp();
//                    break;
//
//                case "add":
//                    handleAdd(scanner, manager);
//                    break;
//
//                case "delete":
//                    if (parts.length < 2) {
//                        System.out.println("Usage: delete <phone>");
//                    } else {
//                        boolean deleted = manager.deleteContactByPhone(parts[1]);
//                        if (deleted) {
//                            System.out.println("Contact deleted successfully.");
//                        }
//                    }
//                    break;
//
//                case "clear":
//                    manager.clearAll();
//                    break;
//
//                case "search-name":
//                    if (parts.length < 2) {
//                        System.out.println("Usage: search-name <prefix>");
//                    } else {
//                        List<Contact> results = manager.searchByNamePrefix(parts[1]);
//                        printContactList(results);
//                    }
//                    break;
//
//                case "search-phone":
//                    if (parts.length < 2) {
//                        System.out.println("Usage: search-phone <phone>");
//                    } else {
//                        Contact contact = manager.searchByPhone(parts[1]);
//                        if (contact == null) {
//                            System.out.println("No contact found.");
//                        } else {
//                            System.out.println(contact);
//                        }
//                    }
//                    break;
//
//                case "birthdays-between":
//                    if (parts.length < 3) {
//                        System.out.println("Usage: birthdays-between <date1> <date2>");
//                        System.out.println("Date format: yyyy-MM-dd");
//                    } else {
//                        handleBirthdayRange(parts[1], parts[2], manager);
//                    }
//                    break;
//
//                case "list-all":
//                    manager.listAllContacts();
//                    break;
//
//                case "load":
//                    if (parts.length < 2) {
//                        System.out.println("Usage: load <filename>");
//                    } else {
//                        manager.loadFromFile(parts[1]);
//                    }
//                    break;
//
//                case "save":
//                    if (parts.length < 2) {
//                        System.out.println("Usage: save <filename>");
//                    } else {
//                        manager.saveToFile(parts[1]);
//                    }
//                    break;
//
//                case "exit":
//                    System.out.println("Exiting application...");
//                    scanner.close();
//                    return;
//
//                case "export-csv":
//                    if (parts.length < 2) {
//                        System.out.println("Usage: export-csv <filename>");
//                    } else {
//                        manager.exportSortedByNameToCSV(parts[1]);
//                    }
//                    break;
//
//                case "undo":
//                    if (manager.undoLastOperation()) {
//                        System.out.println("Last operation undone successfully.");
//                    }
//                    break;
//
//                default:
//                    System.out.println("Unknown command. Type 'help' to see available commands.");
//            }
//        }
//    }
//
//    private static void printHelp() {
//        System.out.println("\nAvailable commands:");
//        System.out.println("add");
//        System.out.println("delete <phone>");
//        System.out.println("clear");
//        System.out.println("search-name <prefix>");
//        System.out.println("search-phone <phone>");
//        System.out.println("birthdays-between <date1> <date2>");
//        System.out.println("export-csv <filename>");
//        System.out.println("undo");
//        System.out.println("list-all");
//        System.out.println("load <filename>");
//        System.out.println("save <filename>");
//        System.out.println("help");
//        System.out.println("exit");
//        System.out.println("\nDate format: yyyy-MM-dd");
//    }
//
//    private static void handleAdd(Scanner scanner, ContactManager manager) {
//        try {
//            System.out.print("Full name: ");
//            String fullName = scanner.nextLine().trim();
//
//            System.out.print("Phone number: ");
//            String phoneNumber = scanner.nextLine().trim();
//
//            System.out.print("Email: ");
//            String email = scanner.nextLine().trim();
//
//            System.out.print("Birthday (yyyy-MM-dd): ");
//            String birthdayInput = scanner.nextLine().trim();
//
//            System.out.print("Notes: ");
//            String notes = scanner.nextLine().trim();
//
//            if (fullName.isEmpty()) {
//                System.out.println("Full name cannot be empty.");
//                return;
//            }
//
//            if (phoneNumber.isEmpty()) {
//                System.out.println("Phone number cannot be empty.");
//                return;
//            }
//
//            LocalDate birthday = null;
//            if (!birthdayInput.isEmpty()) {
//                birthday = LocalDate.parse(birthdayInput);
//            }
//
//            Contact contact = new Contact(fullName, phoneNumber, email, birthday, notes);
//            boolean added = manager.addContact(contact);
//
//            if (added) {
//                System.out.println("Contact added successfully.");
//            }
//
//        } catch (DateTimeParseException e) {
//            System.out.println("Invalid date format. Use yyyy-MM-dd.");
//        } catch (Exception e) {
//            System.out.println("Error while adding contact: " + e.getMessage());
//        }
//    }
//
//    private static void handleBirthdayRange(String date1, String date2, ContactManager manager) {
//        try {
//            LocalDate start = LocalDate.parse(date1);
//            LocalDate end = LocalDate.parse(date2);
//
//            List<Contact> results = manager.searchByBirthdayRange(start, end);
//            printContactList(results);
//
//        } catch (DateTimeParseException e) {
//            System.out.println("Invalid date format. Use yyyy-MM-dd.");
//        }
//    }
//
//    private static void printContactList(List<Contact> contacts) {
//        if (contacts == null || contacts.isEmpty()) {
//            System.out.println("No contacts found.");
//            return;
//        }
//
//        for (Contact contact : contacts) {
//            System.out.println(contact);
//            System.out.println("--------------------");
//        }
//    }
//}