package br.com.portfolio.domain;

import java.io.Serializable;
import java.text.Normalizer;
import java.util.Locale;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;

@Entity
@Table(name = "member")
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 80)
    private String attribution;

    @Version
    private Long version;

    protected Member() {
    }

    public Member(String name, String attribution) {
        this.name = name;
        this.attribution = attribution;
    }

    public boolean isEmployee() {
        if (attribution == null) {
            return false;
        }
        String normalized = Normalizer.normalize(attribution, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .trim()
                .toLowerCase(Locale.ROOT);
        return "funcionario".equals(normalized);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAttribution() {
        return attribution;
    }
}
