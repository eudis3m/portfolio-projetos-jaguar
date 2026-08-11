package br.com.portfolio.dto;

import java.util.List;

public class TeamUpdateRequest {
    private List<Long> memberIds;

    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds; }
}

