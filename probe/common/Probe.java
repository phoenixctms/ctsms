import java.io.File;
import java.util.*;
import org.hibernate.*;
import org.hibernate.query.Query;
import org.phoenixctms.ctsms.enumeration.*;
/** the same HQL, bound the same way, on Hibernate 5.6 and 7.4 */
public class Probe {
  static List<String> sql = new ArrayList<>();
  static String inspect(String s) { sql.add(s); return s; }
  static final String D = "org.phoenixctms.ctsms.domain.";
  static SessionFactory sf;
  static String show(Object o) {
    if (o instanceof Object[]) { StringBuilder sb = new StringBuilder("["); for (Object x : (Object[]) o) sb.append(show(x)).append(' '); return sb.toString().trim() + "]"; }
    if (o == null) return "null";
    if (o.getClass().getName().startsWith(D)) try { return o.getClass().getSimpleName().replaceAll("\\$.*", "") + "#" + o.getClass().getMethod("getId").invoke(o); } catch (Exception e) { return e.toString(); }
    return o.getClass().getSimpleName() + ":" + o;
  }
  static void run(String name, String hql, Integer first, Integer max, Object... params) {
    System.out.println("== " + name); System.out.println("hql: " + hql);
    sql.clear(); Session s = sf.openSession();
    try {
      Query<?> q = s.createQuery(hql);
      for (int i = 0; i < params.length; i += 2) if (params[i + 1] instanceof Collection) q.setParameterList((String) params[i], (Collection<?>) params[i + 1]); else q.setParameter((String) params[i], params[i + 1]);
      if (first != null) q.setFirstResult(first); if (max != null) q.setMaxResults(max);
      List<?> l = q.list(); List<String> r = new ArrayList<>(); for (Object o : l) r.add(show(o));
      if (!hql.contains("order by")) Collections.sort(r);
      System.out.println("rows " + l.size() + ": " + (r.size() > 12 ? r.subList(0, 12) + "..." : r));
    } catch (Throwable e) { Throwable c = e; while (c.getCause() != null) c = c.getCause(); System.out.println("ERROR " + c.getClass().getSimpleName() + ": " + String.valueOf(c.getMessage()).split("\n")[0]); }
    finally { s.close(); }
    for (String x : sql) System.out.println("sql: " + x.replaceAll("(select )(?!count|distinct)(.{160}).*?( from )", "$1$2 ...$3"));
  }
  public static void main(String[] a) throws Exception {
    java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);
    File[] m = new File(a[0], "org/phoenixctms/ctsms/domain").listFiles((d, n) -> n.endsWith(".hbm.xml")); Arrays.sort(m);
    sf = Boot.create(m);
    String G = D + "ProbandGroupImpl", P = D + "ProbandImpl", E = D + "ProbandListEntryImpl", V = D + "VisitScheduleItemImpl", J = D + "JournalEntryImpl", Q = D + "ECRFFieldStatusEntryImpl", I = D + "InputFieldImpl", T = D + "ProbandListEntryTagImpl", W = D + "ProbandListEntryTagValueImpl";
    run("eq on foreign key", "select this_ from " + G + " this_ where this_.trial.id = :p1", null, null, "p1", 321L);
    run("joined entities loaded, inner", "select this_, trial0_ from " + G + " this_ inner join this_.trial trial0_ where trial0_.id = :p1 order by trial0_.name asc, this_.token asc", null, 3, "p1", 321L);
    run("collection left join as tuple", "select this_, e_ from " + G + " this_ left join this_.probandListEntries e_ order by this_.id asc, e_.id asc", null, 5);
    run("collection left join fetch: rows", "select this_ from " + G + " this_ left join fetch this_.probandListEntries e_ order by this_.id asc", null, null);
    run("ilike by sql()", "select this_ from " + G + " this_ where sql_restriction('(? ilike ?)', this_.title, :p1) = true", null, null, "p1", "%g%");
    run("ilike by sql(), no comparison", "select this_ from " + G + " this_ where sql_restriction('(? ilike ?)', this_.title, :p1)", null, null, "p1", "%g%");
    run("ilike of HQL", "select this_ from " + G + " this_ where this_.title ilike :p1", null, null, "p1", "%g%");
    run("like", "select this_ from " + G + " this_ where this_.title like :p1", null, null, "p1", "%o%");
    run("sql fragment with subselect", "select this_ from " + G + " this_ where sql_restriction('(lower(concat((select t.name from trial t where t.id = ?), '' - '', ?)) like ?)', this_.trial.id, this_.title, :p1) = true", null, null, "p1", "% - %");
    run("sql fragment, no arguments", "select this_ from " + G + " this_ where sql_restriction('(1 <> 1)') = true", null, null);
    run("sql fragment, key of a joined record", "select this_ from " + G + " this_ inner join this_.trial t_ where sql_restriction('(? > 0)', t_.id) = true", null, null);
    run("binary parameters", "select this_ from " + P + " this_ inner join this_.personParticulars p_ where sql_restriction('(position(case when (get_byte(?, 0) = 1) then ? else ? end in ?) > 0)', p_.firstNameHash, :p1, :p2, p_.firstNameHash) = true", null, null, "p1", new byte[] { 1, 2 }, "p2", new byte[] { 3 });
    run("distinct id, sort column, page", "select distinct this_.id, this_.title from " + G + " this_ where this_.trial.id = :p1 order by this_.title asc", 1, 1, "p1", 321L);
    run("count distinct with a join", "select count(distinct this_.id) from " + G + " this_ inner join this_.probandListEntries e_ where e_.proband.id = :p1", null, null, "p1", 401L);
    run("row count with joins", "select count(*) from " + P + " this_ inner join this_.children c_", null, null);
    run("order by an association", "select this_.id from " + G + " this_ order by this_.trial.id asc, this_.title asc", null, 4);
    run("order by the association itself", "select this_.id from " + G + " this_ order by this_.trial asc, this_.title asc", null, 4);
    run("not exists, correlated", "select this_ from " + P + " this_ where not exists (select s_.id from " + E + " s_ inner join s_.lastStatus l_ inner join l_.status st_ where s_.proband.id = this_.id and st_.count = :p1)", null, 3, "p1", true);
    run("in subquery with max", "select this_.id from " + Q + " this_ where this_.id in (select max(s_.id) from " + Q + " s_ where s_.listEntry.id = this_.listEntry.id and s_.ecrfField.id = this_.ecrfField.id)", null, 5);
    run("eq subquery", "select this_.id from " + Q + " this_ where this_.id = (select max(s_.id) from " + Q + " s_ where s_.listEntry.id = this_.listEntry.id)", null, 5);
    run("value lt subquery", "select this_.id from " + Q + " this_ where :p1 < (select count(s_.id) from " + Q + " s_ where s_.listEntry.id = this_.listEntry.id)", null, 5, "p1", 1L);
    run("in list", "select this_.id from " + G + " this_ where this_.id in (:p1) order by this_.id", null, null, "p1", Arrays.asList(401L, 402L, 403L));
    run("in list without brackets", "select this_.id from " + G + " this_ where this_.id in :p1 order by this_.id", null, null, "p1", Arrays.asList(401L, 402L, 403L));
    run("in list, empty", "select this_.id from " + G + " this_ where this_.id in (:p1)", null, null, "p1", new ArrayList<Long>());
    run("is empty", "select this_.id from " + G + " this_ where this_.probandListEntries is empty", null, null);
    run("is not empty", "select this_.id from " + G + " this_ where this_.probandListEntries is not empty", null, null);
    run("size", "select this_.id from " + G + " this_ where size(this_.probandListEntries) > :p1", null, null, "p1", 0);
    run("size with a literal", "select this_.id from " + G + " this_ where size(this_.probandListEntries) = 0", null, null);
    run("enum", "select this_.id from " + V + " this_ where this_.mode = :p1", null, 3, "p1", VisitScheduleDateMode.STATIC);
    run("left join with a condition", "select tag_, this_ from " + T + " tag_ left join tag_.tagValues this_ with this_.listEntry.id = :p1", null, 5, "p1", 1L);
    run("left join with a condition over an association", "select tag_, this_ from " + T + " tag_ left join tag_.tagValues this_ with this_.listEntry.proband.id = :p1", null, 5, "p1", 1L);
    run("group by, sql projection", "select max(this_.id), sql('date_trunc(''hour'', ?)', this_.modifiedTimestamp), count(*) from " + J + " this_ group by sql('date_trunc(''hour'', ?)', this_.modifiedTimestamp)", null, 3);
    run("group by, sql projection with cast", "select max(this_.id), cast(sql('date_trunc(''hour'', ?)', this_.modifiedTimestamp) as timestamp), count(*) from " + J + " this_ group by cast(sql('date_trunc(''hour'', ?)', this_.modifiedTimestamp) as timestamp)", null, 3);
    run("sql sum with cast to long", "select cast(sql('sum(case when ? = ''x'' then 1 else 0 end)', this_.systemMessageCode) as long) from " + J + " this_", null, null);
    run("having", "select this_.id, count(*) from " + G + " this_ inner join this_.probandListEntries e_ group by this_.id having count(*) = :p1", null, null, "p1", 1L);
    run("order by sql", "select this_.id from " + V + " this_ order by sql('case ? when ''TAGS'' then 1 else 0 end', this_.mode) asc, this_.id desc", null, 5);
    run("order by case with literals", "select this_.id from " + G + " this_ order by case this_.title when 'a''b' then 'x' else this_.title end asc, this_.id asc", null, 5);
    run("sum, max", "select max(this_.id), sum(this_.id), min(this_.id) from " + G + " this_", null, null);
    run("eq null", "select this_.id from " + G + " this_ where this_.title = :p1", null, null, "p1", null);
    run("interval as sql with timestamp", "select this_.id from " + V + " this_ left join this_.startTag s_ left join s_.tagValues tv_ left join tv_.value v_ where sql_restriction('((? + interval ''1 seconds'' * ?) >= ?)', v_.timestampValue, this_.offsetSeconds, :p1) = true", null, 5, "p1", new java.sql.Timestamp(0));
    run("unknown property", "select this_.id from " + G + " this_ where this_.nothing = :p1", null, null, "p1", 1L);
    run("implicit join", "select this_.id from " + G + " this_ where this_.trial.name = :p1", null, null, "p1", "x");
    run("not, or", "select this_ from " + G + " this_ where not (sql_restriction('(? ilike ?)', this_.title, :p1) = true or this_.title is null)", null, null, "p1", "%o%");
    Jpa.main(sf);
    sf.close();
  }
}
