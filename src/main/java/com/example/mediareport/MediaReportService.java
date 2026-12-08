package com.example.mediareport;

import java.io.IOException;

public final class MediaReportService {
    private final InfraiEmailClient email;

    public MediaReportService(InfraiEmailClient email) { this.email = email; }

    public DeliveryResult deliver(ProcessingJob job) throws IOException, InterruptedException {
        if (!job.completed()) return new DeliveryResult(false, "job is not complete");
        PdfReport report = PdfReport.from(job);
        String reply = email.send(job.asset().learnerEmail(), "Completed course media report",
                report.text(), report.reportId());
        return new DeliveryResult(true, reply);
    }

    public record DeliveryResult(boolean sent, String detail) {}
}
