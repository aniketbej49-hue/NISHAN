package com.nishan.nishan_code_editor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CodeRunRequest {

    @NotNull(message = "languageId is required")
    private Integer languageId;

    private Long problemId; 

    @NotBlank(message = "sourceCode must not be blank")
    private String sourceCode;

    private String stdin;

    private String title;

    public Integer getLanguageId() { 
        return languageId; 
    }
    public void setLanguageId(Integer languageId) {
         this.languageId = languageId; 
        }

    public Long getProblemId() {
         return problemId; 
        }
    public void setProblemId(Long problemId) {
         this.problemId = problemId; 
        }

    public String getSourceCode() {
         return sourceCode; 
        }
    public void setSourceCode(String sourceCode) { 
        this.sourceCode = sourceCode; 
    }


    public String getStdin() {
         return stdin; 
        }
    public void setStdin(String stdin) {
         this.stdin = stdin; 
        }

    public String getTitle() {
         return title; 
        }
  public void setTitle(String title) {
     this.title = title; 
    }
}