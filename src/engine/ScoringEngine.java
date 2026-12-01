package engine;

import model.FieldState;
import model.Lead;
import model.LeadField;
import model.ScoreResult;

import java.util.HashMap;
import java.util.Map;

public class ScoringEngine {
    private final Map<String, Integer> budgetTable;

    public ScoringEngine() {
        this.budgetTable = new HashMap<>();
        this.budgetTable.put("HIGH", 25);
        this.budgetTable.put("MEDIUM", 20);
        this.budgetTable.put("LOW", 12);
        this.budgetTable.put("VAGUE", 8);
    }

    public ScoreResult calculateScore(Lead lead) {
        int budgetScore = scoreBudget(lead.getField("budget"));
        int locationScore = scoreLocation(lead.getField("location"));
        int timelineScore = scoreTimeline(lead.getField("timeline"));
        int authorityScore = scoreAuthority(lead.getField("authority"));
        int clarityScore = scoreRequirement(lead.getField("requirement"));

        return new ScoreResult(budgetScore, locationScore, timelineScore, authorityScore, clarityScore);
    }

    private int scoreBudget(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) {
            return 0;
        }
        String norm = field.getNormalizedValue();
        if (norm == null) return 0;
        for (Map.Entry<String, Integer> entry : budgetTable.entrySet()) {
            if (norm.toUpperCase().startsWith(entry.getKey())) {
                int base = entry.getValue();
                return field.getState() == FieldState.AMBIGUOUS ? Math.max(5, base - 5) : base;
            }
        }
        return field.getState() == FieldState.AMBIGUOUS ? 6 : 15;
    }

    private int scoreLocation(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) {
            return 0;
        }
        return field.getState() == FieldState.KNOWN ? 20 : 8;
    }

    private int scoreTimeline(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) {
            return 0;
        }
        String norm = field.getNormalizedValue();
        if (norm == null) return 0;
        if (norm.startsWith("IMMEDIATE")) return 25;
        if (norm.startsWith("SHORT_TERM")) return 18;
        if (norm.startsWith("LONG_TERM")) return field.getState() == FieldState.AMBIGUOUS ? 4 : 7;
        return 5;
    }

    private int scoreAuthority(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) {
            return 0;
        }
        String norm = field.getNormalizedValue();
        if ("VERIFIED_DECISION_MAKER".equals(norm)) return 15;
        if ("DECISION_MAKER".equals(norm)) return 12;
        if (norm != null && norm.contains("NEEDS_APPROVAL")) return 5;
        return 6;
    }

    private int scoreRequirement(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) {
            return 0;
        }
        if (field.getState() == FieldState.AMBIGUOUS) return 6;
        String norm = field.getNormalizedValue();
        if (norm != null && norm.matches(".*\\d+.*")) {
            return 15;
        }
        return 12;
    }
}
