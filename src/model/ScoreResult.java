package model;

public class ScoreResult {
    private final int budgetScore;
    private final int locationScore;
    private final int timelineScore;
    private final int authorityScore;
    private final int requirementClarityScore;
    private final int totalScore;

    public ScoreResult(
            int budgetScore,
            int locationScore,
            int timelineScore,
            int authorityScore,
            int requirementClarityScore) {
        this.budgetScore = budgetScore;
        this.locationScore = locationScore;
        this.timelineScore = timelineScore;
        this.authorityScore = authorityScore;
        this.requirementClarityScore = requirementClarityScore;
        this.totalScore = budgetScore + locationScore + timelineScore + authorityScore + requirementClarityScore;
    }

    public int getBudgetScore() {
        return budgetScore;
    }

    public int getLocationScore() {
        return locationScore;
    }

    public int getTimelineScore() {
        return timelineScore;
    }

    public int getAuthorityScore() {
        return authorityScore;
    }

    public int getRequirementClarityScore() {
        return requirementClarityScore;
    }

    public int getTotalScore() {
        return totalScore;
    }
}
