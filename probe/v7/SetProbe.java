import java.io.File; import java.util.*; import org.hibernate.*;
/** what QueryUtil needs, as one HQL query of 7.4 instead of SQL texts put together */
public class SetProbe {
  static SessionFactory sf; static final String P = "org.phoenixctms.ctsms.domain.ProbandImpl";
  static void run(String n, String hql, Class<?> c, Object... p) { System.out.println("== " + n); Probe.sql.clear(); Session s = sf.openSession();
    try { var q = s.createQuery(hql, c); for (int i = 0; i < p.length; i++) q.setParameter(i + 1, p[i]); if (n.contains("page")) q.setFirstResult(1).setMaxResults(2); StringBuilder b = new StringBuilder(); for (Object o : q.list()) b.append(Probe.show(o)).append(' '); System.out.println(b); }
    catch (Throwable e) { Throwable x = e; while (x.getCause() != null) x = x.getCause(); System.out.println("ERROR " + x); } finally { s.close(); }
    if (!Probe.sql.isEmpty()) System.out.println("sql: " + Probe.sql.get(0).replaceAll("pi(\\d)_0\\.\\w+,(pi\\d_0\\.\\w+,)*", "...,")); }
  public static void main(String[] a) throws Exception {
    java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);
    File[] m = new File(a[0], "org/phoenixctms/ctsms/domain").listFiles((d, n) -> n.endsWith(".hbm.xml")); Arrays.sort(m); sf = Boot.create(m);
    String x = "select distinct p from " + P + " p left join p.trialParticipations e left join e.trial t where t.id = ?1", y = "select distinct p from " + P + " p where p.id >= ?2", z = "select distinct p from " + P + " p where p.person = ?3";
    String xi = x.replace("distinct p", "distinct p.id as id"), yi = y.replace("distinct p", "distinct p.id as id");
    run("entities, intersect", x + " intersect " + y, Object.class, 321L, 1004L);
    run("entities, except in brackets", "(" + x + " intersect " + y + ") except " + z, Object.class, 321L, 1004L, false);
    run("entities, intersect, order, page", x + " intersect " + y + " order by id desc", Object.class, 321L, 1004L);
    run("count over a set of ids", "select count(*) from (" + xi + " intersect " + yi + ") r", Long.class, 321L, 1004L);
    run("root in a set of ids, order by a joined property, page", "select q from " + P + " q left join q.department d where q.id in (" + xi.replace(" as id", "") + " intersect " + yi.replace(" as id", "") + ") order by d.id desc, q.id desc", Object.class, 321L, 1004L);
    sf.close(); } }
