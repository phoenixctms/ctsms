import java.io.File;
import org.hibernate.SessionFactory;
import org.hibernate.boot.*;
import org.hibernate.boot.registry.*;
import java.util.List;
import org.hibernate.query.sqm.function.*;
import org.hibernate.query.sqm.produce.function.*;
import org.hibernate.sql.ast.*;
import org.hibernate.sql.ast.spi.SqlAppender;
import org.hibernate.sql.ast.tree.SqlAstNode;
import org.hibernate.metamodel.model.domain.ReturnableType;
import org.hibernate.type.*;
import org.hibernate.type.spi.TypeConfiguration;
public class Boot {
  /** the builtin sql() with the type Boolean */
  static class Restriction extends AbstractSqmSelfRenderingFunctionDescriptor {
    private final org.hibernate.dialect.function.SqlFunction sql = new org.hibernate.dialect.function.SqlFunction();
    Restriction(TypeConfiguration t) { super("sql_restriction", StandardArgumentsValidators.min(1), StandardFunctionReturnTypeResolvers.invariant(t.getBasicTypeRegistry().resolve(StandardBasicTypes.BOOLEAN)), null); }
    public void render(SqlAppender a, List<? extends SqlAstNode> args, ReturnableType<?> r, SqlAstTranslator<?> w) { sql.render(a, args, r, w); }
  }
  static SessionFactory create(File[] mappings) {
    StandardServiceRegistry r = new StandardServiceRegistryBuilder()
      .applySetting("hibernate.connection.url", "jdbc:postgresql://localhost/ctsms_daotest").applySetting("hibernate.connection.username", "ctsms_daotest")
      .applySetting("hibernate.connection.password", "ctsms_daotest").build();
    MetadataSources s = new MetadataSources(r); for (File f : mappings) s.addFile(f);
    MetadataBuilder b = s.getMetadataBuilder(); b.applyFunctions(c -> c.getFunctionRegistry().register("sql_restriction", new org.phoenixctms.ctsms.query.criteria.SqlRestrictionFunction(c.getTypeConfiguration())));
    return b.build().getSessionFactoryBuilder().applyStatementInspector(Probe::inspect).build();
  }
}
