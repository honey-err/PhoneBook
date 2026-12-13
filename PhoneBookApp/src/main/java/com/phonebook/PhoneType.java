package com.phonebook;

public enum PhoneType {
    MOBILE("Мобильный"),
    HOME("Домашний"),
    WORK("Рабочий"),
    FAX("Факс"),
    OTHER("Другой");

    private final String displayName;

    PhoneType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
