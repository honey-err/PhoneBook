package com.phonebook;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ContactDialog extends JDialog {
    private JTextField nameField;
    private DefaultTableModel phonesModel;
    private JTable phonesTable;
    private boolean confirmed = false;
    private Contact resultContact;

    public ContactDialog(Frame owner, String title, Contact contact) {
        super(owner, title, true);
        initComponents(contact);
        pack();
        setLocationRelativeTo(owner);
        setMinimumSize(new Dimension(450, 350));
    }

    private void initComponents(Contact contact) {
        setLayout(new BorderLayout(10, 10));

        // Панель ФИО
        JPanel namePanel = new JPanel(new BorderLayout(5, 5));
        namePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        namePanel.add(new JLabel("ФИО абонента:"), BorderLayout.WEST);
        nameField = new JTextField(30);
        if (contact != null) {
            nameField.setText(contact.getFullName());
        }
        namePanel.add(nameField, BorderLayout.CENTER);
        add(namePanel, BorderLayout.NORTH);

        // Таблица телефонов
        String[] columns = {"Тип", "Номер"};
        phonesModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        phonesTable = new JTable(phonesModel);
        phonesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        phonesTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        phonesTable.getColumnModel().getColumn(1).setPreferredWidth(200);

        // Комбобокс для типа
        JComboBox<PhoneType> typeCombo = new JComboBox<>(PhoneType.values());
        phonesTable.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(typeCombo));

        if (contact != null) {
            for (PhoneNumber pn : contact.getPhones()) {
                phonesModel.addRow(new Object[]{pn.getType(), pn.getNumber()});
            }
        }

        JScrollPane scrollPane = new JScrollPane(phonesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Телефонные номера"));
        add(scrollPane, BorderLayout.CENTER);

        // Кнопки управления телефонами
        JPanel phoneButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addPhoneBtn = new JButton("Добавить номер");
        JButton removePhoneBtn = new JButton("Удалить номер");
        addPhoneBtn.addActionListener(e -> {
            phonesModel.addRow(new Object[]{PhoneType.MOBILE, ""});
        });
        removePhoneBtn.addActionListener(e -> {
            int row = phonesTable.getSelectedRow();
            if (row >= 0) {
                phonesModel.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(this, "Выберите номер для удаления",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
            }
        });
        phoneButtons.add(addPhoneBtn);
        phoneButtons.add(removePhoneBtn);

        // Кнопки OK / Cancel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(phoneButtons, BorderLayout.WEST);

        JPanel okCancel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("Сохранить");
        JButton cancelBtn = new JButton("Отмена");
        okBtn.addActionListener(e -> onOk());
        cancelBtn.addActionListener(e -> {
            confirmed = false;
            dispose();
        });
        okCancel.add(okBtn);
        okCancel.add(cancelBtn);
        bottomPanel.add(okCancel, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void onOk() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите ФИО абонента",
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<PhoneNumber> phones = new ArrayList<>();
        for (int i = 0; i < phonesModel.getRowCount(); i++) {
            Object typeObj = phonesModel.getValueAt(i, 0);
            Object numObj = phonesModel.getValueAt(i, 1);
            PhoneType type = typeObj instanceof PhoneType ? (PhoneType) typeObj : PhoneType.OTHER;
            String number = numObj != null ? numObj.toString().trim() : "";
            if (!number.isEmpty()) {
                phones.add(new PhoneNumber(number, type));
            }
        }

        resultContact = new Contact(name, phones);
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Contact getContact() {
        return resultContact;
    }
}
