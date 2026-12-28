import java.util.*;
import org.hibernate.*;
import jakarta.persistence.criteria.*;
@SuppressWarnings({"rawtypes","unchecked"})
public class Jpa {
  interface Q { CriteriaQuery make(CriteriaBuilder b) throws Exception; }
  static void run(SessionFactory sf, String name, Q q, Integer max) {
    System.out.println("== JPA " + name); Probe.sql.clear(); Session s = sf.openSession();
    try { org.hibernate.query.Query x = s.createQuery(q.make(s.getCriteriaBuilder())); if (max != null) x.setMaxResults(max); List l = x.list(); List r = new ArrayList(); for (Object o : l) r.add(Probe.show(o)); System.out.println("rows " + l.size() + ": " + r); }
    catch (Throwable e) { Throwable c = e; while (c.getCause() != null) c = c.getCause(); System.out.println("ERROR " + c.getClass().getSimpleName() + ": " + String.valueOf(c.getMessage()).split("\n")[0]); }
    finally { s.close(); }
    for (String x : Probe.sql) System.out.println("sql: " + x.replaceAll("(select )(?!count|distinct)(.{60}).*?( from )", "$1$2 ...$3"));
  }
  static void main(SessionFactory sf) throws Exception {
    Class G = Class.forName(Probe.D + "ProbandGroupImpl"), T = Class.forName(Probe.D + "ProbandListEntryTagImpl"), E = Class.forName(Probe.D + "ProbandListEntryImpl"), J = Class.forName(Probe.D + "JournalEntryImpl");
    run(sf, "eq on foreign key", b -> { CriteriaQuery c = b.createQuery(Object.class); Root r = c.from(G); c.select(r).where(b.equal(r.get("trial").get("id"), 321L)); return c; }, null);
    run(sf, "join, order, page", b -> { CriteriaQuery c = b.createTupleQuery(); Root r = c.from(G); Join t = r.join("trial"); c.multiselect(r, t).orderBy(b.asc(t.get("name")), b.asc(r.get("token"))); return c; }, 2);
    run(sf, "raw condition", b -> { CriteriaQuery c = b.createQuery(Object.class); Root r = c.from(G); c.select(r).where(b.isTrue(b.function("sql_restriction", Boolean.class, b.literal("(? ilike ?)"), r.get("title"), b.literal("%a%")))); return c; }, null);
    run(sf, "raw projection", b -> { CriteriaQuery c = b.createTupleQuery(); Root r = c.from(J); Expression h = b.function("sql", java.sql.Timestamp.class, b.literal("date_trunc('hour', ?)"), r.get("modifiedTimestamp")); c.multiselect(b.max(r.get("id")), h).groupBy(h); return c; }, 3);
    run(sf, "exists, correlated", b -> { CriteriaQuery c = b.createQuery(Object.class); Root r = c.from(G); Subquery q = c.subquery(Long.class); Root e = q.from(E); q.select(e.get("id")).where(b.equal(e.get("group").get("id"), r.get("id"))); c.select(r).where(b.exists(q)); return c; }, null);
    run(sf, "left join with a condition", b -> { CriteriaQuery c = b.createTupleQuery(); Root r = c.from(T); Join v = r.join("tagValues", JoinType.LEFT); v.on(b.equal(v.get("listEntry").get("id"), 1L)); c.multiselect(r, v); return c; }, 3);
    run(sf, "is empty, size", b -> { CriteriaQuery c = b.createQuery(Object.class); Root r = c.from(G); c.select(r.get("id")).where(b.isNotEmpty(r.get("probandListEntries")), b.gt(b.size(r.get("probandListEntries")), 0)); return c; }, null);
  }
}
