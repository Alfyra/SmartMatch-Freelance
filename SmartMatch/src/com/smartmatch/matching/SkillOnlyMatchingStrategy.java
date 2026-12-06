package com.smartmatch.matching;

import com.smartmatch.model.Freelancer;
import com.smartmatch.model.Project;
import java.util.Set;

/** Strategi alternatif: hanya membandingkan keahlian (skala 0 sampai 100). */
public class SkillOnlyMatchingStrategy implements MatchingStrategy {
    private static final long serialVersionUID = 1L;

    @Override
    public double calculate(Project p, Freelancer f) {
        Set<String> required = p.getRequiredSkills();
        if (required.isEmpty()) return 0;
        long matched = required.stream().filter(f.getSkills()::contains).count();
        return (double) matched / required.size() * 100;
    }
}
