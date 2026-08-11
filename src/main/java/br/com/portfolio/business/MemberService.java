package br.com.portfolio.business;

import br.com.portfolio.business.exception.NotFoundException;
import br.com.portfolio.business.exception.ValidationException;
import br.com.portfolio.domain.Member;
import br.com.portfolio.dto.MemberRequest;
import br.com.portfolio.dto.MemberResponse;
import br.com.portfolio.persistence.MemberGateway;
import java.util.ArrayList;
import java.util.List;
import javax.ejb.Stateless;
import javax.inject.Inject;

@Stateless
public class MemberService {
    @Inject
    private MemberGateway gateway;
    @Inject
    private ProjectMapper mapper;

    public MemberService() {
    }

    public MemberService(MemberGateway gateway, ProjectMapper mapper) {
        this.gateway = gateway;
        this.mapper = mapper;
    }

    public MemberResponse create(MemberRequest request) {
        if (request == null || blank(request.getName()) || blank(request.getAttribution())) {
            throw new ValidationException("INVALID_MEMBER", "Nome e atribuicao sao obrigatorios.");
        }
        if (request.getName().trim().length() > 120 || request.getAttribution().trim().length() > 80) {
            throw new ValidationException("INVALID_MEMBER", "Nome ou atribuicao excede o tamanho permitido.");
        }
        Member member = new Member(request.getName().trim(), request.getAttribution().trim());
        return mapper.toMemberResponse(gateway.save(member));
    }

    public MemberResponse findById(Long id) {
        Member member = id == null ? null : gateway.findById(id);
        if (member == null) {
            throw new NotFoundException("MEMBER_NOT_FOUND", "Membro nao encontrado.");
        }
        return mapper.toMemberResponse(member);
    }

    public List<MemberResponse> findAll() {
        List<MemberResponse> result = new ArrayList<MemberResponse>();
        for (Member member : gateway.findAll()) {
            result.add(mapper.toMemberResponse(member));
        }
        return result;
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
