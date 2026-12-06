package com.smartmatch.matching;

import com.smartmatch.model.Freelancer;
import com.smartmatch.model.Project;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MatchingEngine {
    public static final double MIN_SCORE = 30.0; // BR-05

    private MatchingStrategy strategy; // Aggregation + dependency injection

    public MatchingEngine(MatchingStrategy strategy) { this.strategy = strategy; }

    public void setStrategy(MatchingStrategy strategy) { this.strategy = strategy; }

    /** Hitung skor semua freelancer, buang yang di bawah ambang, urutkan menurun. */
    public List<MatchResult> rank(Project project, List<Freelancer> freelancers) {
        List<MatchResult> results = new ArrayList<>();
        for (Freelancer f : freelancers) {
            double score = strategy.calculate(project, f);
            if (score >= MIN_SCORE) results.add(new MatchResult(project, f, score));
        }
        results.sort(Comparator.comparingDouble(MatchResult::getScore).reversed());
        return results;
    }
}
