package org.andromda.persistence.hibernate.usertypes;
import java.sql.*;
import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.usertype.*;
public class HibernateByteBlobType implements UserType<byte[]> {
  public int getSqlType() { return Types.VARBINARY; }
  public Class<byte[]> returnedClass() { return byte[].class; }
  public byte[] nullSafeGet(ResultSet rs, int i, WrapperOptions o) throws SQLException { return rs.getBytes(i); }
  public void nullSafeSet(PreparedStatement st, byte[] v, int i, WrapperOptions o) throws SQLException { st.setBytes(i, v); }
  public byte[] deepCopy(byte[] v) { return v == null ? null : v.clone(); }
  public boolean isMutable() { return true; }
}
