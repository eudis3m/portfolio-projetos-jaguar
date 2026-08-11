package br.com.portfolio.persistence.jpa;

import br.com.portfolio.domain.Project;
import br.com.portfolio.domain.ProjectStatus;
import br.com.portfolio.dto.ProjectFilter;
import br.com.portfolio.persistence.ProjectRepository;
import java.util.ArrayList;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.JoinType;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

@Stateless
public class JpaProjectRepository implements ProjectRepository {
    @PersistenceContext(unitName = "portfolioPU")
    private EntityManager entityManager;

    public Project save(Project project) {
        if (project.getId() == null) {
            entityManager.persist(project);
            entityManager.flush();
            return project;
        }
        return entityManager.merge(project);
    }

    public Project findById(Long id) {
        TypedQuery<Project> query = entityManager.createQuery(
                "select distinct p from Project p "
                        + "left join fetch p.members left join fetch p.manager where p.id = :id", Project.class);
        query.setParameter("id", id);
        List<Project> result = query.getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    public List<Project> search(ProjectFilter filter) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Project> criteria = builder.createQuery(Project.class);
        Root<Project> root = criteria.from(Project.class);
        root.fetch("manager", JoinType.LEFT);
        root.fetch("members", JoinType.LEFT);
        List<Predicate> predicates = new ArrayList<Predicate>();
        if (filter != null) {
            if (filter.getName() != null && !filter.getName().trim().isEmpty()) {
                predicates.add(builder.like(builder.lower(root.<String>get("name")),
                        "%" + filter.getName().trim().toLowerCase() + "%"));
            }
            if (filter.getStatus() != null) {
                predicates.add(builder.equal(root.get("status"), filter.getStatus()));
            }
            if (filter.getManagerId() != null) {
                predicates.add(builder.equal(root.get("manager").get("id"), filter.getManagerId()));
            }
            if (filter.getStartFrom() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.<java.util.Date>get("startDate"), filter.getStartFrom()));
            }
            if (filter.getStartTo() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.<java.util.Date>get("startDate"), filter.getStartTo()));
            }
        }
        criteria.select(root).distinct(true);
        if (!predicates.isEmpty()) {
            criteria.where(predicates.toArray(new Predicate[predicates.size()]));
        }
        criteria.orderBy(builder.asc(root.get("name")), builder.asc(root.get("id")));
        return entityManager.createQuery(criteria).getResultList();
    }

    public List<Project> findAll() {
        return search(null);
    }

    public long countActiveProjectsForMember(Long memberId, Long excludedProjectId) {
        String jpql = "select count(distinct p.id) from Project p join p.members m "
                + "where m.id = :memberId and p.status not in (:closed, :cancelled)";
        if (excludedProjectId != null) {
            jpql += " and p.id <> :excludedProjectId";
        }
        TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class)
                .setParameter("memberId", memberId)
                .setParameter("closed", ProjectStatus.ENCERRADO)
                .setParameter("cancelled", ProjectStatus.CANCELADO);
        if (excludedProjectId != null) {
            query.setParameter("excludedProjectId", excludedProjectId);
        }
        return query.getSingleResult();
    }

    public void delete(Project project) {
        Project managed = entityManager.contains(project) ? project : entityManager.merge(project);
        entityManager.remove(managed);
    }
}

