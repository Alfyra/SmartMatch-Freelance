package com.smartmatch.matching;

import com.smartmatch.model.Freelancer;
import com.smartmatch.model.Project;
import java.io.Serializable;

/** Abstraction: kontrak algoritma pencocokan (pola Strategy). */
public interface MatchingStrategy extends Serializable {
    double calculate(Project project, Freelancer freelancer);
}
