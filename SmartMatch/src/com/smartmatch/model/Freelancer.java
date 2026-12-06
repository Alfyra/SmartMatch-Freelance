package com.smartmatch.model;

import com.smartmatch.exception.ValidationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Inheritance: Freelancer adalah User pencari pekerjaan. */
public class Freelancer extends User {
    private static final long serialVersionUID = 1L;

    private final ExpertiseCategory category;
    private final Set<String> skills = new HashSet<>();
    private final double minBudget;
    private final LocalDate availableFrom;
    private final List<Review> reviews = new ArrayList<>(); // Aggregation

    public Freelancer(String id, String name, String email, ExpertiseCategory category,
                      Collection<String> skills, double minBudget, LocalDate availableFrom) {
        super(id, name, email);
        if (category == null) throw new ValidationException("Kategori keahlian wajib diisi.");
        if (skills == null || skills.isEmpty()) throw new ValidationException("Minimal satu keahlian wajib diisi.");
        if (minBudget < 0) throw new ValidationException("Anggaran minimum tidak boleh negatif.");
        if (availableFrom == null) throw new ValidationException("Tanggal tersedia wajib diisi.");
        this.category = category;
        for (String s : skills) {
            if (s != null && !s.isBlank()) this.skills.add(s.trim().toLowerCase());
        }
        if (this.skills.isEmpty()) throw new ValidationException("Minimal satu keahlian wajib diisi.");
        this.minBudget = minBudget;
        this.availableFrom = availableFrom;
    }

    public ExpertiseCategory getCategory() { return category; }
    public Set<String> getSkills() { return Collections.unmodifiableSet(skills); }
    public double getMinBudget() { return minBudget; }
    public LocalDate getAvailableFrom() { return availableFrom; }
    public List<Review> getReviews() { return Collections.unmodifiableList(reviews); }

    public void addReview(Review review) {
        if (review == null) throw new ValidationException("Review tidak boleh kosong.");
        reviews.add(review);
    }

    public double averageRating() {
        if (reviews.isEmpty()) return 0.0;
        double total = 0;
        for (Review r : reviews) total += r.getRating();
        return total / reviews.size();
    }

    @Override
    public String getRole() { return "Freelancer"; }

    @Override
    public String describe() {
        String rating = reviews.isEmpty() ? "-" : String.format("%.1f", averageRating());
        return super.describe() + String.format(" | %s | skill=%s | min=Rp %,.0f | tersedia=%s | rating=%s",
                category, skills, minBudget, availableFrom, rating);
    }
}
