package org.andromda.persistence.hibernate.usertypes;
import java.sql.*;
import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.usertype.*;
public class HibernateStringClobType implements UserType<String> {
  public int getSqlType() { return Types.VARCHAR; }
  public Class<String> returnedClass() { return String.class; }
  public String nullSafeGet(ResultSet rs, int i, WrapperOptions o) throws SQLException { return rs.getString(i); }
  public void nullSafeSet(PreparedStatement st, String v, int i, WrapperOptions o) throws SQLException { st.setString(i, v); }
  public String deepCopy(String v) { return v; }
  public boolean isMutable() { return false; }
}
