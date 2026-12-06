package com.smartmatch;

import com.smartmatch.exception.DataNotFoundException;
import com.smartmatch.exception.ValidationException;
import com.smartmatch.matching.MatchResult;
import com.smartmatch.model.*;
import com.smartmatch.service.MarketplaceService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final String DATA_FILE = "data/smartmatch.dat";

    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("id-ID")); // format angka Indonesia
        MarketplaceService svc = new MarketplaceService();
        try {
            svc.load(DATA_FILE);
        } catch (Exception e) {
            System.out.println("Data lama tidak dapat dimuat, memulai dengan data kosong.");
        }

        boolean running = true;
        while (running) {
            printMenu();
            try {
                int choice = readInt("Pilih menu > ");
                switch (choice) {
                    case 1 -> registerClient(svc);
                    case 2 -> registerFreelancer(svc);
                    case 3 -> postProject(svc);
                    case 4 -> addMilestone(svc);
                    case 5 -> showCandidates(svc);
                    case 6 -> assign(svc);
                    case 7 -> completeMilestone(svc);
                    case 8 -> review(svc);
                    case 9 -> listAll(svc);
                    case 10 -> { svc.save(DATA_FILE); System.out.println("Data tersimpan di " + DATA_FILE); }
                    case 11 -> seed(svc);
                    case 0 -> { svc.save(DATA_FILE); System.out.println("Data tersimpan. Sampai jumpa!"); running = false; }
                    default -> System.out.println("Menu tidak dikenal.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("\nInput berakhir. Menyimpan data dan keluar.");
                try { svc.save(DATA_FILE); } catch (Exception ignored) { }
                running = false;
            } catch (ValidationException | DataNotFoundException e) {
                System.out.println("Galat: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Terjadi kesalahan: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("     SMARTMATCH - FREELANCE MATCHING");
        System.out.println("==========================================");
        System.out.println(" 1. Daftar Client");
        System.out.println(" 2. Daftar Freelancer");
        System.out.println(" 3. Posting Proyek");
        System.out.println(" 4. Tambah Milestone");
        System.out.println(" 5. Lihat Kandidat Cocok");
        System.out.println(" 6. Tugaskan Freelancer");
        System.out.println(" 7. Selesaikan Milestone");
        System.out.println(" 8. Beri Penilaian");
        System.out.println(" 9. Lihat Semua Data");
        System.out.println("10. Simpan Data");
        System.out.println("11. Isi Data Contoh");
        System.out.println(" 0. Keluar");
        System.out.println("------------------------------------------");
    }

    // ---------- input helpers ----------
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static int readInt(String prompt) {
        try {
            return Integer.parseInt(readLine(prompt));
        } catch (NumberFormatException e) {
            throw new ValidationException("Input harus berupa angka bulat.");
        }
    }

    private static double readDouble(String prompt) {
        try {
            return Double.parseDouble(readLine(prompt));
        } catch (NumberFormatException e) {
            throw new ValidationException("Input harus berupa angka.");
        }
    }

    private static LocalDate readDate(String prompt) {
        try {
            return LocalDate.parse(readLine(prompt + " (yyyy-MM-dd): "));
        } catch (DateTimeParseException e) {
            throw new ValidationException("Format tanggal harus yyyy-MM-dd.");
        }
    }

    private static List<String> readSkills() {
        return Arrays.asList(readLine("Keahlian (pisahkan koma): ").split(","));
    }

    private static ExpertiseCategory readCategory() {
        ExpertiseCategory[] all = ExpertiseCategory.values();
        for (int i = 0; i < all.length; i++) System.out.println("  " + (i + 1) + ". " + all[i]);
        int n = readInt("Pilih kategori: ");
        if (n < 1 || n > all.length) throw new ValidationException("Nomor kategori tidak valid.");
        return all[n - 1];
    }

    // ---------- fitur ----------
    private static void registerClient(MarketplaceService svc) {
        Client c = svc.registerClient(readLine("Nama: "), readLine("Email: "), readLine("Perusahaan: "));
        System.out.println("Berhasil: " + c.describe());
    }

    private static void registerFreelancer(MarketplaceService svc) {
        String name = readLine("Nama: ");
        String email = readLine("Email: ");
        ExpertiseCategory cat = readCategory();
        List<String> skills = readSkills();
        double min = readDouble("Anggaran minimum (Rp): ");
        LocalDate avail = readDate("Tersedia mulai");
        Freelancer f = svc.registerFreelancer(name, email, cat, skills, min, avail);
        System.out.println("Berhasil: " + f.describe());
    }

    private static void postProject(MarketplaceService svc) throws DataNotFoundException {
        svc.getClients().forEach(c -> System.out.println("  " + c.describe()));
        String clientId = readLine("Id Client: ");
        String title = readLine("Judul proyek: ");
        ExpertiseCategory cat = readCategory();
        List<String> skills = readSkills();
        double budget = readDouble("Anggaran (Rp): ");
        LocalDate deadline = readDate("Tenggat");
        int days = readInt("Estimasi hari kerja: ");
        Project p = svc.postProject(clientId, title, cat, skills, budget, deadline, days);
        System.out.println("Proyek terbit dengan id " + p.getId() + " (status " + p.getStatus() + ")");
    }

    private static void showProjects(MarketplaceService svc) {
        for (Project p : svc.getProjects()) {
            System.out.printf("  [%s] %s | %s | Rp %,.0f | %s | progres %d%%%n", p.getId(), p.getTitle(),
                    p.getCategory(), p.getBudget(), p.getStatus(), p.progressPercent());
        }
    }

    private static void addMilestone(MarketplaceService svc) throws DataNotFoundException {
        showProjects(svc);
        svc.addMilestone(readLine("Id proyek: "), readLine("Judul milestone: "));
        System.out.println("Milestone ditambahkan.");
    }

    private static void showCandidates(MarketplaceService svc) throws DataNotFoundException {
        showProjects(svc);
        String pid = readLine("Id proyek: ");
        Project p = svc.findProject(pid);
        List<MatchResult> results = svc.findCandidates(pid);
        System.out.printf("%nKandidat untuk: %s (Rp %,.0f)%n", p.getTitle(), p.getBudget());
        if (results.isEmpty()) {
            System.out.println("Belum ada kandidat dengan skor minimal 30.");
            return;
        }
        System.out.printf("%-3s %-6s %-14s %-6s %-7s %s%n", "#", "Id", "Nama", "Skor", "Rating", "Keahlian cocok");
        int rank = 1;
        for (MatchResult r : results) {
            Freelancer f = r.getFreelancer();
            String rating = f.getReviews().isEmpty() ? "-" : String.format("%.1f", f.averageRating());
            System.out.printf("%-3d %-6s %-14s %-6.1f %-7s %s%n", rank++, f.getId(), f.getName(),
                    r.getScore(), rating, r.getMatchedSkills());
        }
    }

    private static void assign(MarketplaceService svc) throws DataNotFoundException {
        showProjects(svc);
        String pid = readLine("Id proyek: ");
        String fid = readLine("Id freelancer: ");
        double price = readDouble("Harga kesepakatan (Rp): ");
        Contract k = svc.assign(pid, fid, price);
        System.out.printf("Kontrak %s dibuat: %s dikerjakan %s seharga Rp %,.0f%n", k.getId(),
                k.getProject().getTitle(), k.getFreelancer().getName(), k.getAgreedPrice());
    }

    private static void completeMilestone(MarketplaceService svc) throws DataNotFoundException {
        showProjects(svc);
        String pid = readLine("Id proyek: ");
        Project p = svc.findProject(pid);
        List<Milestone> ms = p.getMilestones();
        for (int i = 0; i < ms.size(); i++) {
            System.out.printf("  %d. %s [%s]%n", i + 1, ms.get(i).getTitle(), ms.get(i).getStatus());
        }
        int n = readInt("Nomor milestone yang selesai: ");
        svc.completeMilestone(pid, n - 1);
        System.out.println("Progres " + p.progressPercent() + "%, status proyek: " + p.getStatus());
    }

    private static void review(MarketplaceService svc) throws DataNotFoundException {
        showProjects(svc);
        String pid = readLine("Id proyek: ");
        Contract k = svc.findContractByProject(pid);
        int rating = readInt("Rating (1-5): ");
        String comment = readLine("Komentar: ");
        svc.review(k.getId(), rating, comment);
        System.out.printf("Penilaian tersimpan. Rata-rata rating %s: %.1f%n",
                k.getFreelancer().getName(), k.getFreelancer().averageRating());
    }

    private static void listAll(MarketplaceService svc) {
        System.out.println("--- PENGGUNA ---");
        svc.getUsers().forEach(u -> System.out.println("  " + u.describe())); // polymorphism
        System.out.println("--- PROYEK ---");
        showProjects(svc);
        System.out.println("--- KONTRAK ---");
        for (Contract k : svc.getContracts()) {
            System.out.printf("  [%s] %s <- %s | Rp %,.0f | %s%n", k.getId(), k.getProject().getTitle(),
                    k.getFreelancer().getName(), k.getAgreedPrice(),
                    k.getReview() == null ? "belum dinilai" : "rating " + k.getReview().getRating());
        }
    }

    private static void seed(MarketplaceService svc) throws DataNotFoundException {
        try {
            Client c = svc.registerClient("Rina", "rina@majujaya.co.id", "PT Maju Jaya");
            LocalDate today = LocalDate.now();
            svc.registerFreelancer("Budi", "budi@mail.com", ExpertiseCategory.WEB_DEVELOPMENT,
                    List.of("java", "mysql", "spring"), 5_000_000, today);
            svc.registerFreelancer("Sari", "sari@mail.com", ExpertiseCategory.WEB_DEVELOPMENT,
                    List.of("java", "html"), 3_000_000, today.plusDays(5));
            svc.registerFreelancer("Andi", "andi@mail.com", ExpertiseCategory.GRAPHIC_DESIGN,
                    List.of("photoshop", "figma"), 2_000_000, today);
            Project p = svc.postProject(c.getId(), "Website Toko Online", ExpertiseCategory.WEB_DEVELOPMENT,
                    List.of("java", "mysql"), 8_000_000, today.plusDays(45), 30);
            System.out.println("Data contoh dibuat. Coba menu 5 dengan id proyek " + p.getId());
        } catch (ValidationException e) {
            System.out.println("Data contoh sudah ada: " + e.getMessage());
        }
    }
}
