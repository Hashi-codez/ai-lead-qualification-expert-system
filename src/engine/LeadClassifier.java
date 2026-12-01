package engine;

import model.ClassificationLabel;
import model.ClassificationResult;
import model.IntentResult;
import model.IntentType;
import model.ScoreResult;

public class LeadClassifier {
    public ClassificationResult classify(ScoreResult sr, IntentResult ir) {
        int score = sr.getTotalScore();
        IntentType intent = ir.getIntent();

        if ((score >= 70 && intent == IntentType.READY) || (score >= 80 && intent != IntentType.BROWSING)) {
            return new ClassificationResult(
                    ClassificationLabel.HOT,
                    score,
                    intent,
                    "High qualification score (" + score + "/100) with " + intent + " buying intent."
            );
        }

        if (score >= 45 || (intent == IntentType.COMPARING && score >= 35)) {
            return new ClassificationResult(
                    ClassificationLabel.WARM,
                    score,
                    intent,
                    "Moderate qualification score (" + score + "/100) and " + intent + " intent; needs nurturing or clarification."
            );
        }

        return new ClassificationResult(
                ClassificationLabel.COLD,
                score,
                intent,
                "Low qualification score (" + score + "/100) with " + intent + " intent; early-stage or incomplete inquiry."
        );
    }
}
