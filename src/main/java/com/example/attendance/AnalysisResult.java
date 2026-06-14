package com.example.attendance;

public class AnalysisResult {
    private String name;
    private int totalRecords;
    private int absentCount;
    private double absentRate;
    private String riskLevel;
    private String aiAdvice;

    public AnalysisResult(String name, int totalRecords, int absentCount, double absentRate, String riskLevel) {
        this.name = name;
        this.totalRecords = totalRecords;
        this.absentCount = absentCount;
        this.absentRate = absentRate;
        this.riskLevel = riskLevel;
    }

    public String getName() { return name; }
    public int getTotalRecords() { return totalRecords; }
    public int getAbsentCount() { return absentCount; }
    public double getAbsentRate() { return absentRate; }
    public String getRiskLevel() { return riskLevel; }

    public String getAiAdvice() { return aiAdvice; }
    public void setAiAdvice(String aiAdvice) { this.aiAdvice = aiAdvice; }
}