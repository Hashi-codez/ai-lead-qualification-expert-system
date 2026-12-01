package system;

import engine.IntentEngine;
import engine.LeadClassifier;
import engine.ScoringEngine;
import model.ClassificationResult;
import model.FollowUpQuestion;
import model.IntentResult;
import model.Lead;
import model.LeadOutput;
import model.ScoreResult;
import model.ValidationResult;
import pipeline.DataNormalizer;
import pipeline.LeadExtractor;
import pipeline.Validator;

public class LeadQualificationSystem {
    private final LeadExtractor extractor;
    private final DataNormalizer normalizer;
    private final Validator validator;
    private final ScoringEngine scoringEngine;
    private final IntentEngine intentEngine;
    private final LeadClassifier classifier;
    private final FollowUpManager followUpManager;
    private final LeadOutputGenerator outputGenerator;

    public LeadQualificationSystem() {
        this.extractor = new LeadExtractor();
        this.normalizer = new DataNormalizer();
        this.validator = new Validator();
        this.scoringEngine = new ScoringEngine();
        this.intentEngine = new IntentEngine();
        this.classifier = new LeadClassifier();
        this.followUpManager = new FollowUpManager(2, extractor, normalizer);
        this.outputGenerator = new LeadOutputGenerator();
    }

    public LeadOutput processCustomerMessage(String rawMessage) {
        Lead lead = extractor.extractFields(rawMessage);
        normalizer.normalizeLead(lead);
        return evaluateLead(lead);
    }

    public LeadOutput processFollowUpAnswer(Lead lead, String field, String answer) {
        followUpManager.processAnswer(lead, field, answer);
        normalizer.normalizeLead(lead);
        return evaluateLead(lead);
    }

    private LeadOutput evaluateLead(Lead lead) {
        ValidationResult vr = validator.validate(lead);
        ScoreResult sr = scoringEngine.calculateScore(lead);
        IntentResult ir = intentEngine.determineIntent(lead);
        ClassificationResult cr = classifier.classify(sr, ir);
        FollowUpQuestion nextQ = followUpManager.generateNextQuestion(lead, vr);
        return outputGenerator.generateOutput(lead, sr, ir, cr, vr, nextQ);
    }
}
