package com.smartmatch.test;

import com.smartmatch.exception.ValidationException;
import com.smartmatch.matching.MatchResult;
import com.smartmatch.matching.MatchingEngine;
import com.smartmatch.matching.WeightedMatchingStrategy;
import com.smartmatch.model.*;
import com.smartmatch.service.MarketplaceService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Pengujian otomatis 12 skenario tanpa library eksternal. */
public class TestRunner {
    interface Case { void run() throws Exception; }

    private static int passed = 0, failed = 0;
    private static final LocalDate TODAY = LocalDate.now();

    public static void main(String[] args) {
        run("T01 Registrasi client valid", () -> {
            Client c = new MarketplaceService().registerClient("Rina", "rina@mail.com", "PT A");
            check(c.getId().startsWith("C"), "id client terbentuk");
        });
        run("T02 Email tidak valid ditolak", () -> expectInvalid(
                () -> new MarketplaceService().registerClient("Rina", "rina-tanpa-at", "PT A")));
        run("T03 Email duplikat ditolak", () -> {
            MarketplaceService s = new MarketplaceService();
            s.registerClient("Rina", "rina@mail.com", "PT A");
            expectInvalid(() -> s.registerFreelancer("Budi", "rina@mail.com", ExpertiseCategory.WRITING,
                    List.of("seo"), 0, TODAY));
        });
        run("T04 Posting proyek valid", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            check(x.project.getStatus() == ProjectStatus.OPEN, "status OPEN");
        });
        run("T05 Posting proyek anggaran nol ditolak", () -> {
            MarketplaceService s = new MarketplaceService();
            Client c = s.registerClient("Rina", "rina@mail.com", "PT A");
            expectInvalid(() -> {
                try {
                    s.postProject(c.getId(), "X", ExpertiseCategory.WRITING, List.of("seo"), 0, TODAY.plusDays(10), 5);
                } catch (com.smartmatch.exception.DataNotFoundException e) { throw new RuntimeException(e); }
            });
        });
        run("T06 Skor kecocokan sempurna = 100", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            double score = new WeightedMatchingStrategy().calculate(x.project, x.best);
            check(Math.abs(score - 100.0) < 0.001, "skor 100, didapat " + score);
        });
        run("T07 Anggaran di bawah minimum menurunkan skor", () -> {
            Fixture x = new Fixture(2_500_000, 20); // minimum freelancer 5.000.000
            double score = new WeightedMatchingStrategy().calculate(x.project, x.best);
            check(Math.abs(score - 90.0) < 0.001, "skor 90, didapat " + score);
        });
        run("T08 Peringkat terurut dan ambang 30", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            List<MatchResult> r = x.svc.findCandidates(x.project.getId());
            check(r.size() == 2, "hanya 2 kandidat, didapat " + r.size());
            check(r.get(0).getFreelancer() == x.best, "peringkat 1 = freelancer terbaik");
            check(r.get(0).getScore() >= r.get(1).getScore(), "skor menurun");
        });
        run("T09 Menugaskan freelancer", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            Contract k = x.svc.assign(x.project.getId(), x.best.getId(), 7_000_000);
            check(k != null && x.project.getStatus() == ProjectStatus.ASSIGNED, "kontrak dibuat, status ASSIGNED");
        });
        run("T10 Menugaskan proyek non-OPEN ditolak", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            x.svc.assign(x.project.getId(), x.best.getId(), 7_000_000);
            expectInvalid(() -> {
                try { x.svc.assign(x.project.getId(), x.partial.getId(), 6_000_000); }
                catch (com.smartmatch.exception.DataNotFoundException e) { throw new RuntimeException(e); }
            });
        });
        run("T11 Semua milestone selesai => COMPLETED", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            x.svc.addMilestone(x.project.getId(), "Desain");
            x.svc.addMilestone(x.project.getId(), "Implementasi");
            x.svc.assign(x.project.getId(), x.best.getId(), 7_000_000);
            x.svc.completeMilestone(x.project.getId(), 0);
            check(x.project.progressPercent() == 50 && x.project.getStatus() == ProjectStatus.IN_PROGRESS,
                    "progres 50 persen, IN_PROGRESS");
            x.svc.completeMilestone(x.project.getId(), 1);
            check(x.project.progressPercent() == 100 && x.project.getStatus() == ProjectStatus.COMPLETED,
                    "progres 100 persen, COMPLETED");
        });
        run("T12 Penilaian dan persistensi", () -> {
            Fixture x = new Fixture(8_000_000, 20);
            x.svc.addMilestone(x.project.getId(), "Semua");
            Contract k = x.svc.assign(x.project.getId(), x.best.getId(), 7_000_000);
            x.svc.completeMilestone(x.project.getId(), 0);
            expectInvalid(() -> {
                try { x.svc.review(k.getId(), 6, "bad"); }
                catch (com.smartmatch.exception.DataNotFoundException e) { throw new RuntimeException(e); }
            });
            x.svc.review(k.getId(), 5, "Bagus");
            check(Math.abs(x.best.averageRating() - 5.0) < 0.001, "rata-rata rating 5.0");

            Path tmp = Files.createTempFile("smartmatch", ".dat");
            x.svc.save(tmp.toString());
            MarketplaceService loaded = new MarketplaceService();
            loaded.load(tmp.toString());
            check(loaded.getUsers().size() == x.svc.getUsers().size(), "jumlah pengguna sama");
            check(loaded.getContracts().size() == 1, "kontrak termuat");
            check(Math.abs(loaded.getFreelancers().get(0).averageRating()
                    - x.svc.getFreelancers().get(0).averageRating()) < 0.001, "rating termuat");
            Files.deleteIfExists(tmp);
        });

        System.out.println("\nHasil: " + passed + " lulus, " + failed + " gagal dari " + (passed + failed) + " skenario.");
        if (failed > 0) System.exit(1);
    }

    /** Data uji: 1 client, 3 freelancer (terbaik, sebagian cocok, tidak cocok), 1 proyek. */
    static class Fixture {
        final MarketplaceService svc = new MarketplaceService(new MatchingEngine(new WeightedMatchingStrategy()));
        final Freelancer best, partial, poor;
        final Project project;

        Fixture(double budget, int days) throws Exception {
            Client c = svc.registerClient("Rina", "rina@mail.com", "PT A");
            best = svc.registerFreelancer("Budi", "budi@mail.com", ExpertiseCategory.WEB_DEVELOPMENT,
                    List.of("java", "mysql"), 5_000_000, TODAY);
            partial = svc.registerFreelancer("Sari", "sari@mail.com", ExpertiseCategory.WEB_DEVELOPMENT,
                    List.of("java"), 1_000_000, TODAY);
            poor = svc.registerFreelancer("Andi", "andi@mail.com", ExpertiseCategory.GRAPHIC_DESIGN,
                    List.of("photoshop"), 16_000_000, TODAY.plusDays(60));
            project = svc.postProject(c.getId(), "Website Toko", ExpertiseCategory.WEB_DEVELOPMENT,
                    List.of("java", "mysql"), budget, TODAY.plusDays(30), days);
        }
    }

    private static void run(String name, Case c) {
        try {
            c.run();
            passed++;
            System.out.println("LULUS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("GAGAL  " + name + " -> " + t.getMessage());
        }
    }

    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void expectInvalid(Runnable r) {
        try {
            r.run();
        } catch (ValidationException e) {
            return;
        } catch (RuntimeException e) {
            throw e;
        }
        throw new AssertionError("ValidationException seharusnya dilempar");
    }
}
