package com.phonebook;

import java.io.Serializable;
import java.util.Objects;

public class PhoneNumber implements Serializable {
    private static final long serialVersionUID = 1L;

    private String number;
    private PhoneType type;

    public PhoneNumber() {
        this.number = "";
        this.type = PhoneType.MOBILE;
    }

    public PhoneNumber(String number, PhoneType type) {
        this.number = number != null ? number.trim() : "";
        this.type = type != null ? type : PhoneType.OTHER;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number != null ? number.trim() : "";
    }

    public PhoneType getType() {
        return type;
    }

    public void setType(PhoneType type) {
        this.type = type != null ? type : PhoneType.OTHER;
    }

    @Override
    public String toString() {
        return type.getDisplayName() + ": " + number;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PhoneNumber that = (PhoneNumber) o;
        return Objects.equals(number, that.number) && type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, type);
    }
}
