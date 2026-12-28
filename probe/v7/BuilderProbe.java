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
  static Projection sqlGroup(String sql, String group, String alias) { return Projections.sqlGroupProjection(sql, group, new String[] { alias }, new org.hibernate.type.BindableType[] { StandardBasicTypes.LONG }); }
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
    // B2b:
    run("sql group projection", s -> new Criteria(s, ECRFFieldStatusEntry.class).setProjection(Projections.projectionList().add(sqlGroup("max({alias}.id) as maxId", "{alias}.queue", "maxId")).add(Projections.groupProperty("queue"))).addOrder(Order.asc("queue")).list());
    run("sql group projection with having", s -> { Criteria c = groups(s); c.createCriteria("probandListEntries"); return c.setProjection(Projections.projectionList().add(Projections.id()).add(sqlGroup("count(*) as n", "{alias}.id having count(*) = 1", "n"))).list(); });
    run("last status per queue", s -> { Criteria c = new Criteria(s, ECRFFieldStatusEntry.class, "e0"); c.createCriteria("listEntry", "l0"); c.createCriteria("ecrfField", "f0"); c.createCriteria("visit", "v0", CriteriaSpecification.LEFT_JOIN);
      DetachedCriteria d = DetachedCriteria.forClass(ECRFFieldStatusEntryImpl.class, "e1").add(Restrictions.eqProperty("listEntry.id", "l0.id")).add(Restrictions.eqProperty("ecrfField.id", "f0.id"));
      d.add(Restrictions.or(Restrictions.and(Restrictions.isNull("visit.id"), Restrictions.isNull("v0.id")), Restrictions.eqProperty("visit.id", "v0.id"))).add(Restrictions.or(Restrictions.isNull("index"), Restrictions.eqProperty("index", "e0.index")));
      d.setProjection(Projections.projectionList().add(sqlGroup("max({alias}.id) as maxId", "{alias}.queue", "maxId")));
      return c.add(Subqueries.propertyIn("id", d)).addOrder(Order.asc("visit")).addOrder(Order.asc("f0.trial")).addOrder(Order.asc("f0.ecrf")).addOrder(Order.asc("index")).addOrder(Order.asc("id")).list(); });
    run("grouped by flags", s -> { Criteria c = new Criteria(s, ECRFFieldStatusEntry.class); c.createCriteria("status", "fieldStatus"); c.createCriteria("listEntry").add(Restrictions.isNotEmpty("ecrfStatusEntries")); return c.setProjection(Projections.projectionList().add(Projections.groupProperty("queue")).add(Projections.groupProperty("fieldStatus.initial")).add(Projections.groupProperty("fieldStatus.resolved")).add(Projections.rowCount())).addOrder(Order.asc("queue")).addOrder(Order.asc("fieldStatus.initial")).addOrder(Order.asc("fieldStatus.resolved")).list(); });
    run("values of the fields, alias map", s -> { Criteria c = new Criteria(s, ECRFField.class, "f"); Criteria v = c.createCriteria("fieldValues", "v", CriteriaSpecification.LEFT_JOIN, Restrictions.and(Restrictions.isNotNull("v.listEntry.id"), Restrictions.isNull("v.visit.id")));
      DetachedCriteria d = DetachedCriteria.forClass(ECRFFieldValueImpl.class, "v1").add(Restrictions.eqProperty("ecrfField.id", "f.id")).add(Restrictions.eqProperty("listEntry.id", "v.listEntry.id")).add(Restrictions.or(Restrictions.isNull("index"), Restrictions.eqProperty("index", "v.index"))).setProjection(Projections.max("id"));
      v.add(Restrictions.or(Restrictions.isNull("listEntry"), Subqueries.propertyIn("id", d))); c.createCriteria("field", "i").add(Restrictions.ilike("nameL10nKey", "e", MatchMode.ANYWHERE));
      return c.addOrder(Order.asc("trial")).addOrder(Order.asc("ecrf")).addOrder(Order.asc("section")).addOrder(Order.asc("v.index")).addOrder(Order.asc("position")).addOrder(Order.asc("v.id")).setResultTransformer(CriteriaSpecification.ALIAS_TO_ENTITY_MAP).setMaxResults(6).list(); });
    run("audit trail: value less than a count", s -> { DetachedCriteria d = DetachedCriteria.forClass(ECRFFieldValueImpl.class, "v1").add(Restrictions.eqProperty("ecrfField.id", "v0.ecrfField.id")).add(Restrictions.eqProperty("listEntry.id", "v0.listEntry.id")).setProjection(Projections.rowCount()); return new Criteria(s, ECRFFieldValue.class, "v0").add(Subqueries.lt(1L, d)).addOrder(Order.asc("id")).list(); });
    run("join condition with another join, distinct, empty collection", s -> { Criteria c = new Criteria(s, ECRF.class); c.createCriteria("visits", "visit", CriteriaSpecification.LEFT_JOIN); c.createCriteria("ecrfStatusEntries", "entry", CriteriaSpecification.LEFT_JOIN, Restrictions.or(Restrictions.and(Restrictions.isNull("entry.visit.id"), Restrictions.isNull("visit.id")), Restrictions.eqProperty("entry.visit.id", "visit.id")));
      c.add(Restrictions.or(Restrictions.isEmpty("groups"), Restrictions.isNotNull("entry.id"))); return c.setProjection(Projections.distinct(Projections.projectionList().add(Projections.id()).add(Projections.property("visit.id")).add(Projections.property("entry.repeatIndex")).add(Projections.property("name")).add(Projections.property("id")).add(Projections.property("visit.token")))).addOrder(Order.asc("name")).addOrder(Order.asc("id")).addOrder(Order.asc("visit.token")).addOrder(Order.asc("entry.repeatIndex")).list(); });
    run("distinct index", s -> new Criteria(s, ECRFFieldValue.class).addOrder(Order.asc("index")).setProjection(Projections.distinct(Projections.property("index"))).list());
    run("many-to-many, empty", s -> new Criteria(s, ECRF.class).add(Restrictions.isEmpty("groups")).addOrder(Order.asc("id")).list());
    run("many-to-many, not empty, of a join", s -> { Criteria c = new Criteria(s, ECRFField.class).addOrder(Order.asc("id")); c.createCriteria("ecrf", "e").add(Restrictions.isNotEmpty("groups")); return c.setProjection(Projections.id()).list(); });
    run("alias like a property", s -> { Criteria c = new Criteria(s, ECRFStatusEntry.class, "statusEntry"); c.createCriteria("visit", "visit", CriteriaSpecification.LEFT_JOIN); Criteria l = c.createCriteria("listEntry", "listEntry"); l.createCriteria("group", "listEntryGroup", CriteriaSpecification.LEFT_JOIN); l.createCriteria("proband", "proband"); return c.setProjection(Projections.projectionList().add(Projections.property("visit.id")).add(Projections.property("listEntryGroup.id")).add(Projections.property("proband.id")).add(Projections.property("statusEntry.modifiedTimestamp"))).addOrder(Order.asc("id")).list(); });
    run("subquery of an association id", s -> { Criteria c = new Criteria(s, ECRFStatusEntry.class); c.createCriteria("listEntry").add(Subqueries.propertyIn("trial.id", DetachedCriteria.forClass(TeamMemberImpl.class, "t").setProjection(Projections.property("trial.id")))); return c.addOrder(Order.asc("id")).list(); });
    run("cached with a limit", s -> new Criteria(s, ECRFFieldStatusType.class).setCacheable(true).add(Restrictions.eq("validationError", true)).addOrder(Order.desc("id")).setMaxResults(1).uniqueResult());
    sf.close(); System.out.println("failed: " + failed);
  }
}
