package br.com.portfolio;

import br.com.portfolio.domain.Member;
import br.com.portfolio.domain.Project;
import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class TestData {
    private TestData() {
    }

    public static Date date(String value) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
            format.setLenient(false);
            return format.parse(value);
        } catch (ParseException exception) {
            throw new IllegalArgumentException(exception);
        }
    }

    public static Member member(long id, String name, String attribution) {
        Member member = new Member(name, attribution);
        setId(Member.class, member, id);
        return member;
    }

    public static void setProjectId(Project project, long id) {
        setId(Project.class, project, id);
    }

    private static void setId(Class<?> type, Object target, long id) {
        try {
            Field field = type.getDeclaredField("id");
            field.setAccessible(true);
            field.set(target, id);
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }
}

