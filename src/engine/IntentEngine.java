package engine;

import model.FieldState;
import model.IntentResult;
import model.IntentType;
import model.Lead;
import model.LeadField;

public class IntentEngine {
    public IntentResult determineIntent(Lead lead) {
        LeadField timeline = lead.getField("timeline");
        LeadField budget = lead.getField("budget");
        LeadField authority = lead.getField("authority");
        LeadField location = lead.getField("location");
        LeadField requirement = lead.getField("requirement");

        int knownCount = 0;
        for (LeadField f : lead.getAllFields().values()) {
            if (f != null && f.getState() == FieldState.KNOWN) {
                knownCount++;
            }
        }

        boolean urgentOrNear = timeline != null && timeline.getState() == FieldState.KNOWN
                && timeline.getNormalizedValue() != null
                && (timeline.getNormalizedValue().startsWith("IMMEDIATE")
                    || timeline.getNormalizedValue().startsWith("SHORT_TERM"));

        boolean hasBudget = budget != null && budget.getState() == FieldState.KNOWN;
        boolean hasAuthority = authority != null && authority.getState() == FieldState.KNOWN;

        if (urgentOrNear && (hasBudget || hasAuthority)) {
            return new IntentResult(
                    IntentType.READY,
                    "Timeline=" + timeline.getNormalizedValue() + ", Budget=" + safeVal(budget) + ", Authority=" + safeVal(authority),
                    "Customer has an active near-term timeline along with clear budget or buying authority."
            );
        }

        boolean hasPropertyOrLoc = (location != null && location.getState() == FieldState.KNOWN)
                || (requirement != null && requirement.getState() == FieldState.KNOWN);

        if (knownCount >= 2 && (hasBudget || hasPropertyOrLoc)) {
            return new IntentResult(
                    IntentType.COMPARING,
                    "KnownFields=" + knownCount + ", Location=" + safeVal(location) + ", Requirement=" + safeVal(requirement),
                    "Customer is evaluating specific property options/locations but lacks full urgency or commitment."
            );
        }

        if (knownCount >= 1 || (timeline != null && timeline.getState() == FieldState.AMBIGUOUS)) {
            return new IntentResult(
                    IntentType.BROWSING,
                    "KnownFields=" + knownCount + ", Timeline=" + safeVal(timeline),
                    "Customer is in early exploration stage with vague or long-term signals."
            );
        }

        return new IntentResult(
                IntentType.UNKNOWN,
                "Insufficient clear signals",
                "Not enough clear information to determine purchase intent."
        );
    }

    private String safeVal(LeadField f) {
        return (f == null || f.getNormalizedValue() == null) ? "UNKNOWN" : f.getNormalizedValue();
    }
}
