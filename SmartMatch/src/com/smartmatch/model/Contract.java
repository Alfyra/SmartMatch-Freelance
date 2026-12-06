package com.smartmatch.model;

import com.smartmatch.exception.ValidationException;
import java.io.Serializable;

public class Contract implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Project project;       // Association
    private final Freelancer freelancer; // Association
    private final double agreedPrice;
    private Review review;               // Composition

    public Contract(String id, Project project, Freelancer freelancer, double agreedPrice) {
        if (project == null || freelancer == null) throw new ValidationException("Proyek dan freelancer wajib diisi.");
        if (agreedPrice <= 0) throw new ValidationException("Harga kesepakatan harus lebih dari 0.");
        if (agreedPrice > project.getBudget()) {
            throw new ValidationException("Harga kesepakatan melebihi anggaran proyek.");
        }
        this.id = id;
        this.project = project;
        this.freelancer = freelancer;
        this.agreedPrice = agreedPrice;
    }

    public String getId() { return id; }
    public Project getProject() { return project; }
    public Freelancer getFreelancer() { return freelancer; }
    public double getAgreedPrice() { return agreedPrice; }
    public Review getReview() { return review; }

    /** BR-08: penilaian hanya untuk proyek COMPLETED dan hanya sekali. */
    public void giveReview(Review r) {
        if (project.getStatus() != ProjectStatus.COMPLETED) {
            throw new ValidationException("Penilaian hanya untuk proyek yang sudah selesai.");
        }
        if (review != null) throw new ValidationException("Kontrak ini sudah dinilai.");
        this.review = r;
        freelancer.addReview(r);
    }
}
