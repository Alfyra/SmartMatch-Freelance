package com.smartmatch.model;

import com.smartmatch.exception.ValidationException;
import java.io.Serializable;

/** Abstraction: kelas abstrak induk Client dan Freelancer. */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String EMAIL_REGEX = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final String id;
    private final String name;
    private final String email;

    // Constructor dengan validasi (Encapsulation)
    protected User(String id, String name, String email) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Nama tidak boleh kosong.");
        }
        if (email == null || !email.matches(EMAIL_REGEX)) {
            throw new ValidationException("Format email tidak valid.");
        }
        this.id = id;
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    /** Polymorphism: tiap subclass mendefinisikan perannya sendiri. */
    public abstract String getRole();

    public String describe() {
        return String.format("[%s] %s - %s <%s>", id, getRole(), name, email);
    }
}
