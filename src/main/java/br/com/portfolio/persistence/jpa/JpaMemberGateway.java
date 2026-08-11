package br.com.portfolio.persistence.jpa;

import br.com.portfolio.domain.Member;
import br.com.portfolio.persistence.MemberGateway;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;

@Stateless
public class JpaMemberGateway implements MemberGateway {
    @PersistenceContext(unitName = "portfolioPU")
    private EntityManager entityManager;

    public Member save(Member member) {
        if (member.getId() == null) {
            entityManager.persist(member);
            entityManager.flush();
            return member;
        }
        return entityManager.merge(member);
    }

    public Member findById(Long id) {
        return entityManager.find(Member.class, id);
    }

    public Member findByIdForUpdate(Long id) {
        return entityManager.find(Member.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<Member> findAll() {
        return entityManager.createQuery("select m from Member m order by m.name", Member.class).getResultList();
    }
}
