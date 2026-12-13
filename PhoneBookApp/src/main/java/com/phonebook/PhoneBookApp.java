package com.phonebook;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class PhoneBookApp extends JFrame {
    private final PhoneBook phoneBook;
    private DefaultTableModel tableModel;
    private JTable contactsTable;
    private JTextField searchField;
    private JLabel statusLabel;
    private TableRowSorter<DefaultTableModel> sorter;

    public PhoneBookApp() {
        super("Телефонный справочник");
        phoneBook = new PhoneBook("phonebook.dat");
        try {
            phoneBook.load();
        } catch (Exception e) {

        }
        initUI();
        refreshTable(phoneBook.getContacts());
        updateStatus();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        setLayout(new BorderLayout(5, 5));


        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));

        JLabel searchLabel = new JLabel("Поиск (ФИО или номер):");
        searchField = new JTextField(25);
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                performSearch();
            }
        });

        JButton searchBtn = new JButton("Найти");
        searchBtn.addActionListener(e -> performSearch());

        JButton clearSearchBtn = new JButton("Сброс");
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable(phoneBook.getContacts());
            updateStatus();
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearSearchBtn);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);


        String[] columns = {"№", "ФИО", "Телефоны"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        contactsTable = new JTable(tableModel);
        contactsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactsTable.setAutoCreateRowSorter(true);
        contactsTable.setRowHeight(24);
        contactsTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        contactsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        contactsTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        contactsTable.getColumnModel().getColumn(2).setPreferredWidth(400);

        sorter = new TableRowSorter<>(tableModel);
        contactsTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(contactsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Список абонентов"));
        // масштабирование
        scrollPane.setPreferredSize(new Dimension(700, 400));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Редактировать");
        JButton deleteBtn = new JButton("Удалить");
        JButton sortBtn = new JButton("Сортировать по ФИО");
        JButton saveBtn = new JButton("Сохранить");
        JButton loadBtn = new JButton("Загрузить");
        JButton exitBtn = new JButton("Выход");

        addBtn.addActionListener(this::onAdd);
        editBtn.addActionListener(this::onEdit);
        deleteBtn.addActionListener(this::onDelete);
        sortBtn.addActionListener(e -> {
            phoneBook.sortByName();
            refreshTable(phoneBook.getContacts());
            updateStatus("Отсортировано по ФИО");
        });
        saveBtn.addActionListener(e -> onSave());
        loadBtn.addActionListener(e -> onLoad());
        exitBtn.addActionListener(e -> onExit());

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(sortBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(loadBtn);
        buttonPanel.add(exitBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 4, 10));
        add(statusLabel, BorderLayout.PAGE_END);

        setJMenuBar(createMenuBar());

        setSize(850, 550);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem saveItem = new JMenuItem("Сохранить");
        JMenuItem saveAsItem = new JMenuItem("Сохранить как...");
        JMenuItem loadItem = new JMenuItem("Открыть...");
        JMenuItem exitItem = new JMenuItem("Выход");
        saveItem.addActionListener(e -> onSave());
        saveAsItem.addActionListener(e -> onSaveAs());
        loadItem.addActionListener(e -> onLoadAs());
        exitItem.addActionListener(e -> onExit());
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Правка");
        JMenuItem addItem = new JMenuItem("Добавить контакт");
        JMenuItem editItem = new JMenuItem("Редактировать");
        JMenuItem deleteItem = new JMenuItem("Удалить");
        addItem.addActionListener(this::onAdd);
        editItem.addActionListener(this::onEdit);
        deleteItem.addActionListener(this::onDelete);
        editMenu.add(addItem);
        editMenu.add(editItem);
        editMenu.add(deleteItem);

        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Телефонный справочник\n" +
                        "Курсовая работа №16\n" +
                        "Хранение данных в бинарном файле\n" +
                        "Поддержка нескольких номеров на абонента\n" +
                        "Типы номеров: мобильный, домашний, рабочий, факс, другой\n\n" +
                        "Возможности:\n" +
                        "• Поиск по ФИО и номеру\n" +
                        "• Сортировка по ФИО\n" +
                        "• Прокрутка и изменение размера окна",
                "О программе", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private void refreshTable(List<Contact> contacts) {
        tableModel.setRowCount(0);
        int i = 1;
        for (Contact c : contacts) {
            tableModel.addRow(new Object[]{i++, c.getFullName(), c.getPhonesAsString()});
        }
    }

    private void performSearch() {
        String query = searchField.getText().trim();
        List<Contact> results = phoneBook.search(query);
        refreshTable(results);
        updateStatus("Найдено: " + results.size());
    }

    private void updateStatus() {
        updateStatus("Всего абонентов: " + phoneBook.size());
    }

    private void updateStatus(String message) {
        statusLabel.setText(message + "  |  Файл: " + phoneBook.getFilePath());
    }

    private int getSelectedModelIndex() {
        int viewRow = contactsTable.getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        return contactsTable.convertRowIndexToModel(viewRow);
    }

    private Contact getSelectedContactFromCurrentView() {
        int modelRow = getSelectedModelIndex();
        if (modelRow < 0) {
            return null;
        }

        String name = (String) tableModel.getValueAt(modelRow, 1);
        String phones = (String) tableModel.getValueAt(modelRow, 2);
        for (Contact c : phoneBook.getContacts()) {
            if (c.getFullName().equals(name) && c.getPhonesAsString().equals(phones)) {
                return c;
            }
        }
        return null;
    }

    private void onAdd(ActionEvent e) {
        ContactDialog dialog = new ContactDialog(this, "Добавление абонента", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            phoneBook.addContact(dialog.getContact());
            refreshTable(phoneBook.getContacts());
            updateStatus("Абонент добавлен");
        }
    }

    private void onEdit(ActionEvent e) {
        Contact selected = getSelectedContactFromCurrentView();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите абонента для редактирования",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ContactDialog dialog = new ContactDialog(this, "Редактирование абонента", selected);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            int index = phoneBook.getContacts().indexOf(selected);
            if (index >= 0) {
                phoneBook.updateContact(index, dialog.getContact());
            }
            refreshTable(phoneBook.getContacts());
            updateStatus("Абонент обновлён");
        }
    }

    private void onDelete(ActionEvent e) {
        Contact selected = getSelectedContactFromCurrentView();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите абонента для удаления",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить абонента «" + selected.getFullName() + "»?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            phoneBook.removeContact(selected);
            refreshTable(phoneBook.getContacts());
            updateStatus("Абонент удалён");
        }
    }

    private void onSave() {
        try {
            phoneBook.save();
            updateStatus("Данные сохранены");
            JOptionPane.showMessageDialog(this, "Справочник успешно сохранён в файл:\n" +
                    phoneBook.getFilePath(), "Сохранение", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSaveAs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить справочник как...");
        chooser.setSelectedFile(new File(phoneBook.getFilePath()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                phoneBook.saveTo(chooser.getSelectedFile().getAbsolutePath());
                updateStatus("Данные сохранены");
                JOptionPane.showMessageDialog(this, "Справочник успешно сохранён",
                        "Сохранение", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onLoad() {
        try {
            phoneBook.load();
            searchField.setText("");
            refreshTable(phoneBook.getContacts());
            updateStatus("Данные загружены");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onLoadAs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Открыть справочник");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                phoneBook.loadFrom(chooser.getSelectedFile().getAbsolutePath());
                searchField.setText("");
                refreshTable(phoneBook.getContacts());
                updateStatus("Данные загружены");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onExit() {
        int option = JOptionPane.showConfirmDialog(this,
                "Сохранить изменения перед выходом?",
                "Выход", JOptionPane.YES_NO_CANCEL_OPTION);
        if (option == JOptionPane.CANCEL_OPTION) {
            return;
        }
        if (option == JOptionPane.YES_OPTION) {
            try {
                phoneBook.save();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Ошибка сохранения: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
        dispose();
        System.exit(0);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            PhoneBookApp app = new PhoneBookApp();
            app.setVisible(true);
        });
    }
}
