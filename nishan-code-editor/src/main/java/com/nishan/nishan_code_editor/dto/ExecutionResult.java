package com.nishan.nishan_code_editor.dto;

public class ExecutionResult {
    private Long submissionId;
    private String status;
    private String stdout;
    private String stderr;
    private String compileOutput;
    private Double executionTimeMs;
    private Integer memoryUsedKb;
    private Integer passedTestCases;
    private Integer totalTestCases;

    public Long getSubmissionId() { 
        return submissionId; 
    }
    public void setSubmissionId(Long submissionId) {
         this.submissionId = submissionId; 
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

    public String getCompileOutput() { 
        return compileOutput; 
    }
    public void setCompileOutput(String compileOutput) { 
        this.compileOutput = compileOutput; 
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

    public Integer getPassedTestCases() { 
        return passedTestCases; 
    }
    public void setPassedTestCases(Integer passedTestCases) {
         this.passedTestCases = passedTestCases; 
        }


    public Integer getTotalTestCases() {
         return totalTestCases; 
        }
    public void setTotalTestCases(Integer totalTestCases) {
         this.totalTestCases = totalTestCases; 
        }
}