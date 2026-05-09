package ar.com.copilot.model.request;

import lombok.Data;

@Data
public class ResumeAnalyzeRequest {

    private String jobDescription;
    private String targetRole;
}