import java.io.File;
import java.util.*;
import org.hibernate.engine.spi.SessionFactoryImplementor;
/** the tables Hibernate 5.6 flushes before a query on a many-to-many */
public class SpacesProbe {
  public static void main(String[] a) {
    java.util.logging.Logger.getLogger("org.hibernate").setLevel(java.util.logging.Level.SEVERE);
    File[] m = new File(a[0], "org/phoenixctms/ctsms/domain").listFiles((d, n) -> n.endsWith(".hbm.xml")); Arrays.sort(m);
    SessionFactoryImplementor sf = (SessionFactoryImplementor) Boot.create(m);
    for (String c : new String[] { "exists elements(e.groups)", "e.groups is not empty" })
      System.out.println("spaces of " + c + ": " + sf.getQueryPlanCache().getHQLQueryPlan("select e.id from org.phoenixctms.ctsms.domain.ECRFImpl e where " + c, false, Collections.emptyMap()).getTranslators()[0].getQuerySpaces());
    sf.close();
  }
}
