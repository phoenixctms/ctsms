import java.io.File;
import org.hibernate.SessionFactory;
import org.hibernate.boot.*;
import org.hibernate.boot.registry.*;
import org.hibernate.dialect.function.SQLFunction;
import org.hibernate.engine.spi.*;
import org.hibernate.type.*;
public class Boot {
  // the function "sql" of Hibernate 6 and later, for 5.6
  static class Fragment implements SQLFunction {
    public boolean hasArguments() { return true; }
    public boolean hasParenthesesIfNoArguments() { return true; }
    public Type getReturnType(Type t, Mapping m) { return StandardBasicTypes.BOOLEAN; }
    public String render(Type t, java.util.List args, SessionFactoryImplementor f) {
      String p = args.get(0).toString(); p = p.substring(1, p.length() - 1).replace("''", "'");
      StringBuilder sb = new StringBuilder(); int from = 0;
      for (int i = 1; i < args.size(); i++) { int at = p.indexOf('?', from); sb.append(p, from, at).append(args.get(i)); from = at + 1; }
      return sb.append(p.substring(from)).toString();
    }
  }
  static SessionFactory create(File[] mappings) {
    StandardServiceRegistry r = new StandardServiceRegistryBuilder()
      .applySetting("hibernate.connection.url", "jdbc:postgresql://localhost/ctsms_daotest").applySetting("hibernate.connection.username", "ctsms_daotest")
      .applySetting("hibernate.connection.password", "ctsms_daotest").applySetting("hibernate.dialect", "org.phoenixctms.ctsms.PostgreSQLDialect")
      .applySetting("hibernate.cache.use_second_level_cache", "false").build();
    MetadataSources s = new MetadataSources(r); for (File f : mappings) s.addFile(f);
    MetadataBuilder b = s.getMetadataBuilder(); b.applySqlFunction("sql", new org.phoenixctms.ctsms.query.criteria.SqlExpressionFunction()); b.applySqlFunction("sql_restriction", new org.phoenixctms.ctsms.query.criteria.SqlRestrictionFunction());
    return b.build().getSessionFactoryBuilder().applyStatementInspector(Probe::inspect).build();
  }
}
