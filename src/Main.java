import model.LeadOutput;
import system.LeadQualificationSystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        LeadQualificationSystem system = new LeadQualificationSystem();

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runDemo(system);
            return;
        }

        Scanner scanner = new Scanner(System.in);
        List<LeadOutput> qualifiedLeads = new ArrayList<>();

        System.out.println("============================================================");
        System.out.println("     AI REAL ESTATE LEAD QUALIFICATION EXPERT SYSTEM");
        System.out.println("============================================================");
        System.out.println("Enter customer inquiries to qualify multiple leads.");
        System.out.println("Type 'demo' to run sample leads, or 'done' to finish & view summary.\n");

        while (true) {
            System.out.print("Enter customer inquiry (or 'demo' / 'done'): ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("done") || input.equalsIgnoreCase("exit")) {
                break;
            }
            if (input.equalsIgnoreCase("demo")) {
                runDemo(system);
                continue;
            }
            if (input.isEmpty()) {
                continue;
            }

            LeadOutput output = system.processCustomerMessage(input);
            System.out.println("\n" + output.generateFormattedReport());

            // Interactive follow-up loop for missing/ambiguous fields
            while (output.getFollowUpQuestion() != null) {
                System.out.print("Answer follow-up (or press Enter to skip): ");
                String ans = scanner.nextLine().trim();
                if (ans.isEmpty() || ans.equalsIgnoreCase("skip")) {
                    break;
                }
                output = system.processFollowUpAnswer(
                        output.getLeadInformation(),
                        output.getFollowUpQuestion().getTargetField(),
                        ans
                );
                System.out.println("\n" + output.generateFormattedReport());
            }

            qualifiedLeads.add(output);
        }

        if (!qualifiedLeads.isEmpty()) {
            printBatchSummary(qualifiedLeads);
        }
        scanner.close();
    }

    private static void runDemo(LeadQualificationSystem system) {
        String[] sampleInquiries = {
                // Lead 1: Strong HOT lead
                "Hi, I am pre-approved and want to buy a 3 bedroom apartment in Downtown with a budget of $550k immediately.",
                // Lead 2: WARM lead (comparing, missing timeline & authority)
                "Looking for a 2 bed house in Suburbs around $320k.",
                // Lead 3: COLD lead (just browsing, vague)
                "Just looking for a place someday, flexible budget, not sure where.",
                // Lead 4: CONFLICT / AMBIGUOUS lead followed by clarification
                "I want a villa in DHA immediately, or maybe next year, budget $400k vs $700k."
        };

        List<LeadOutput> results = new ArrayList<>();
        for (int i = 0; i < sampleInquiries.length; i++) {
            System.out.println("\n>>> SAMPLE INQUIRY #" + (i + 1) + ": \"" + sampleInquiries[i] + "\"");
            LeadOutput out = system.processCustomerMessage(sampleInquiries[i]);
            System.out.println(out.generateFormattedReport());

            // Demonstrate follow-up resolution on Lead 4
            if (i == 3 && out.getFollowUpQuestion() != null) {
                System.out.println(">>> Simulating Customer Follow-Up Answer for [budget]: \"$650k\"");
                out = system.processFollowUpAnswer(out.getLeadInformation(), "budget", "$650k");
                System.out.println(">>> Simulating Customer Follow-Up Answer for [timeline]: \"within 1 month\"");
                out = system.processFollowUpAnswer(out.getLeadInformation(), "timeline", "within 1 month");
                System.out.println(out.generateFormattedReport());
            }
            results.add(out);
        }

        printBatchSummary(results);
    }

    private static void printBatchSummary(List<LeadOutput> leads) {
        System.out.println("\n============================================================");
        System.out.println("                 BATCH QUALIFICATION SUMMARY");
        System.out.println("============================================================");
        System.out.printf("%-10s | %-6s | %-5s | %-10s | %s%n", "Lead ID", "Class", "Score", "Intent", "Next Action");
        System.out.println("-----------+--------+-------+------------+--------------------------------");
        for (LeadOutput lo : leads) {
            String action = lo.getRecommendedNextAction();
            if (action.length() > 42) {
                action = action.substring(0, 39) + "...";
            }
            System.out.printf("%-10s | %-6s | %3d   | %-10s | %s%n",
                    lo.getLeadInformation().getLeadId(),
                    lo.getClassificationLabel(),
                    lo.getScoreResult().getTotalScore(),
                    lo.getIntentResult().getIntent(),
                    action);
        }
        System.out.println("============================================================\n");
    }
}
