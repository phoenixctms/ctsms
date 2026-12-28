package org.andromda.persistence.hibernate.usertypes;
import java.sql.*; import java.util.Properties;
import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.usertype.*;
@SuppressWarnings({"rawtypes","unchecked"})
public class HibernateEnumType implements EnhancedUserType<Enum>, ParameterizedType {
  private Class<Enum> c;
  public void setParameterValues(Properties p) { try { c = (Class<Enum>) Class.forName(p.getProperty("enumClassName")); } catch (Exception e) { throw new RuntimeException(e); } }
  public int getSqlType() { return Types.VARCHAR; }
  public Class<Enum> returnedClass() { return c; }
  public Enum nullSafeGet(ResultSet rs, int i, WrapperOptions o) throws SQLException { String s = rs.getString(i); return s == null ? null : Enum.valueOf(c, s); }
  public void nullSafeSet(PreparedStatement st, Enum v, int i, WrapperOptions o) throws SQLException { if (v == null) st.setNull(i, Types.VARCHAR); else st.setString(i, v.name()); }
  public Enum deepCopy(Enum v) { return v; }
  public boolean isMutable() { return false; }
  public String toSqlLiteral(Enum v) { return "'" + v.name() + "'"; }
  public String toString(Enum v) { return v.name(); }
  public Enum fromStringValue(CharSequence s) { return Enum.valueOf(c, s.toString()); }
}
