package com.phonebook;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


public class PhoneBookTest {

    private PhoneBook phoneBook;

    @BeforeEach
    void setUp() {
        phoneBook = new PhoneBook();
    }

    @Test
    void testAddAndSize() {
        assertTrue(phoneBook.isEmpty());
        phoneBook.addContact(new Contact("Иванов Иван Иванович"));
        assertEquals(1, phoneBook.size());
        phoneBook.addContact(new Contact("Петров Пётр Петрович"));
        assertEquals(2, phoneBook.size());
    }

    @Test
    void testSortByName() {
        phoneBook.addContact(new Contact("Сидоров С.С."));
        phoneBook.addContact(new Contact("Алексеев А.А."));
        phoneBook.addContact(new Contact("Борисов Б.Б."));
        phoneBook.sortByName();
        List<Contact> list = phoneBook.getContacts();
        assertEquals("Алексеев А.А.", list.get(0).getFullName());
        assertEquals("Борисов Б.Б.", list.get(1).getFullName());
        assertEquals("Сидоров С.С.", list.get(2).getFullName());
    }

    @Test
    void testSearchByName() {
        phoneBook.addContact(new Contact("Иванов Иван"));
        phoneBook.addContact(new Contact("Петров Пётр"));
        phoneBook.addContact(new Contact("Иванова Мария"));
        List<Contact> results = phoneBook.searchByName("иван");
        assertEquals(2, results.size());
    }

    @Test
    void testSearchByNumber() {
        Contact c1 = new Contact("Иванов");
        c1.addPhone(new PhoneNumber("+79001234567", PhoneType.MOBILE));
        Contact c2 = new Contact("Петров");
        c2.addPhone(new PhoneNumber("81234567890", PhoneType.HOME));
        phoneBook.addContact(c1);
        phoneBook.addContact(c2);
        List<Contact> results = phoneBook.searchByNumber("900");
        assertEquals(1, results.size());
        assertEquals("Иванов", results.get(0).getFullName());
    }

    @Test
    void testSaveAndLoad(@TempDir Path tempDir) throws Exception {
        File file = tempDir.resolve("test.dat").toFile();
        phoneBook.setFilePath(file.getAbsolutePath());

        Contact c = new Contact("Тестов Тест");
        c.addPhone(new PhoneNumber("123456", PhoneType.WORK));
        phoneBook.addContact(c);
        phoneBook.save();

        PhoneBook loaded = new PhoneBook(file.getAbsolutePath());
        loaded.load();
        assertEquals(1, loaded.size());
        assertEquals("Тестов Тест", loaded.getContact(0).getFullName());
        assertEquals(1, loaded.getContact(0).getPhones().size());
        assertEquals("123456", loaded.getContact(0).getPhones().get(0).getNumber());
    }

    @Test
    void testMultiplePhones() {
        Contact c = new Contact("Многономеров");
        c.addPhone(new PhoneNumber("111", PhoneType.MOBILE));
        c.addPhone(new PhoneNumber("222", PhoneType.HOME));
        c.addPhone(new PhoneNumber("333", PhoneType.FAX));
        assertEquals(3, c.getPhones().size());
        assertTrue(c.getPhonesAsString().contains("Мобильный"));
        assertTrue(c.getPhonesAsString().contains("Домашний"));
    }
}
