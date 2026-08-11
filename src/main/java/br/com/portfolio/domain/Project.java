package br.com.portfolio.domain;

import br.com.portfolio.business.exception.ConflictException;
import br.com.portfolio.business.exception.ValidationException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

@Entity
@Table(name = "project")
public class Project implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String name;

    @Temporal(TemporalType.DATE)
    @Column(name = "start_date", nullable = false)
    private Date startDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "planned_end_date", nullable = false)
    private Date plannedEndDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "actual_end_date")
    private Date actualEndDate;

    @Column(name = "total_budget", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalBudget;

    @Column(nullable = false, length = 4000)
    private String description;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private Member manager;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectStatus status;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "project_member",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "member_id"))
    private Set<Member> members = new LinkedHashSet<Member>();

    @Version
    private Long version;

    protected Project() {
    }

    public Project(String name, Date startDate, Date plannedEndDate, Date actualEndDate,
                   BigDecimal totalBudget, String description, Member manager, Set<Member> members) {
        this.status = ProjectStatus.EM_ANALISE;
        updateDetails(name, startDate, plannedEndDate, actualEndDate, totalBudget, description, manager);
        replaceMembers(members);
    }

    public void updateDetails(String name, Date startDate, Date plannedEndDate, Date actualEndDate,
                              BigDecimal totalBudget, String description, Member manager) {
        this.name = name;
        this.startDate = copy(startDate);
        this.plannedEndDate = copy(plannedEndDate);
        this.actualEndDate = copy(actualEndDate);
        this.totalBudget = totalBudget;
        this.description = description;
        this.manager = manager;
    }

    public void replaceMembers(Set<Member> newMembers) {
        if (newMembers == null || newMembers.size() < 1 || newMembers.size() > 10) {
            throw new ValidationException("TEAM_SIZE", "O projeto deve ter entre 1 e 10 membros.");
        }
        this.members.clear();
        this.members.addAll(newMembers);
    }

    public void transitionTo(ProjectStatus target, Date transitionDate) {
        if (!status.canTransitionTo(target)) {
            throw new ConflictException("INVALID_STATUS_TRANSITION",
                    "Transicao invalida de " + status + " para " + target + ".");
        }
        this.status = target;
        if (target == ProjectStatus.ENCERRADO && actualEndDate == null) {
            actualEndDate = copy(transitionDate);
        }
    }

    public void assertCanBeDeleted() {
        if (status.blocksDeletion()) {
            throw new ConflictException("PROJECT_DELETE_BLOCKED",
                    "Projetos iniciados, em andamento ou encerrados nao podem ser excluidos.");
        }
    }

    private Date copy(Date value) {
        return value == null ? null : new Date(value.getTime());
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Date getStartDate() { return copy(startDate); }
    public Date getPlannedEndDate() { return copy(plannedEndDate); }
    public Date getActualEndDate() { return copy(actualEndDate); }
    public BigDecimal getTotalBudget() { return totalBudget; }
    public String getDescription() { return description; }
    public Member getManager() { return manager; }
    public ProjectStatus getStatus() { return status; }
    public Set<Member> getMembers() { return new LinkedHashSet<Member>(members); }
}

