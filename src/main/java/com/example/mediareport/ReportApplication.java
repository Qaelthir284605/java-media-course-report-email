package com.example.mediareport;

public final class ReportApplication {
    public static void main(String[] args) throws Exception {
        String to = System.getenv().getOrDefault("REPORT_TO", "learner@example.com");
        MediaAsset asset = new MediaAsset("lesson-video-17", "Physics through experiments", to);
        ProcessingJob job = new ProcessingJob("job-204", asset, true);
        MediaReportService.DeliveryResult result = new MediaReportService(InfraiEmailClient.fromEnvironment()).deliver(job);
        System.out.println("report=" + job.jobId() + " send=" + result.sent());
        System.out.println(result.detail());
    }
}
