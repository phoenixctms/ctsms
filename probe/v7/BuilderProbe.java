import java.io.File;
import java.util.*;
import org.hibernate.*;
import org.hibernate.type.StandardBasicTypes;
import org.phoenixctms.ctsms.domain.*;
import org.phoenixctms.ctsms.enumeration.*;
import org.phoenixctms.ctsms.query.criteria.*;
import org.phoenixctms.ctsms.query.criteria.Criteria;
import org.phoenixctms.ctsms.query.criteria.Criterion;
/** the criteria builder, same calls, on Hibernate 5.6 and 7.4 */
public class BuilderProbe {
  interface Q { Object run(Session s) throws Exception; }
  static SessionFactory sf; static int failed;
  static void run(String name, Q q) {
    System.out.println("== " + name); Probe.sql.clear(); Session s = sf.openSession();
    try { Object o = q.run(s); if (o instanceof List) { StringBuilder b = new StringBuilder(); for (Object x : (List<?>) o) b.append(x instanceof Map ? new TreeMap<>((Map<?, ?>) x).keySet() + "" + ((Map<?, ?>) x).values().size() : Probe.show(x)).append(' '); System.out.println(((List<?>) o).size() + ": " + b); } else System.out.println(Probe.show(o)); }
    catch (Throwable e) { failed++; Throwable c = e; while (c.getCause() != null) c = c.getCause(); System.out.println("ERROR " + c); }
    finally { s.close(); }
    for (String x : Probe.sql) System.out.println("sql: " + x.replaceAll("(select )(?!count|distinct)(.{60}).{60,}?( from )", "$1$2 ...$3"));
  }
  static Criteria groups(Session s) { return new Criteria(s, ProbandGroup.class); }
  public static void main(String[] a) throws Exception {
    java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);
    File[] m = new File(a[0], "org/phoenixctms/ctsms/domain").listFiles((d, n) -> n.endsWith(".hbm.xml")); Arrays.sort(m);
    sf = Boot.create(m);
    run("trial id", s -> groups(s).add(Restrictions.eq("trial.id", 321L)).addOrder(Order.asc("trial")).addOrder(Order.desc("title")).list());
    run("join, junction, like, sql, limit", s -> { Criteria c = groups(s); c.createCriteria("trial", "trial0", CriteriaSpecification.INNER_JOIN); c.add(Restrictions.disjunction().add(Restrictions.ilike("token", "A", MatchMode.ANYWHERE)).add(Restrictions.ilike("trial0.name", "TRIAL", MatchMode.START)).add(Restrictions.sqlRestriction("lower(concat((select t.name from trial t where t.id = {alias}.trial_fk), ' - ', {alias}.title)) like ?", "%arm b%", StandardBasicTypes.STRING))); return c.addOrder(Order.asc("trial0.name")).addOrder(Order.asc("token")).setMaxResults(3).list(); });
    run("distinct projection, collection join", s -> { Criteria c = groups(s); c.createCriteria("probandListEntries").add(Restrictions.isNotNull("proband.id")); return c.addOrder(Order.asc("title")).setProjection(Projections.distinct(Projections.projectionList().add(Projections.id()).add(Projections.property("title")))).list(); });
    run("left join, duplicate roots", s -> { Criteria c = groups(s).addOrder(Order.asc("id")); c.createCriteria("probandListEntries", CriteriaSpecification.LEFT_JOIN).addOrder(Order.asc("id")); return c.list(); });
    run("distinct root entities", s -> { Criteria c = groups(s).addOrder(Order.asc("id")).setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY); c.createCriteria("probandListEntries", CriteriaSpecification.LEFT_JOIN); return c.list(); });
    run("alias map, join condition", s -> { Criteria c = new Criteria(s, ProbandListEntryTag.class, "tag"); c.createCriteria("tagValues", "value", CriteriaSpecification.LEFT_JOIN, Restrictions.eq("listEntry.id", 1301L)); return c.setResultTransformer(CriteriaSpecification.ALIAS_TO_ENTITY_MAP).setMaxResults(4).list(); });
    run("row count", s -> groups(s).add(Restrictions.not(Restrictions.or(Restrictions.eq("title", ""), Restrictions.isNull("title")))).setProjection(Projections.rowCount()).uniqueResult());
    run("count distinct", s -> { Criteria c = new Criteria(s, Proband.class); c.createCriteria("trialParticipations"); return c.setProjection(Projections.countDistinct("id")).uniqueResult(); });
    run("groups", s -> new Criteria(s, ProbandListEntry.class).setProjection(Projections.projectionList().add(Projections.groupProperty("trial.id")).add(Projections.rowCount())).addOrder(Order.asc("trial.id")).list());
    run("not exists", s -> { DetachedCriteria d = DetachedCriteria.forClass(ProbandListEntryImpl.class, "probandListEntry"); d.setProjection(Projections.id()); d.add(Restrictions.eqProperty("proband.id", "proband0.id")); d.createCriteria("lastStatus", CriteriaSpecification.INNER_JOIN).createCriteria("status", CriteriaSpecification.INNER_JOIN).add(Restrictions.eq("count", true)); return new Criteria(s, Proband.class, "proband0").add(Subqueries.notExists(d)).addOrder(Order.asc("id")).list(); });
    run("in max", s -> new Criteria(s, ProbandGroup.class).add(Subqueries.propertyEq("id", DetachedCriteria.forClass(ProbandGroupImpl.class).setProjection(Projections.max("id")))).uniqueResult());
    run("binary values", s -> { Criteria c = new Criteria(s, Proband.class); Criteria p = c.createCriteria("personParticulars"); p.add(Restrictions.sqlRestriction("position(case when octet_length({alias}." + p.getColumn("firstNameHash") + ") % 16 = 0 then ? else ? end in {alias}." + p.getColumn("firstNameHash") + ") > 0", new Object[] { new byte[] { 1 }, new byte[] { 2 } }, new org.hibernate.type.BindableType[] { StandardBasicTypes.BINARY, StandardBasicTypes.BINARY })); return c.setProjection(Projections.rowCount()).uniqueResult(); });
    run("enum, in, between, size, empty", s -> groups(s).add(Restrictions.in("id", 401L, 402L, 403L)).add(Restrictions.between("id", 402L, 500L)).add(Restrictions.sizeGt("probandListEntries", 0)).add(Restrictions.isNotEmpty("probandListEntries")).addOrder(Order.asc("id")).list());
    run("enum", s -> new Criteria(s, VisitScheduleItem.class).add(Restrictions.eq("mode", VisitScheduleDateMode.STATIC)).setProjection(Projections.rowCount()).uniqueResult());
    run("empty in list", s -> groups(s).add(Restrictions.in("id", new ArrayList<Long>())).list());
    run("not in an empty list", s -> groups(s).add(Restrictions.not(Restrictions.in("id", new ArrayList<Long>()))).addOrder(Order.asc("id")).list());
    run("null value", s -> groups(s).add(Restrictions.eq("title", null)).list());
    run("localized order", s -> { Map<String, String> t = new LinkedHashMap<>(); t.put("Arm A", "z's"); return groups(s).addOrder(new L10nOrder("title", true, t)).addOrder(Order.asc("id")).list(); });
    run("cacheable, page", s -> groups(s).addOrder(Order.asc("id")).setFirstResult(1).setMaxResults(2).setCacheable(true).list());
    run("join order", s -> { Criteria c = new Criteria(s, Proband.class); c.createCriteria("trialParticipations", "e").add(Restrictions.eq("trial.id", 321L)); c.createCriteria("personParticulars", "p"); c.createCriteria("e.trial", "t"); c.createCriteria("department", "d"); return c.addOrder(Order.asc("id")).setProjection(Projections.id()).list(); });
    run("not unique", s -> { try { return groups(s).uniqueResult(); } catch (NonUniqueResultException e) { return "not unique"; } });
    sf.close(); System.out.println("failed: " + failed);
  }
}
