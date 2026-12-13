package com.phonebook;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class PhoneBook implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_FILE = "phonebook.dat";

    private List<Contact> contacts;
    private String filePath;

    public PhoneBook() {
        this.contacts = new ArrayList<>();
        this.filePath = DEFAULT_FILE;
    }

    public PhoneBook(String filePath) {
        this.contacts = new ArrayList<>();
        this.filePath = filePath != null ? filePath : DEFAULT_FILE;
    }

    public List<Contact> getContacts() {
        return new ArrayList<>(contacts);
    }

    public void setContacts(List<Contact> contacts) {
        this.contacts = contacts != null ? new ArrayList<>(contacts) : new ArrayList<>();
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath != null ? filePath : DEFAULT_FILE;
    }

    public int size() {
        return contacts.size();
    }

    public boolean isEmpty() {
        return contacts.isEmpty();
    }

    public void addContact(Contact contact) {
        if (contact != null && contact.getFullName() != null && !contact.getFullName().isEmpty()) {
            contacts.add(contact);
        }
    }


    public void removeContact(int index) {
        if (index >= 0 && index < contacts.size()) {
            contacts.remove(index);
        }
    }

    public void removeContact(Contact contact) {
        contacts.remove(contact);
    }

    public void updateContact(int index, Contact contact) {
        if (index >= 0 && index < contacts.size() && contact != null) {
            contacts.set(index, contact);
        }
    }

    public Contact getContact(int index) {
        if (index >= 0 && index < contacts.size()) {
            return contacts.get(index);
        }
        return null;
    }

    public void sortByName() {
        Collections.sort(contacts);
    }

    public List<Contact> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getContacts();
        }
        return contacts.stream()
                .filter(c -> c.matchesName(name))
                .collect(Collectors.toList());
    }

    public List<Contact> searchByNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            return getContacts();
        }
        return contacts.stream()
                .filter(c -> c.containsNumber(number))
                .collect(Collectors.toList());
    }

    public List<Contact> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getContacts();
        }
        String q = query.trim().toLowerCase();
        return contacts.stream()
                .filter(c -> c.matchesName(q) || c.containsNumber(q))
                .collect(Collectors.toList());
    }

    public void save() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filePath)))) {
            oos.writeObject(contacts);
        }
    }

    public void saveTo(String path) throws IOException {
        this.filePath = path;
        save();
    }

    @SuppressWarnings("unchecked")
    public void load() throws IOException, ClassNotFoundException {
        File file = new File(filePath);
        if (!file.exists()) {
            contacts = new ArrayList<>();
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filePath)))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                contacts = (List<Contact>) obj;
            } else {
                contacts = new ArrayList<>();
            }
        }
    }

    public void loadFrom(String path) throws IOException, ClassNotFoundException {
        this.filePath = path;
        load();
    }

    public void clear() {
        contacts.clear();
    }
}
