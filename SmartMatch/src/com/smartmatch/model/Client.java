package com.smartmatch.model;

/** Inheritance: Client adalah User penyedia pekerjaan. */
public class Client extends User {
    private static final long serialVersionUID = 1L;
    private final String company;

    public Client(String id, String name, String email, String company) {
        super(id, name, email);
        this.company = (company == null || company.isBlank()) ? "-" : company.trim();
    }

    public String getCompany() { return company; }

    @Override
    public String getRole() { return "Client"; }

    @Override
    public String describe() {
        return super.describe() + " | Perusahaan: " + company;
    }
}
