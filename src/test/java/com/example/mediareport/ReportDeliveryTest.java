package com.example.mediareport;

import java.net.http.HttpClient;

public final class ReportDeliveryTest {
    public static void main(String[] args) throws Exception {
        InfraiEmailClient client = new InfraiEmailClient(HttpClient.newHttpClient(), "test-key");
        MediaAsset asset = new MediaAsset("asset-1", "Algebra", "student@example.com");
        MediaReportService service = new MediaReportService(client);
        MediaReportService.DeliveryResult result = service.deliver(new ProcessingJob("job-1", asset, false));
        if (result.sent()) throw new AssertionError("incomplete jobs must not send");
        if (!result.detail().contains("not complete")) throw new AssertionError("decision was not explained");
        System.out.println("business decision test passed");
    }
}
