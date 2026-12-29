import java.io.File;
import java.util.*;
import org.hibernate.*;
/** forms of "a many-to-many is (not) empty" */
public class ElemProbe {
  public static void main(String[] a) throws Exception {
    java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);
    File[] m = new File(a[0], "org/phoenixctms/ctsms/domain").listFiles((d, n) -> n.endsWith(".hbm.xml")); Arrays.sort(m);
    SessionFactory sf = Boot.create(m); String d = "org.phoenixctms.ctsms.domain.";
    for (String q : new String[] {
      "select e.id from " + d + "ECRFImpl e where not exists elements(e.groups) order by e.id",
      "select e.id from " + d + "ECRFImpl e where exists elements(e.groups) order by e.id",
      "select e.id from " + d + "ProbandListStatusEntryImpl e where not exists elements(e.visitScheduleItems) order by e.id",
      "select e.id from " + d + "ProbandListEntryImpl e where e.trial.id = 321 and not exists (select t.id from " + d + "ProbandListEntryTagValueImpl t inner join t.tag g inner join t.value v where t.listEntry.id = e.id and g.randomize = true and exists elements(v.selectionValues)) order by e.id",
      "select t.id from " + d + "ECRFFieldImpl t inner join t.ecrf e where exists elements(e.groups) order by t.id",
      "select e.id from " + d + "ECRFImpl e where e.id = 1 or not exists elements(e.groups) order by e.id",
      "select e.id from " + d + "ECRFImpl e where e.groups is empty order by e.id",
      "select e.modifiedUser.id from " + d + "JournalEntryImpl e group by e.modifiedUser.id" }) {
      System.out.println("== " + q); Probe.sql.clear(); Session s = sf.openSession();
      try { System.out.println(s.createQuery(q).list()); } catch (Throwable e) { Throwable c = e; while (c.getCause() != null) c = c.getCause(); System.out.println("ERROR " + c); } finally { s.close(); }
      for (String x : Probe.sql) System.out.println("sql: " + x);
    }
    sf.close();
  }
}
