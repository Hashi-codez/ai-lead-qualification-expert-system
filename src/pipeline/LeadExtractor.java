package pipeline;

import model.FieldState;
import model.Lead;
import model.LeadField;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeadExtractor {
    private static final AtomicInteger ID_COUNTER = new AtomicInteger(1001);

    private static final Pattern BUDGET_PATTERN = Pattern.compile(
            "(?i)(\\$\\s*\\d+(?:[.,]\\d+)?\\s*(?:k|m|million|thousand)?|\\b\\d+(?:[.,]\\d+)?\\s*(?:k|m|million|thousand|lakh|lakhs|crore|crores)\\b|\\bbudget\\s*(?:is|of|around|about)?\\s*\\$?\\d+(?:[.,]\\d+)?\\s*(?:k|m)?)"
    );

    private static final Pattern LOCATION_PATTERN = Pattern.compile(
            "(?i)\\b(?:in|at|near|around)\\s+([A-Za-z][A-Za-z0-9\\s-]{1,28}?)(?=(?:\\.|,|;|\\band\\b|\\bwith\\b|\\bfor\\b|\\bbudget\\b|\\bwithin\\b|\\bnext\\b|\\bthis\\b|\\bimmediately\\b|\\basap\\b|$))"
    );

    private static final Pattern PROPERTY_PATTERN = Pattern.compile(
            "(?i)(?:(\\d+)\\s*(?:bed(?:room)?s?|bhk|br)\\s+)?(apartment|house|villa|condo|flat|townhouse|penthouse|studio|home|duplex|place|property)"
    );

    public Lead extractFields(String rawMessage) {
        String leadId = "LEAD-" + ID_COUNTER.getAndIncrement();
        Lead lead = new Lead(leadId);
        String msg = rawMessage == null ? "" : rawMessage.trim();
        String lower = msg.toLowerCase();

        lead.setField("budget", extractBudget(msg, lower));
        lead.setField("location", extractLocation(msg, lower));
        lead.setField("timeline", extractTimeline(lower));
        lead.setField("authority", extractAuthority(lower));
        lead.setField("requirement", extractRequirement(msg, lower));

        return lead;
    }

    private LeadField extractBudget(String msg, String lower) {
        Matcher m = BUDGET_PATTERN.matcher(msg);
        List<String> matches = new ArrayList<>();
        while (m.find()) {
            matches.add(m.group().trim());
        }
        if (matches.size() >= 2 && !matches.get(0).equalsIgnoreCase(matches.get(1))) {
            return new LeadField(String.join(" vs ", matches), null, FieldState.CONFLICT);
        }
        if (matches.size() == 1) {
            String val = matches.get(0);
            if (lower.contains("around") || lower.contains("approx") || lower.contains("maybe")) {
                return new LeadField(val, val, FieldState.AMBIGUOUS);
            }
            return new LeadField(val, val, FieldState.KNOWN);
        }
        if (lower.contains("flexible budget") || lower.contains("affordable") || lower.contains("cheap")
                || lower.contains("reasonable price") || lower.contains("not decided on budget")) {
            return new LeadField("vague budget", "vague", FieldState.AMBIGUOUS);
        }
        return new LeadField(null, null, FieldState.UNKNOWN);
    }

    private LeadField extractLocation(String msg, String lower) {
        if (lower.contains("anywhere") || lower.contains("not sure where") || lower.contains("any area")) {
            return new LeadField("anywhere", "anywhere", FieldState.AMBIGUOUS);
        }
        Matcher m = LOCATION_PATTERN.matcher(msg);
        List<String> locs = new ArrayList<>();
        while (m.find()) {
            String candidate = m.group(1).trim();
            if (!candidate.matches("(?i)(a|an|the|my|this|next|\\d+.*|months?|weeks?|years?)")) {
                locs.add(candidate);
            }
        }
        if (!locs.isEmpty()) {
            String joined = locs.get(0);
            return new LeadField(joined, joined, FieldState.KNOWN);
        }
        String[] knownAreas = {"downtown", "suburbs", "city center", "midtown", "uptown", "waterfront", "dha", "bahria", "gulberg"};
        for (String area : knownAreas) {
            if (lower.contains(area)) {
                return new LeadField(area, area, FieldState.KNOWN);
            }
        }
        return new LeadField(null, null, FieldState.UNKNOWN);
    }

    private LeadField extractTimeline(String lower) {
        boolean urgent = lower.contains("immediately") || lower.contains("asap")
                || lower.contains("this week") || lower.contains("this month") || lower.contains("urgent");
        boolean nearTerm = lower.contains("next month") || lower.contains("within 1 month")
                || lower.contains("within 2 months") || lower.contains("within 3 months")
                || lower.contains("1-3 months") || lower.contains("soon");
        boolean longTerm = lower.contains("next year") || lower.contains("6 months")
                || lower.contains("just looking") || lower.contains("just browsing")
                || lower.contains("no rush") || lower.contains("someday");

        if (urgent && longTerm) {
            return new LeadField("urgent vs long-term", null, FieldState.CONFLICT);
        }
        if (urgent) {
            return new LeadField("immediate", "immediate", FieldState.KNOWN);
        }
        if (nearTerm) {
            return new LeadField("1-3 months", "1-3 months", FieldState.KNOWN);
        }
        if (longTerm) {
            if (lower.contains("just looking") || lower.contains("just browsing") || lower.contains("no rush")) {
                return new LeadField("browsing / no rush", "6+ months", FieldState.AMBIGUOUS);
            }
            return new LeadField("6+ months", "6+ months", FieldState.KNOWN);
        }
        return new LeadField(null, null, FieldState.UNKNOWN);
    }

    private LeadField extractAuthority(String lower) {
        boolean thirdParty = lower.contains("for a friend") || lower.contains("for my friend")
                || lower.contains("for my boss") || lower.contains("asking for someone")
                || lower.contains("need approval");
        boolean directBuyer = lower.contains("pre-approved") || lower.contains("preapproved")
                || lower.contains("cash buyer") || lower.contains("i am buying")
                || lower.contains("for myself") || lower.contains("my family")
                || lower.contains("spouse") || lower.contains("ready to buy")
                || lower.contains("i want to buy") || lower.contains("looking to buy");

        if (thirdParty && directBuyer) {
            return new LeadField("buyer vs third-party", null, FieldState.CONFLICT);
        }
        if (thirdParty) {
            return new LeadField("third-party / needs approval", "needs_approval", FieldState.AMBIGUOUS);
        }
        if (directBuyer) {
            if (lower.contains("pre-approved") || lower.contains("preapproved") || lower.contains("cash buyer")) {
                return new LeadField("pre-approved / cash buyer", "decision_maker_verified", FieldState.KNOWN);
            }
            return new LeadField("direct buyer", "decision_maker", FieldState.KNOWN);
        }
        return new LeadField(null, null, FieldState.UNKNOWN);
    }

    private LeadField extractRequirement(String msg, String lower) {
        Matcher m = PROPERTY_PATTERN.matcher(msg);
        if (m.find()) {
            String beds = m.group(1);
            String type = m.group(2).toLowerCase();
            if ((type.equals("place") || type.equals("property")) && beds == null) {
                return new LeadField(m.group().trim(), type, FieldState.AMBIGUOUS);
            }
            String val = (beds != null ? beds + "-bed " : "") + type;
            return new LeadField(m.group().trim(), val, FieldState.KNOWN);
        }
        if (lower.contains("buy a place") || lower.contains("something nice")) {
            return new LeadField("place", "unspecified_place", FieldState.AMBIGUOUS);
        }
        return new LeadField(null, null, FieldState.UNKNOWN);
    }
}
