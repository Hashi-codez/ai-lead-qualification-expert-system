package pipeline;

import model.FieldState;
import model.Lead;
import model.LeadField;
import model.ValidationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Validator {
    public ValidationResult validate(Lead lead) {
        List<String> known = new ArrayList<>();
        List<String> ambiguous = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        List<String> clarificationRequired = new ArrayList<>();

        for (Map.Entry<String, LeadField> entry : lead.getAllFields().entrySet()) {
            String name = entry.getKey();
            LeadField field = entry.getValue();
            if (field == null || field.getState() == FieldState.UNKNOWN) {
                unknown.add(name);
                clarificationRequired.add(name);
            } else if (field.getState() == FieldState.AMBIGUOUS || field.getState() == FieldState.CONFLICT) {
                ambiguous.add(name);
                clarificationRequired.add(name);
            } else {
                known.add(name);
            }
        }

        return new ValidationResult(known, ambiguous, unknown, clarificationRequired);
    }
}
