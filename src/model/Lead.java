package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Lead {
    private final String leadId;
    private final Map<String, LeadField> fields;

    public Lead(String leadId) {
        this.leadId = leadId;
        this.fields = new LinkedHashMap<>();
    }

    public String getLeadId() {
        return leadId;
    }

    public LeadField getField(String name) {
        return fields.get(name);
    }

    public void setField(String name, LeadField field) {
        fields.put(name, field);
    }

    public Map<String, LeadField> getAllFields() {
        return Collections.unmodifiableMap(fields);
    }
}
