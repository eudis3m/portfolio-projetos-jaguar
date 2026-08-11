package br.com.portfolio.dto;

public class MemberResponse {
    private Long id;
    private String name;
    private String attribution;

    public MemberResponse() {
    }

    public MemberResponse(Long id, String name, String attribution) {
        this.id = id;
        this.name = name;
        this.attribution = attribution;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAttribution() { return attribution; }
    public void setAttribution(String attribution) { this.attribution = attribution; }
}

