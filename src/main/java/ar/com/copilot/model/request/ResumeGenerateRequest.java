package ar.com.copilot.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ResumeGenerateRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    private String email;

    private String phone;

    private String linkedin;

    private String github;

    @NotEmpty
    private List<String> skills;

    @NotEmpty
    private List<Experience> experiences;

    private List<Project> projects;

    private List<Education> education;

    private String targetRole;

    private String experienceLevel;

    private String sessionId;

    @Data
    public static class Experience {
        private String company;
        private String role;
        private String duration;
        private List<String> responsibilities;
    }

    @Data
    public static class Project {
        private String name;
        private String description;
        private List<String> technologies;
    }

    @Data
    public static class Education {
        private String institution;
        private String degree;
        private String year;
    }
}