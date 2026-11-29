package com.nishan.nishan_code_editor.model;

public class TestCase {
    private long id;
    private long problemId;
    private String inputData;
    private String expectedOutput;
    private boolean hidden;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getProblemId() { return problemId; }
    public void setProblemId(long problemId) { this.problemId = problemId; }

    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }

    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }

    public boolean isHidden() { return hidden; }
    public void setHidden(boolean hidden) { this.hidden = hidden; }
}