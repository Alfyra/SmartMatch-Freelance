package com.smartmatch.matching;

import com.smartmatch.model.Freelancer;
import com.smartmatch.model.Project;
import java.util.Set;
import java.util.TreeSet;

public class MatchResult {
    private final Freelancer freelancer;
    private final double score;
    private final Set<String> matchedSkills = new TreeSet<>();

    public MatchResult(Project project, Freelancer freelancer, double score) {
        this.freelancer = freelancer;
        this.score = score;
        for (String s : project.getRequiredSkills()) {
            if (freelancer.getSkills().contains(s)) matchedSkills.add(s);
        }
    }

    public Freelancer getFreelancer() { return freelancer; }
    public double getScore() { return score; }
    public Set<String> getMatchedSkills() { return matchedSkills; }
}
