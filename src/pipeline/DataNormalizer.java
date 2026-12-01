package pipeline;

import model.FieldState;
import model.Lead;
import model.LeadField;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataNormalizer {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*(k|m|million|thousand|lakh|lakhs|crore|crores)?", Pattern.CASE_INSENSITIVE);

    public Lead normalizeLead(Lead lead) {
        normalizeBudget(lead.getField("budget"));
        normalizeLocation(lead.getField("location"));
        normalizeTimeline(lead.getField("timeline"));
        normalizeAuthority(lead.getField("authority"));
        normalizeRequirement(lead.getField("requirement"));
        return lead;
    }

    private void normalizeBudget(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) {
            return;
        }
        String raw = field.getOriginalValue();
        if (raw == null) return;
        Matcher m = NUMBER_PATTERN.matcher(raw.replace(",", ""));
        if (m.find()) {
            double amount = Double.parseDouble(m.group(1));
            String unit = m.group(2) == null ? "" : m.group(2).toLowerCase(Locale.ROOT);
            switch (unit) {
                case "k":
                case "thousand":
                    amount *= 1_000;
                    break;
                case "m":
                case "million":
                    amount *= 1_000_000;
                    break;
                case "lakh":
                case "lakhs":
                    amount *= 100_000;
                    break;
                case "crore":
                case "crores":
                    amount *= 10_000_000;
                    break;
                default:
                    if (amount < 1000) {
                        amount *= 1_000;
                    }
                    break;
            }
            if (amount >= 500_000) {
                field.setNormalizedValue("HIGH ($" + Math.round(amount / 1000.0) + "k)");
            } else if (amount >= 200_000) {
                field.setNormalizedValue("MEDIUM ($" + Math.round(amount / 1000.0) + "k)");
            } else {
                field.setNormalizedValue("LOW ($" + Math.round(amount / 1000.0) + "k)");
            }
        }
    }

    private void normalizeLocation(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN) return;
        if (field.getNormalizedValue() != null) {
            String trimmed = field.getNormalizedValue().trim();
            if (!trimmed.isEmpty()) {
                field.setNormalizedValue(Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1));
            }
        }
    }

    private void normalizeTimeline(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) return;
        String val = field.getNormalizedValue();
        if ("immediate".equals(val)) {
            field.setNormalizedValue("IMMEDIATE (0-30 days)");
        } else if ("1-3 months".equals(val)) {
            field.setNormalizedValue("SHORT_TERM (1-3 months)");
        } else if ("6+ months".equals(val)) {
            field.setNormalizedValue("LONG_TERM (6+ months)");
        }
    }

    private void normalizeAuthority(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN || field.getState() == FieldState.CONFLICT) return;
        String val = field.getNormalizedValue();
        if ("decision_maker_verified".equals(val)) {
            field.setNormalizedValue("VERIFIED_DECISION_MAKER");
        } else if ("decision_maker".equals(val)) {
            field.setNormalizedValue("DECISION_MAKER");
        } else if ("needs_approval".equals(val)) {
            field.setNormalizedValue("THIRD_PARTY / NEEDS_APPROVAL");
        }
    }

    private void normalizeRequirement(LeadField field) {
        if (field == null || field.getState() == FieldState.UNKNOWN) return;
        if (field.getNormalizedValue() != null) {
            field.setNormalizedValue(field.getNormalizedValue().toUpperCase(Locale.ROOT));
        }
    }
}
