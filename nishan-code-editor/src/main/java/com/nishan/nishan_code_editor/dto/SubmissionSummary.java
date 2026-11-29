package com.nishan.nishan_code_editor.dto;

import java.sql.Timestamp;

public class SubmissionSummary {
    private long id;
    private Long problemId;
    private String problemTitle; 
    private String mode;         
    private String languageName;
    private String sourceCode;
    private String customInput;
    private String status;
    private String stdout;
    private String stderr;
    private Double executionTimeMs;
    private Integer memoryUsedKb;
    private Timestamp submittedAt;

    public long getId() {
         return id; 
        }
    public void setId(long id) {
         this.id = id; 
        }

    public Long getProblemId() {
         return problemId; 
        }
    public void setProblemId(Long problemId) {
         this.problemId = problemId; 
        }

    public String getProblemTitle() {
         return problemTitle; 
        }
    public void setProblemTitle(String problemTitle) {
         this.problemTitle = problemTitle; 
        }

    public String getMode() {
         return mode; 
        }
    public void setMode(String mode) {
         this.mode = mode; 
        }

    public String getLanguageName() {
         return languageName; 
        }
    public void setLanguageName(String languageName) {
         this.languageName = languageName; 
        }

    public String getSourceCode() {
         return sourceCode; 
        }
    public void setSourceCode(String sourceCode) {
         this.sourceCode = sourceCode; 
        }

    public String getCustomInput() {
         return customInput; 
        }
    public void setCustomInput(String customInput) {
         this.customInput = customInput; 
        }

    public String getStatus() { 
        return status; 

    }
    public void setStatus(String status) { 
        this.status = status; 

    }

    public String getStdout() { 
        return stdout; 
    }
    public void setStdout(String stdout) {
         this.stdout = stdout; 
        }

    public String getStderr() {
         return stderr; 
        }
    public void setStderr(String stderr) {
         this.stderr = stderr; 
        }

    public Double getExecutionTimeMs() {
         return executionTimeMs; 
        }
    public void setExecutionTimeMs(Double executionTimeMs) {
         this.executionTimeMs = executionTimeMs; 
        }

    public Integer getMemoryUsedKb() {
         return memoryUsedKb; 
        }
    public void setMemoryUsedKb(Integer memoryUsedKb) {
         this.memoryUsedKb = memoryUsedKb; 
        }

    public Timestamp getSubmittedAt() {
         return submittedAt; 
        }
    public void setSubmittedAt(Timestamp submittedAt) {
         this.submittedAt = submittedAt; 
        }
}