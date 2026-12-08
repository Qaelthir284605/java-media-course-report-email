package com.example.mediareport;

public record ProcessingJob(String jobId, MediaAsset asset, boolean completed) {}
