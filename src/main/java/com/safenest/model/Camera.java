package com.safenest.model;

public class Camera extends Device {
    private int cameraId;
    private String resolution;
    private String recordingMode;

    public Camera() {
        super();
    }

    public int getCameraId() { return cameraId; }
    public void setCameraId(int cameraId) { this.cameraId = cameraId; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public String getRecordingMode() { return recordingMode; }
    public void setRecordingMode(String recordingMode) { this.recordingMode = recordingMode; }
}