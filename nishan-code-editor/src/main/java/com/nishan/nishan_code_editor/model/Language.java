package com.nishan.nishan_code_editor.model;

public class Language {
    private int id;
    private String name;
    private int judge0Id;
    private String boilerplateCode;

    public Language() {

    }

    public Language(int id, String name, int judge0Id, String boilerplateCode) {
        this.id = id;
        this.name = name;
        this.judge0Id = judge0Id;
        this.boilerplateCode = boilerplateCode;
    }

    public int getId() { 
        return id; 
    }
    public void setId(int id) { 
        this.id = id; 
    }

    public String getName() { 
        return name; 
    }
    public void setName(String name) {
         this.name = name; 
        }

    public int getJudge0Id() { 
        return judge0Id;
     }
    public void setJudge0Id(int judge0Id) {
         this.judge0Id = judge0Id; 
        }

    public String getBoilerplateCode() {
         return boilerplateCode; 
        }
    public void setBoilerplateCode(String boilerplateCode) { 
        this.boilerplateCode = boilerplateCode; 
    }
}