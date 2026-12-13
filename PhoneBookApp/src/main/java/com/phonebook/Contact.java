package com.phonebook;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Contact implements Serializable, Comparable<Contact> {
    private static final long serialVersionUID = 1L;

    private String fullName;
    private List<PhoneNumber> phones;

    public Contact() {
        this.fullName = "";
        this.phones = new ArrayList<>();
    }

    public Contact(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : "";
        this.phones = new ArrayList<>();
    }

    public Contact(String fullName, List<PhoneNumber> phones) {
        this.fullName = fullName != null ? fullName.trim() : "";
        this.phones = phones != null ? new ArrayList<>(phones) : new ArrayList<>();
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : "";
    }

    public List<PhoneNumber> getPhones() {
        return phones;
    }

    public void setPhones(List<PhoneNumber> phones) {
        this.phones = phones != null ? new ArrayList<>(phones) : new ArrayList<>();
    }

    public void addPhone(PhoneNumber phone) {
        if (phone != null && phone.getNumber() != null && !phone.getNumber().isEmpty()) {
            phones.add(phone);
        }
    }

    public void removePhone(PhoneNumber phone) {
        phones.remove(phone);
    }

    public void removePhone(int index) {
        if (index >= 0 && index < phones.size()) {
            phones.remove(index);
        }
    }

    public String getPhonesAsString() {
        if (phones.isEmpty()) {
            return "—";
        }
        return phones.stream()
                .map(PhoneNumber::toString)
                .collect(Collectors.joining("; "));
    }

    public boolean containsNumber(String searchNumber) {
        if (searchNumber == null || searchNumber.isEmpty()) {
            return false;
        }
        String search = searchNumber.trim().toLowerCase();
        return phones.stream()
                .anyMatch(p -> p.getNumber().toLowerCase().contains(search));
    }

    public boolean matchesName(String searchName) {
        if (searchName == null || searchName.isEmpty()) {
            return true;
        }
        return fullName.toLowerCase().contains(searchName.trim().toLowerCase());
    }

    @Override
    public int compareTo(Contact other) {
        if (other == null) {
            return 1;
        }
        return this.fullName.compareToIgnoreCase(other.fullName);
    }

    @Override
    public String toString() {
        return fullName + " [" + getPhonesAsString() + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Contact contact = (Contact) o;
        return Objects.equals(fullName, contact.fullName) &&
               Objects.equals(phones, contact.phones);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fullName, phones);
    }
}
