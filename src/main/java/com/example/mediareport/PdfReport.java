package com.example.mediareport;

public record PdfReport(String reportId, String text, byte[] pdfBytes) {
    public static PdfReport from(ProcessingJob job) {
        String text = "Course report: " + job.asset().courseTitle() + "\n"
                + "Learner media asset: " + job.asset().assetId() + "\n"
                + "Processing job: " + job.jobId() + "\n"
                + "Status: completed\n";
        byte[] bytes = ("%PDF-1.4\n% " + text).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return new PdfReport("report-" + job.jobId(), text, bytes);
    }
}
