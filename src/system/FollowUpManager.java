package system;

import model.FieldState;
import model.FollowUpQuestion;
import model.Lead;
import model.LeadField;
import model.ValidationResult;
import pipeline.DataNormalizer;
import pipeline.LeadExtractor;

import java.util.List;

public class FollowUpManager {
    private final int retryLimit;
    private final LeadExtractor extractor;
    private final DataNormalizer normalizer;

    public FollowUpManager(int retryLimit, LeadExtractor extractor, DataNormalizer normalizer) {
        this.retryLimit = retryLimit;
        this.extractor = extractor;
        this.normalizer = normalizer;
    }

    public FollowUpQuestion generateNextQuestion(Lead lead, ValidationResult vr) {
        List<String> candidates = vr.getClarificationRequired();
        // Prioritize ambiguous/conflict fields first, then unknown fields
        for (String fieldName : vr.getAmbiguousFields()) {
            LeadField f = lead.getField(fieldName);
            if (f != null && f.getClarificationAttempts() < retryLimit) {
                return buildQuestion(fieldName, f.getState());
            }
        }
        for (String fieldName : candidates) {
            LeadField f = lead.getField(fieldName);
            if (f == null || f.getClarificationAttempts() < retryLimit) {
                return buildQuestion(fieldName, f == null ? FieldState.UNKNOWN : f.getState());
            }
        }
        return null;
    }

    public void processAnswer(Lead lead, String fieldName, String answer) {
        LeadField existing = lead.getField(fieldName);
        int attempts = existing != null ? existing.incrementClarificationAttempts() : 1;

        // Wrap answer with a contextual hint so extractor recognizes standalone answers
        String contextualAnswer = buildContextualAnswer(fieldName, answer);
        Lead temp = extractor.extractFields(contextualAnswer);
        normalizer.normalizeLead(temp);
        LeadField parsed = temp.getField(fieldName);

        if (parsed == null || parsed.getState() == FieldState.UNKNOWN) {
            // Fallback: accept non-empty direct answer as KNOWN if user gave a clear direct value
            String trimmed = answer == null ? "" : answer.trim();
            if (!trimmed.isEmpty() && !trimmed.equalsIgnoreCase("not sure") && !trimmed.equalsIgnoreCase("skip")) {
                parsed = new LeadField(trimmed, trimmed, FieldState.KNOWN);
            } else {
                parsed = new LeadField(trimmed, null, FieldState.UNKNOWN);
            }
        }
        while (parsed.getClarificationAttempts() < attempts) {
            parsed.incrementClarificationAttempts();
        }
        lead.setField(fieldName, parsed);
    }

    private String buildContextualAnswer(String fieldName, String answer) {
        if (answer == null) return "";
        String trimmed = answer.trim();
        switch (fieldName) {
            case "location":
                return trimmed.toLowerCase().startsWith("in ") ? trimmed : "in " + trimmed;
            case "budget":
                return trimmed.toLowerCase().contains("budget") ? trimmed : "budget " + trimmed;
            default:
                return trimmed;
        }
    }

    private FollowUpQuestion buildQuestion(String fieldName, FieldState state) {
        String prefix = state == FieldState.CONFLICT
                ? "I noticed conflicting details. Could you clarify "
                : state == FieldState.AMBIGUOUS
                    ? "Could you be a bit more specific about "
                    : "To help match you with the right property, could you share ";

        switch (fieldName) {
            case "budget":
                return new FollowUpQuestion("budget", prefix + "your target budget (e.g., $350k, $600k, 1.2M)?");
            case "location":
                return new FollowUpQuestion("location", prefix + "your preferred area or neighborhood (e.g., Downtown, DHA, Suburbs)?");
            case "timeline":
                return new FollowUpQuestion("timeline", prefix + "when you plan to buy (e.g., immediately, within 3 months, next year)?");
            case "authority":
                return new FollowUpQuestion("authority", prefix + "whether you are the direct buyer / pre-approved, or buying for someone else?");
            case "requirement":
                return new FollowUpQuestion("requirement", prefix + "the property type and bedrooms you want (e.g., 3 bedroom apartment, 4 bed house)?");
            default:
                return new FollowUpQuestion(fieldName, prefix + fieldName + "?");
        }
    }
}
