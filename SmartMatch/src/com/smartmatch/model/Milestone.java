package com.smartmatch.model;

import java.io.Serializable;

public class Milestone implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String title;
    private MilestoneStatus status = MilestoneStatus.PENDING;

    public Milestone(String title) { this.title = title; }

    public String getTitle() { return title; }
    public MilestoneStatus getStatus() { return status; }
    public boolean isDone() { return status == MilestoneStatus.DONE; }
    public void markDone() { status = MilestoneStatus.DONE; }
}
