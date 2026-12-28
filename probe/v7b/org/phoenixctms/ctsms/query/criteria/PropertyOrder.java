package org.phoenixctms.ctsms.query.criteria;
import java.io.File;
/** the properties of all entities in the order Hibernate has them, joins are sorted by it */
public class PropertyOrder {
  public static void main(String[] a) throws Exception {
    java.lang.reflect.Method create = Class.forName("Boot").getDeclaredMethod("create", File[].class); create.setAccessible(true);
    File[] m = new File(a[0], "org/phoenixctms/ctsms/domain").listFiles((d, n) -> n.endsWith(".hbm.xml")); java.util.Arrays.sort(m);
    org.hibernate.SessionFactory sf = (org.hibernate.SessionFactory) create.invoke(null, (Object) m);
    EntityMetadata.Factory f = new EntityMetadata.Factory(sf); java.lang.reflect.Field p = EntityMetadata.class.getDeclaredField("persister"); p.setAccessible(true);
    for (File x : m) { Class<?> c = Class.forName("org.phoenixctms.ctsms.domain." + x.getName().replace(".hbm.xml", "Impl"));
      System.out.println(x.getName() + " " + String.join(",", ((org.hibernate.persister.entity.EntityPersister) p.get(f.getEntity(c))).getPropertyNames())); }
    sf.close();
  }
}
