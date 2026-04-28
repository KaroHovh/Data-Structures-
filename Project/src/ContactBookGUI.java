import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.List;

public class ContactBookGUI extends JFrame {

    // Backend manager
    private ContactManager manager;

    // Form fields
    private JTextField fullNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField birthdayField;
    private JTextArea notesArea;

    // Panels
    private JPanel formPanel;
    private JPanel buttonPanel;
    private JPanel outputPanel;

    // Status label
    private JLabel statusLabel;

    // Table
    private JTable contactTable;
    private DefaultTableModel tableModel;

    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private String selectedOriginalPhone = null;
    private JButton deleteButton;
    private JButton searchNameButton;
    private JButton searchPhoneButton;
    private JButton searchBirthdayButton;
    private JButton listAllButton;
    private JButton loadButton;
    private JButton saveButton;
    private JButton exportButton;
    private JButton undoButton;
    private JButton clearFieldsButton;
    private JButton clearAllButton;

    public ContactBookGUI() {
        manager = new ContactManager();

        setTitle("Contact Book Application");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initializeFormPanel();
        initializeButtonPanel();
        initializeOutputPanel();
        connectActions();

        add(formPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(outputPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void initializeFormPanel() {
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Contact Information"));
        formPanel.setBackground(new Color(245, 245, 245));
        formPanel.setPreferredSize(new Dimension(1000, 250));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1;
        fullNameField = new JTextField(20);
        formPanel.add(fullNameField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Phone Number:"), gbc);

        gbc.gridx = 3;
        phoneField = new JTextField(20);
        formPanel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        emailField = new JTextField(20);
        formPanel.add(emailField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Birthday (yyyy-MM-dd):"), gbc);

        gbc.gridx = 3;
        birthdayField = new JTextField(20);
        formPanel.add(birthdayField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.NORTH;
        formPanel.add(new JLabel("Notes:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        notesArea = new JTextArea(4, 30);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        JScrollPane notesScrollPane = new JScrollPane(notesArea);
        formPanel.add(notesScrollPane, gbc);
    }

    private void initializeButtonPanel() {
        buttonPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Operations"));
        buttonPanel.setPreferredSize(new Dimension(1000, 200));
        buttonPanel.setBackground(new Color(235, 235, 235));

        addButton = new JButton("Add Contact");
        updateButton = new JButton("Update Contact");
        deleteButton = new JButton("Delete Contact");
        searchNameButton = new JButton("Search by Name");
        searchPhoneButton = new JButton("Search by Phone");
        searchBirthdayButton = new JButton("Search Birthday Range");
        listAllButton = new JButton("List All");
        loadButton = new JButton("Load File");
        saveButton = new JButton("Save File");
        exportButton = new JButton("Export CSV");
        undoButton = new JButton("Undo");
        clearFieldsButton = new JButton("Clear Fields");
        clearAllButton = new JButton("Clear All Contacts");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(searchNameButton);
        buttonPanel.add(searchPhoneButton);
        buttonPanel.add(searchBirthdayButton);
        buttonPanel.add(listAllButton);
        buttonPanel.add(loadButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(undoButton);
        buttonPanel.add(clearFieldsButton);
        buttonPanel.add(clearAllButton);
    }

    private void initializeOutputPanel() {
        outputPanel = new JPanel(new BorderLayout(5, 5));
        outputPanel.setBorder(BorderFactory.createTitledBorder("Results"));
        outputPanel.setPreferredSize(new Dimension(1000, 300));

        statusLabel = new JLabel("Welcome to the Contact Book Application!");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        String[] columns = {"Full Name", "Phone Number", "Email", "Birthday", "Notes"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        contactTable = new JTable(tableModel);
        contactTable.setRowHeight(24);
        contactTable.getTableHeader().setReorderingAllowed(false);
        contactTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = contactTable.getSelectedRow();

                if (selectedRow != -1) {
                    String fullName = tableModel.getValueAt(selectedRow, 0).toString();
                    String phone = tableModel.getValueAt(selectedRow, 1).toString();
                    selectedOriginalPhone = phone;
                    String email = tableModel.getValueAt(selectedRow, 2).toString();
                    String birthday = tableModel.getValueAt(selectedRow, 3).toString();
                    String notes = tableModel.getValueAt(selectedRow, 4).toString();

                    fullNameField.setText(fullName);
                    phoneField.setText(phone);
                    emailField.setText(email.equals("-") ? "" : email);
                    birthdayField.setText(birthday.equals("-") ? "" : birthday);
                    notesArea.setText(notes.equals("-") ? "" : notes);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(contactTable);

        outputPanel.add(statusLabel, BorderLayout.NORTH);
        outputPanel.add(scrollPane, BorderLayout.CENTER);
    }

    private void connectActions() {
        addButton.addActionListener(e -> handleAddContact());
        updateButton.addActionListener(e -> handleUpdateContact());
        deleteButton.addActionListener(e -> handleDeleteContact());
        searchPhoneButton.addActionListener(e -> handleSearchByPhone());
        searchNameButton.addActionListener(e -> handleSearchByName());
        searchBirthdayButton.addActionListener(e -> handleSearchByBirthdayRange());
        listAllButton.addActionListener(e -> handleListAllContacts());
        loadButton.addActionListener(e -> handleLoadFile());
        saveButton.addActionListener(e -> handleSaveFile());
        exportButton.addActionListener(e -> handleExportCSV());
        undoButton.addActionListener(e -> handleUndo());

        clearFieldsButton.addActionListener(e -> {
            clearInputFields();
            setStatus("Input fields cleared.");
        });

        clearAllButton.addActionListener(e -> handleClearAllContacts());
    }

    private void handleAddContact() {
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String birthdayText = birthdayField.getText().trim();
        String notes = notesArea.getText().trim();

        if (fullName.isEmpty()) {
            showMessage("Full name cannot be empty.");
            return;
        }

        if (phone.isEmpty()) {
            showMessage("Phone number cannot be empty.");
            return;
        }

        LocalDate birthday = null;

        if (!birthdayText.isEmpty()) {
            try {
                birthday = LocalDate.parse(birthdayText);
            } catch (DateTimeParseException e) {
                showMessage("Invalid birthday format. Use yyyy-MM-dd.");
                return;
            }
        }

        Contact contact = new Contact(fullName, phone, email, birthday, notes);
        boolean added = manager.addContact(contact);

        if (added) {
            clearInputFields();
            setStatus("Contact added successfully.");
            showContacts(manager.getAllContacts());
        } else {
            showMessage("Failed to add contact. Check for duplicate phone number or missing data.");
        }
    }

    private void handleDeleteContact() {
        String phone = phoneField.getText().trim();

        if (phone.isEmpty()) {
            showMessage("Enter the phone number of the contact to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete the contact with phone " + phone + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted = manager.deleteContactByPhone(phone);

        clearInputFields();

        if (deleted) {
            setStatus("Contact deleted successfully.");
            showContacts(manager.getAllContacts());
        } else {
            setStatus("No contact found with phone: " + phone);
            clearTable();
        }
    }

    private void handleSearchByPhone() {
        String phone = phoneField.getText().trim();

        if (phone.isEmpty()) {
            showMessage("Enter a phone number to search.");
            return;
        }

        Contact contact = manager.searchByPhone(phone);

        if (contact == null) {
            setStatus("No contact found with phone: " + phone);
            clearTable();
        } else {
            setStatus("Search by phone completed. 1 contact found.");
            showSingleContact(contact);
        }
    }

    private void handleSearchByName() {
        String prefix = fullNameField.getText().trim();

        if (prefix.isEmpty()) {
            showMessage("Enter a name prefix to search.");
            return;
        }

        List<Contact> results = manager.searchByNamePrefix(prefix);

        if (results.isEmpty()) {
            setStatus("No contacts found with prefix: " + prefix);
            clearTable();
        } else {
            setStatus("Search by name completed. " + results.size() + " contact(s) found.");
            showContacts(results);
        }
    }

    private void handleSearchByBirthdayRange() {
        String startText = birthdayField.getText().trim();

        if (startText.isEmpty()) {
            showMessage("Enter the start date in the birthday field.");
            return;
        }

        String endText = JOptionPane.showInputDialog(
                this,
                "Enter end date (yyyy-MM-dd):",
                "Birthday Range Search",
                JOptionPane.QUESTION_MESSAGE
        );

        if (endText == null || endText.trim().isEmpty()) {
            return;
        }

        try {
            LocalDate startDate = LocalDate.parse(startText);
            LocalDate endDate = LocalDate.parse(endText.trim());

            List<Contact> results = manager.searchByBirthdayRange(startDate, endDate);

            if (results.isEmpty()) {
                setStatus("No contacts found between " + startDate + " and " + endDate);
                clearTable();
            } else {
                setStatus("Birthday range search completed. " + results.size() + " contact(s) found.");
                showContacts(results);
            }

        } catch (DateTimeParseException e) {
            showMessage("Invalid date format. Use yyyy-MM-dd.");
        }
    }

    private void handleListAllContacts() {
        Collection<Contact> contacts = manager.getAllContacts();

        if (contacts.isEmpty()) {
            setStatus("No contacts in the system.");
            clearTable();
        } else {
            setStatus("Showing all contacts. Total: " + contacts.size());
            showContacts(contacts);
        }
    }

    private void handleLoadFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            manager.loadFromFile(selectedFile.getAbsolutePath());

            Collection<Contact> contacts = manager.getAllContacts();
            setStatus("Loaded contacts from: " + selectedFile.getAbsolutePath());
            showContacts(contacts);
        }
    }

    private void handleSaveFile() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            manager.saveToFile(selectedFile.getAbsolutePath());
            setStatus("Contacts saved to: " + selectedFile.getAbsolutePath());
        }
    }

    private void handleExportCSV() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            manager.exportSortedByNameToCSV(selectedFile.getAbsolutePath());
            setStatus("Contacts exported to CSV: " + selectedFile.getAbsolutePath());
        }
    }

    private void handleUndo() {
        boolean undone = manager.undoLastOperation();

        if (undone) {
            setStatus("Last operation undone successfully.");
            showContacts(manager.getAllContacts());
        } else {
            setStatus("No operation to undo.");
        }
    }

    private void handleClearAllContacts() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove ALL contacts?",
                "Confirm Clear All",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        manager.clearAll();
        clearInputFields();
        clearTable();
        setStatus("All contacts have been cleared.");
    }

    private void showSingleContact(Contact contact) {
        clearTable();
        addContactToTable(contact);
    }

    private void showContacts(Collection<Contact> contacts) {
        clearTable();

        for (Contact contact : contacts) {
            addContactToTable(contact);
        }
    }

    private void addContactToTable(Contact contact) {
        tableModel.addRow(new Object[]{
                contact.getFullName(),
                contact.getPhoneNumber(),
                contact.getEmail() == null || contact.getEmail().isEmpty() ? "-" : contact.getEmail(),
                contact.getBirthday() == null ? "-" : contact.getBirthday().toString(),
                contact.getNotes() == null || contact.getNotes().isEmpty() ? "-" : contact.getNotes()
        });
    }

    private void clearTable() {
        tableModel.setRowCount(0);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void clearInputFields() {
        fullNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        birthdayField.setText("");
        notesArea.setText("");
        selectedOriginalPhone = null;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void handleUpdateContact() {
        if (selectedOriginalPhone == null || selectedOriginalPhone.isEmpty()) {
            showMessage("Select a contact from the table first.");
            return;
        }

        String fullName = fullNameField.getText().trim();
        String newPhone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String birthdayText = birthdayField.getText().trim();
        String notes = notesArea.getText().trim();

        if (fullName.isEmpty()) {
            showMessage("Full name cannot be empty.");
            return;
        }

        if (newPhone.isEmpty()) {
            showMessage("Phone number cannot be empty.");
            return;
        }

        LocalDate birthday = null;

        if (!birthdayText.isEmpty()) {
            try {
                birthday = LocalDate.parse(birthdayText);
            } catch (DateTimeParseException e) {
                showMessage("Invalid birthday format. Use yyyy-MM-dd.");
                return;
            }
        }

        Contact existingWithNewPhone = manager.searchByPhone(newPhone);

        if (existingWithNewPhone != null && !selectedOriginalPhone.equals(newPhone)) {
            showMessage("Another contact already uses this phone number.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to update this contact?",
                "Confirm Update",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean deleted = manager.deleteContactByPhone(selectedOriginalPhone);

        if (!deleted) {
            showMessage("Original contact could not be found.");
            return;
        }

        Contact updatedContact = new Contact(fullName, newPhone, email, birthday, notes);
        boolean added = manager.addContact(updatedContact);

        if (!added) {
            showMessage("Update failed while re-adding the contact.");
            return;
        }

        selectedOriginalPhone = newPhone;
        clearInputFields();
        setStatus("Contact updated successfully.");
        showContacts(manager.getAllContacts());
    }

}