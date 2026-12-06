package com.smartmatch.matching;

import com.smartmatch.model.Freelancer;
import com.smartmatch.model.Project;
import java.util.Set;

/** BR-04: keahlian 50 + kategori 15 + anggaran 20 + waktu 15. */
public class WeightedMatchingStrategy implements MatchingStrategy {
    private static final long serialVersionUID = 1L;

    @Override
    public double calculate(Project p, Freelancer f) {
        Set<String> required = p.getRequiredSkills();
        long matched = required.stream().filter(f.getSkills()::contains).count();
        double skillScore = required.isEmpty() ? 0 : (double) matched / required.size() * 50;

        double categoryScore = p.getCategory() == f.getCategory() ? 15 : 0;

        double budgetScore = p.getBudget() >= f.getMinBudget()
                ? 20 : p.getBudget() / f.getMinBudget() * 20;

        boolean fitsDeadline = !f.getAvailableFrom().plusDays(p.getEstimatedDays()).isAfter(p.getDeadline());
        double timeScore = fitsDeadline ? 15 : 0;

        return skillScore + categoryScore + budgetScore + timeScore;
    }
}
