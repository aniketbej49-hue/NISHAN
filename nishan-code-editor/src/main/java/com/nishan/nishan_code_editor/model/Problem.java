package com.nishan.nishan_code_editor.model;

public class Problem {
    private long id;
    private String title;
    private String statement;
    private String difficulty;
    private String sampleInput;
    private String sampleOutput;
    private int timeLimitMs;
    private int memoryLimitKb;

    public Problem() {

    }

    public long getId() { 
        return id; 

    }
    public void setId(long id) { 
        this.id = id; 
    }

    public String getTitle() { 
        return title; 
    }
    public void setTitle(String title) {
         this.title = title; 
        }

    public String getStatement() {
         return statement; 
        }
    public void setStatement(String statement) {
         this.statement = statement; 
        }

    public String getDifficulty() {
         return difficulty; 
        }
    public void setDifficulty(String difficulty) { 
        this.difficulty = difficulty; 
    }

    public String getSampleInput() {
         return sampleInput; 
        }
    public void setSampleInput(String sampleInput) { 
        this.sampleInput = sampleInput; 
    }

    public String getSampleOutput() {
         return sampleOutput; 
        }
    public void setSampleOutput(String sampleOutput) {
         this.sampleOutput = sampleOutput; 
        }

    public int getTimeLimitMs() {
         return timeLimitMs; 
        }
    public void setTimeLimitMs(int timeLimitMs) {
         this.timeLimitMs = timeLimitMs; 
        }

    public int getMemoryLimitKb() {
         return memoryLimitKb; 
        }
    public void setMemoryLimitKb(int memoryLimitKb) {
         this.memoryLimitKb = memoryLimitKb;
        
    }
}