package com.smartmatch.service;

import com.smartmatch.exception.DataNotFoundException;
import com.smartmatch.exception.ValidationException;
import com.smartmatch.matching.MatchResult;
import com.smartmatch.matching.MatchingEngine;
import com.smartmatch.matching.WeightedMatchingStrategy;
import com.smartmatch.model.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

public class MarketplaceService {
    private List<User> users = new ArrayList<>();         // Aggregation
    private List<Project> projects = new ArrayList<>();   // Aggregation
    private List<Contract> contracts = new ArrayList<>(); // Aggregation
    private int counter = 0;
    private final MatchingEngine engine;

    public MarketplaceService() {
        this(new MatchingEngine(new WeightedMatchingStrategy()));
    }

    public MarketplaceService(MatchingEngine engine) { this.engine = engine; }

    private String nextId(String prefix) { return prefix + String.format("%03d", ++counter); }

    // ---------- Registrasi ----------
    private void ensureEmailUnique(String email) {
        String e = email == null ? "" : email.trim().toLowerCase();
        for (User u : users) {
            if (u.getEmail().equals(e)) throw new ValidationException("Email sudah terdaftar.");
        }
    }

    public Client registerClient(String name, String email, String company) {
        ensureEmailUnique(email);
        Client c = new Client(nextId("C"), name, email, company);
        users.add(c);
        return c;
    }

    public Freelancer registerFreelancer(String name, String email, ExpertiseCategory category,
                                         Collection<String> skills, double minBudget, LocalDate availableFrom) {
        ensureEmailUnique(email);
        Freelancer f = new Freelancer(nextId("F"), name, email, category, skills, minBudget, availableFrom);
        users.add(f);
        return f;
    }

    // ---------- Proyek ----------
    public Project postProject(String clientId, String title, ExpertiseCategory category,
                               Collection<String> skills, double budget, LocalDate deadline, int estimatedDays)
            throws DataNotFoundException {
        Client client = findClient(clientId);
        Project p = new Project(nextId("P"), client, title, category, skills, budget, deadline, estimatedDays);
        projects.add(p);
        return p;
    }

    public void addMilestone(String projectId, String title) throws DataNotFoundException {
        findProject(projectId).addMilestone(title);
    }

    public List<MatchResult> findCandidates(String projectId) throws DataNotFoundException {
        Project p = findProject(projectId);
        return engine.rank(p, getFreelancers());
    }

    public Contract assign(String projectId, String freelancerId, double price) throws DataNotFoundException {
        Project p = findProject(projectId);
        Freelancer f = findFreelancer(freelancerId);
        Contract k = new Contract(nextId("K"), p, f, price); // validasi harga (BR-09)
        p.markAssigned();                                     // validasi status (BR-06)
        contracts.add(k);
        return k;
    }

    public void completeMilestone(String projectId, int index) throws DataNotFoundException {
        findProject(projectId).completeMilestone(index);
    }

    public void review(String contractId, int rating, String comment) throws DataNotFoundException {
        Contract k = findContract(contractId);
        Review r = new Review(rating, comment); // validasi 1..5 (BR-08)
        k.giveReview(r);
    }

    // ---------- Pencarian ----------
    public Client findClient(String id) throws DataNotFoundException {
        for (User u : users) if (u instanceof Client && u.getId().equalsIgnoreCase(id)) return (Client) u;
        throw new DataNotFoundException("Client dengan id " + id + " tidak ditemukan.");
    }

    public Freelancer findFreelancer(String id) throws DataNotFoundException {
        for (User u : users) if (u instanceof Freelancer && u.getId().equalsIgnoreCase(id)) return (Freelancer) u;
        throw new DataNotFoundException("Freelancer dengan id " + id + " tidak ditemukan.");
    }

    public Project findProject(String id) throws DataNotFoundException {
        for (Project p : projects) if (p.getId().equalsIgnoreCase(id)) return p;
        throw new DataNotFoundException("Proyek dengan id " + id + " tidak ditemukan.");
    }

    public Contract findContract(String id) throws DataNotFoundException {
        for (Contract k : contracts) if (k.getId().equalsIgnoreCase(id)) return k;
        throw new DataNotFoundException("Kontrak dengan id " + id + " tidak ditemukan.");
    }

    public Contract findContractByProject(String projectId) throws DataNotFoundException {
        for (Contract k : contracts) if (k.getProject().getId().equalsIgnoreCase(projectId)) return k;
        throw new DataNotFoundException("Proyek " + projectId + " belum memiliki kontrak.");
    }

    // ---------- Koleksi ----------
    public List<User> getUsers() { return Collections.unmodifiableList(users); }
    public List<Project> getProjects() { return Collections.unmodifiableList(projects); }
    public List<Contract> getContracts() { return Collections.unmodifiableList(contracts); }

    public List<Freelancer> getFreelancers() {
        List<Freelancer> list = new ArrayList<>();
        for (User u : users) if (u instanceof Freelancer) list.add((Freelancer) u);
        return list;
    }

    public List<Client> getClients() {
        List<Client> list = new ArrayList<>();
        for (User u : users) if (u instanceof Client) list.add((Client) u);
        return list;
    }

    // ---------- Penyimpanan data (Java Serialization) ----------
    private static class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;
        List<User> users;
        List<Project> projects;
        List<Contract> contracts;
        int counter;
    }

    public void save(String path) throws IOException {
        Path p = Paths.get(path);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Snapshot s = new Snapshot();
        s.users = users;
        s.projects = projects;
        s.contracts = contracts;
        s.counter = counter;
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(p))) {
            out.writeObject(s);
        }
    }

    public void load(String path) throws IOException, ClassNotFoundException {
        Path p = Paths.get(path);
        if (!Files.exists(p) || Files.size(p) == 0) return;
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(p))) {
            Snapshot s = (Snapshot) in.readObject();
            users = new ArrayList<>(s.users);
            projects = new ArrayList<>(s.projects);
            contracts = new ArrayList<>(s.contracts);
            counter = s.counter;
        }
    }
}
