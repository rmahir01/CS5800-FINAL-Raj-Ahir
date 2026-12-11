//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package console.command;

import console.service.EvidenceApiClient;

public class ViewAllEvidenceCommand implements Command {

    private final EvidenceApiClient evidenceApiClient;

    public ViewAllEvidenceCommand(EvidenceApiClient evidenceApiClient) {
        this.evidenceApiClient = evidenceApiClient;
    }

    @Override
    public void execute() {

        try {
            var response = evidenceApiClient.getAllEvidence();

            System.out.println("\nRegistered Evidence:");
            System.out.println(response.toPrettyString());

        } catch (Exception e) {
            System.out.println("Could not retrieve evidence: " + e.getMessage());
        }
    }
}