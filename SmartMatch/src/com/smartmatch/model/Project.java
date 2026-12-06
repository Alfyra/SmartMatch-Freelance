package com.smartmatch.model;

import com.smartmatch.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Project implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Client client; // Association
    private final String title;
    private final ExpertiseCategory category;
    private final Set<String> requiredSkills = new HashSet<>();
    private final double budget;
    private final LocalDate deadline;
    private final int estimatedDays;
    private ProjectStatus status = ProjectStatus.OPEN;
    private final List<Milestone> milestones = new ArrayList<>(); // Composition

    public Project(String id, Client client, String title, ExpertiseCategory category,
                   Collection<String> requiredSkills, double budget, LocalDate deadline, int estimatedDays) {
        if (client == null) throw new ValidationException("Client wajib diisi.");
        if (title == null || title.isBlank()) throw new ValidationException("Judul proyek wajib diisi.");
        if (category == null) throw new ValidationException("Kategori wajib diisi.");
        if (budget <= 0) throw new ValidationException("Anggaran harus lebih dari 0.");
        if (deadline == null || !deadline.isAfter(LocalDate.now())) {
            throw new ValidationException("Tenggat harus setelah hari ini.");
        }
        if (estimatedDays <= 0) throw new ValidationException("Estimasi hari harus lebih dari 0.");
        if (requiredSkills != null) {
            for (String s : requiredSkills) {
                if (s != null && !s.isBlank()) this.requiredSkills.add(s.trim().toLowerCase());
            }
        }
        if (this.requiredSkills.isEmpty()) throw new ValidationException("Minimal satu keahlian wajib diisi.");
        this.id = id;
        this.client = client;
        this.title = title.trim();
        this.category = category;
        this.budget = budget;
        this.deadline = deadline;
        this.estimatedDays = estimatedDays;
    }

    public String getId() { return id; }
    public Client getClient() { return client; }
    public String getTitle() { return title; }
    public ExpertiseCategory getCategory() { return category; }
    public Set<String> getRequiredSkills() { return Collections.unmodifiableSet(requiredSkills); }
    public double getBudget() { return budget; }
    public LocalDate getDeadline() { return deadline; }
    public int getEstimatedDays() { return estimatedDays; }
    public ProjectStatus getStatus() { return status; }
    public List<Milestone> getMilestones() { return Collections.unmodifiableList(milestones); }

    public void addMilestone(String title) {
        if (title == null || title.isBlank()) throw new ValidationException("Judul milestone wajib diisi.");
        if (status == ProjectStatus.COMPLETED) throw new ValidationException("Proyek sudah selesai.");
        milestones.add(new Milestone(title.trim()));
    }

    /** BR-06: hanya proyek OPEN yang dapat ditugaskan. */
    public void markAssigned() {
        if (status != ProjectStatus.OPEN) {
            throw new ValidationException("Proyek tidak berstatus OPEN (saat ini " + status + ").");
        }
        status = ProjectStatus.ASSIGNED;
    }

    public void completeMilestone(int index) {
        if (status == ProjectStatus.OPEN) throw new ValidationException("Proyek belum ditugaskan ke freelancer.");
        if (index < 0 || index >= milestones.size()) throw new ValidationException("Nomor milestone tidak valid.");
        milestones.get(index).markDone();
        refreshStatus();
    }

    public int progressPercent() {
        if (milestones.isEmpty()) return 0;
        long done = milestones.stream().filter(Milestone::isDone).count();
        return (int) (done * 100 / milestones.size());
    }

    /** BR-07: proyek COMPLETED jika semua milestone DONE. */
    public void refreshStatus() {
        if (status == ProjectStatus.ASSIGNED || status == ProjectStatus.IN_PROGRESS) {
            if (!milestones.isEmpty() && progressPercent() == 100) {
                status = ProjectStatus.COMPLETED;
            } else if (progressPercent() > 0) {
                status = ProjectStatus.IN_PROGRESS;
            }
        }
    }
}
