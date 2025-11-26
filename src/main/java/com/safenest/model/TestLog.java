package com.safenest.model;

import java.sql.Timestamp;

public class TestLog {
    private int testId;
    private int deviceId;
    private String testType;
    private String testResult;
    private String details;
    private int testedBy;
    private Timestamp testedAt;

    public TestLog() {
    }

    public TestLog(int testId, int deviceId, String testType, String testResult,
            String details, int testedBy, Timestamp testedAt) {
        this.testId = testId;
        this.deviceId = deviceId;
        this.testType = testType;
        this.testResult = testResult;
        this.details = details;
        this.testedBy = testedBy;
        this.testedAt = testedAt;
    }

    // Getters and Setters
    public int getTestId() {
        return testId;
    }

    public void setTestId(int testId) {
        this.testId = testId;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(int deviceId) {
        this.deviceId = deviceId;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getTestResult() {
        return testResult;
    }

    public void setTestResult(String testResult) {
        this.testResult = testResult;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public int getTestedBy() {
        return testedBy;
    }

    public void setTestedBy(int testedBy) {
        this.testedBy = testedBy;
    }

    public Timestamp getTestedAt() {
        return testedAt;
    }

    public void setTestedAt(Timestamp testedAt) {
        this.testedAt = testedAt;
    }
}
