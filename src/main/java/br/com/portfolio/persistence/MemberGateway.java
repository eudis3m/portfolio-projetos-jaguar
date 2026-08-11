package br.com.portfolio.persistence;

import br.com.portfolio.domain.Member;
import java.util.List;

public interface MemberGateway {
    Member save(Member member);
    Member findById(Long id);
    Member findByIdForUpdate(Long id);
    List<Member> findAll();
}
