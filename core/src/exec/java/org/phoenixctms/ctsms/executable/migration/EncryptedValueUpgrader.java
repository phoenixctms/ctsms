package org.phoenixctms.ctsms.executable.migration;

import java.io.IOException;
import java.io.InvalidClassException;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

import javax.crypto.SecretKey;
import javax.sql.DataSource;

import org.phoenixctms.ctsms.enumeration.SignatureModule;
import org.phoenixctms.ctsms.security.CipherText;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.EcrfSignature;
import org.phoenixctms.ctsms.security.EntitySignature;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.phoenixctms.ctsms.security.TrialSignature;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Stores the encrypted values of the database, which are AES-CBC from before AES-GCM, in AES-GCM (see
 * CryptoUtil.encryptValue). A step of {@link CryptoVersionUpgrader}, which has the department keys.
 * <p>
 * In the same pass, the search hashes of the values, which are AES-ECB of MD5 digests from before HMAC-SHA256, are stored
 * again (see CryptoUtil.hashForSearch). A row is read once, and only what is still in the format of before is changed.
 * <p>
 * The serialized value stays the same byte by byte. Not touched: external files, the
 * files of jobs and the stored mass mail messages (large, and still readable), and the values signatures are made of as
 * long as there are such signatures, or new ones are made that way (see {@link EntitySignature#CIPHERTEXT_MODULES}); of
 * these, only the search hashes are stored again.
 * <p>
 * Works on the columns and not on the entities: an entity update writes the row as a whole, and the pages of a table are
 * read by offset, too slow for the journal. Each chunk of rows is a transaction of its own. Its rows are locked, and rows
 * somebody else has locked are left for the next run, so it can run while the system is in use: it never waits for a
 * lock, and what it writes was read under the lock.
 */
public class EncryptedValueUpgrader {

	@FunctionalInterface
	interface PlainTextTransformer {

		String transform(String plainText) throws Exception;
	}

	/**
	 * A search hash of an encrypted column.
	 */
	static final class Hash {

		final SearchHashColumn column;
		// what is hashed instead of the value itself
		private final PlainTextTransformer transformer;

		private Hash(SearchHashColumn column, PlainTextTransformer transformer) {
			this.column = column;
			this.transformer = transformer;
		}

		byte[] getHash(SecretKey key, byte[] plainText) throws Exception {
			return CryptoUtil.hashForSearch(key, column,
					transformer != null ? CoreUtil.serialize(transformer.transform((String) CryptoUtil.deserializeValue(plainText))) : plainText);
		}
	}

	/**
	 * An encrypted column, its IV and its search hashes.
	 */
	static final class Value {

		final String column;
		final String ivColumn;
		// the MD5 of the content, if the content is encrypted as it is and not as a serialized value
		final String md5Column;
		final List<Hash> hashes;

		private Value(String column, String ivColumn, String md5Column, Hash... hashes) {
			this.column = column;
			this.ivColumn = ivColumn;
			this.md5Column = md5Column;
			this.hashes = Collections.unmodifiableList(Arrays.asList(hashes));
		}
	}

	/**
	 * Columns of a table which are upgraded together.
	 */
	static final class ValueTable {

		final String name;
		// the department whose key is tried first
		final String departmentSql;
		final int chunkSize;
		final boolean signed;
		final List<Value> values;

		private ValueTable(String name, String departmentSql, int chunkSize, boolean signed, Value... values) {
			this.name = name;
			this.departmentSql = departmentSql;
			this.chunkSize = chunkSize;
			this.signed = signed;
			this.values = Collections.unmodifiableList(Arrays.asList(values));
		}

		private String getLabel() {
			StringBuilder result = new StringBuilder(name).append(" (");
			for (int i = 0; i < values.size(); i++) {
				result.append(i > 0 ? ", " : "").append(values.get(i).column.replace("encrypted_", ""));
			}
			return result.append(")").toString();
		}

		/**
		 * @param what what is stored again
		 */
		private String getLegacyCondition(Step what) {
			StringBuilder result = new StringBuilder("(false");
			for (int i = 0; i < values.size(); i++) {
				Value value = values.get(i);
				if (what.values) {
					result.append(" or (t.").append(value.column).append(" is not null and octet_length(t.").append(value.ivColumn).append(") = ")
							.append(CryptoUtil.LEGACY_VALUE_IV_LENGTH).append(")");
				}
				if (what.hashes) {
					Iterator<Hash> it = value.hashes.iterator();
					while (it.hasNext()) {
						// a null hash does not meet it
						result.append(" or (t.").append(value.column).append(" is not null and ")
								.append(SearchHashColumn.getLegacySql("t." + it.next().column.getColumnName())).append(")");
					}
				}
			}
			return result.append(")").toString();
		}

		private String getIdsSql(Step what) {
			return "select t.id from " + name + " t where " + getLegacyCondition(what) + " order by t.id";
		}

		private String getSelectSql(Step what) {
			StringBuilder result = new StringBuilder("select t.id, ").append(departmentSql);
			Iterator<Value> it = values.iterator();
			while (it.hasNext()) {
				Value value = it.next();
				result.append(", t.").append(value.column).append(", t.").append(value.ivColumn).append(", ")
						.append(value.md5Column != null ? "t." + value.md5Column : "null");
				Iterator<Hash> hashesIt = value.hashes.iterator();
				while (hashesIt.hasNext()) {
					result.append(", t.").append(hashesIt.next().column.getColumnName());
				}
			}
			return result.append(" from ").append(name).append(" t where t.id between ? and ? and ").append(getLegacyCondition(what))
					.append(" order by t.id for no key update of t skip locked").toString();
		}

		private String getUpdateSql(Step what) {
			ArrayList<String> columns = new ArrayList<String>();
			Iterator<Value> it = values.iterator();
			while (it.hasNext()) {
				Value value = it.next();
				if (what.values) {
					columns.add(value.column);
					columns.add(value.ivColumn);
				}
				if (what.hashes) {
					Iterator<Hash> hashesIt = value.hashes.iterator();
					while (hashesIt.hasNext()) {
						columns.add(hashesIt.next().column.getColumnName());
					}
				}
			}
			return "update " + name + " set " + String.join(" = ?, ", columns) + " = ? where id = ?";
		}
	}

	/**
	 * What of a table is stored again.
	 */
	private static final class Step {

		private final boolean values;
		private final boolean hashes;

		private Step(boolean values, boolean hashes) {
			this.values = values;
			this.hashes = hashes;
		}
	}

	/**
	 * A decrypted value and the key that opened it.
	 */
	private static final class OpenedValue {

		private final SecretKey key;
		private final byte[] plainText;

		private OpenedValue(SecretKey key, byte[] plainText) {
			this.key = key;
			this.plainText = plainText;
		}
	}

	private static final class TableResult {

		private final AtomicLong rows = new AtomicLong();
		private final AtomicLong read = new AtomicLong();
		private final AtomicLong updated = new AtomicLong();
		// of these, rows with another value that was left
		private final AtomicLong incomplete = new AtomicLong();
		private final AtomicLong unreadable = new AtomicLong();
		private final AtomicLong failedRows = new AtomicLong();
		private final AtomicLong chunks = new AtomicLong();

		private long getLeft() {
			return rows.get() - updated.get() + incomplete.get();
		}
	}

	private static final int CHUNK_SIZE = 1000;
	private static final int IMAGE_CHUNK_SIZE = 100;
	private static final int FILE_CHUNK_SIZE = 5;
	private static final int ID_FETCH_SIZE = 10000;
	private static final int PROGRESS_CHUNKS = 200;
	// the key of the proband's department, also after a move of the proband to another one:
	private static final String PROBAND_DEPARTMENT = "(select p.department_fk from proband p where p.id = t.proband_fk)";
	private static final String PARTICULARS_DEPARTMENT = "(select p.department_fk from proband p where p.person_particulars_fk = t.id)";
	// the key of the department the user had at that time, most often the one of today:
	private static final String USER_DEPARTMENT = "(select u.department_fk from users u where u.id = t.modified_user_fk)";
	static final List<ValueTable> TABLES = Collections.unmodifiableList(Arrays.asList(
			new ValueTable("journal_entry", USER_DEPARTMENT, CHUNK_SIZE, false,
					value("journal_entry", "title"),
					value("journal_entry", "comment")),
			new ValueTable("proband_contact_particulars", PARTICULARS_DEPARTMENT, CHUNK_SIZE, false,
					value("proband_contact_particulars", "prefixed_title1"),
					value("proband_contact_particulars", "prefixed_title2"),
					value("proband_contact_particulars", "prefixed_title3"),
					value("proband_contact_particulars", "postpositioned_title1"),
					value("proband_contact_particulars", "postpositioned_title2"),
					value("proband_contact_particulars", "postpositioned_title3"),
					value("proband_contact_particulars", "citizenship"),
					value("proband_contact_particulars", "file_name"),
					value("proband_contact_particulars", "comment")),
			new ValueTable("proband_contact_particulars", PARTICULARS_DEPARTMENT, CHUNK_SIZE, true,
					value("proband_contact_particulars", "first_name", new Hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_FIRST_NAME_NORMALIZED, CommonUtil::normalizeFirstName)),
					value("proband_contact_particulars", "last_name", new Hash(SearchHashColumn.PROBAND_CONTACT_PARTICULARS_LAST_NAME_NORMALIZED, CommonUtil::normalizeLastName)),
					value("proband_contact_particulars", "date_of_birth")),
			new ValueTable("proband_contact_particulars", PARTICULARS_DEPARTMENT, IMAGE_CHUNK_SIZE, false, value("proband_contact_particulars", "data")),
			new ValueTable("proband_address", PROBAND_DEPARTMENT, CHUNK_SIZE, false,
					value("proband_address", "country_name"),
					value("proband_address", "province"),
					value("proband_address", "zip_code"),
					value("proband_address", "city_name"),
					value("proband_address", "street_name"),
					value("proband_address", "house_number"),
					value("proband_address", "entrance"),
					value("proband_address", "door_number"),
					value("proband_address", "care_of")),
			new ValueTable("proband_contact_detail_value", PROBAND_DEPARTMENT, CHUNK_SIZE, false,
					value("proband_contact_detail_value", "value"),
					value("proband_contact_detail_value", "comment")),
			new ValueTable("proband_tag_value", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("proband_tag_value", "value")),
			new ValueTable("proband_status_entry", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("proband_status_entry", "comment")),
			new ValueTable("medication", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("medication", "comment")),
			new ValueTable("diagnosis", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("diagnosis", "comment")),
			new ValueTable("procedure", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("procedure", "comment")),
			new ValueTable("money_transfer", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("money_transfer", "comment")),
			new ValueTable("bank_account", PROBAND_DEPARTMENT, CHUNK_SIZE, false,
					value("bank_account", "account_holder_name"),
					value("bank_account", "account_number"),
					value("bank_account", "bank_code_number"),
					value("bank_account", "iban"),
					value("bank_account", "bic"),
					value("bank_account", "bank_name")),
			new ValueTable("proband_list_status_entry", USER_DEPARTMENT, CHUNK_SIZE, false, value("proband_list_status_entry", "reason")),
			new ValueTable("file", PROBAND_DEPARTMENT, CHUNK_SIZE, false,
					value("file", "title"),
					value("file", "comment"),
					value("file", "file_name")),
			// only the files stored in the database: the column is empty for an external file
			new ValueTable("file", PROBAND_DEPARTMENT, FILE_CHUNK_SIZE, false, new Value("data", "data_iv", "md5")),
			new ValueTable("job", USER_DEPARTMENT, CHUNK_SIZE, false, value("job", "file_name"))));

	/**
	 * A serialized value with its search hash, if it has one.
	 */
	private static Value value(String table, String name, Hash... furtherHashes) {
		ArrayList<Hash> hashes = new ArrayList<Hash>();
		SearchHashColumn hashColumn = SearchHashColumn.fromColumn(table, name + "_hash");
		if (hashColumn != null) {
			hashes.add(new Hash(hashColumn, null));
		}
		hashes.addAll(Arrays.asList(furtherHashes));
		return new Value("encrypted_" + name, name + "_iv", null, hashes.toArray(new Hash[0]));
	}

	/**
	 * A value in AES-GCM, with the key that opens it.
	 *
	 * @param first the key to try first, null if unknown
	 * @param md5   the MD5 of the content, null for a serialized value
	 * @return null if none of the keys opens the value
	 * @throws InvalidClassException the value has a type that is not stored encrypted
	 */
	static CipherText upgradeValue(byte[] iv, byte[] encrypted, String md5, SecretKey first, Iterable<SecretKey> keys) throws Exception {
		OpenedValue value = openValue(iv, encrypted, md5, first, keys);
		return value != null ? encryptValue(value) : null;
	}

	private static OpenedValue openValue(byte[] iv, byte[] encrypted, String md5, SecretKey first, Iterable<SecretKey> keys) throws Exception {
		OpenedValue result = first != null ? openValue(iv, encrypted, md5, first) : null;
		Iterator<SecretKey> it = keys.iterator();
		while (result == null && it.hasNext()) {
			SecretKey key = it.next();
			if (key != first) {
				result = openValue(iv, encrypted, md5, key);
			}
		}
		return result;
	}

	private static OpenedValue openValue(byte[] iv, byte[] encrypted, String md5, SecretKey key) throws Exception {
		try {
			byte[] plainText = CryptoUtil.decrypt(iv, key, encrypted);
			// one wrong key in 256 gives a valid padding, so the content has to be right as well:
			if (md5 != null) {
				CryptoUtil.verifyMD5(plainText, md5);
			} else {
				CryptoUtil.deserializeValue(plainText);
			}
			return new OpenedValue(key, plainText);
		} catch (InvalidClassException e) {
			throw e;
		} catch (GeneralSecurityException | IOException | ClassNotFoundException e) {
			return null;
		}
	}

	private static CipherText encryptValue(OpenedValue value) throws Exception {
		CipherText result = CryptoUtil.encrypt(value.key, value.plainText);
		if (!Arrays.equals(value.plainText, CryptoUtil.decrypt(result.getIv(), value.key, result.getCipherText()))) {
			throw new IllegalStateException("value cannot be read after the upgrade");
		}
		return result;
	}

	@Autowired
	private DataSource dataSource;
	private JobOutput jobOutput;

	public EncryptedValueUpgrader() {
	}

	/**
	 * @param departmentKeys the keys of the departments by department id. The values of other departments are left
	 * @return the number of rows stored again
	 */
	public long upgrade(Map<Long, SecretKey> departmentKeys, ExecutorService executor) throws Exception {
		long updated = 0l;
		long left = 0l;
		String signed = "";
		// without the setting there is nothing to store instead, and no search
		boolean hashes = CryptoUtil.isHashForSearch();
		if (!hashes) {
			jobOutput.println("search hashes: left as they are, " + SettingCodes.HASH_FOR_SEARCH + " is off");
		}
		Iterator<ValueTable> it = TABLES.iterator();
		while (it.hasNext()) {
			ValueTable table = it.next();
			Step what = new Step(true, hashes);
			if (table.signed) {
				String reason = getSignedReason(EnumSet.of(EcrfSignature.MODULE, TrialSignature.MODULE), getCiphertextSignatures());
				if (reason != null) {
					jobOutput.println(table.getLabel() + ": values left as they are" + (hashes ? ", only their search hashes are stored again: " : ": ") + reason);
					signed = ", without the values of " + table.getLabel();
					what = new Step(false, hashes);
				}
			}
			TableResult result = upgradeTable(table, what, departmentKeys, executor);
			updated += result.updated.get();
			left += result.getLeft();
		}
		jobOutput.println("encrypted values and search hashes: " + updated + " rows updated, " + left + " rows left" + signed);
		return updated;
	}

	/**
	 * Why the values signatures are made of have to stay as they are. As long as new signatures are made of them as well,
	 * no check of the existing ones is enough: somebody may sign while a row is stored again, or sign the values from
	 * before, which the application still has in its cache.
	 *
	 * @param currentModules     the modules of new signatures
	 * @param existingSignatures the signatures made of the values, null if there are none
	 * @return null if they can be stored again
	 */
	static String getSignedReason(Set<SignatureModule> currentModules, String existingSignatures) {
		if (existingSignatures != null) {
			return "there are signatures made of these encrypted values: " + existingSignatures;
		}
		if (!Collections.disjoint(currentModules, EntitySignature.CIPHERTEXT_MODULES)) {
			return "new signatures are made of these encrypted values";
		}
		return null;
	}

	/**
	 * @return the number of signatures by module, null if there are none
	 */
	private String getCiphertextSignatures() throws SQLException {
		StringBuilder modules = new StringBuilder();
		Iterator<SignatureModule> it = EntitySignature.CIPHERTEXT_MODULES.iterator();
		while (it.hasNext()) {
			modules.append(modules.length() > 0 ? ", '" : "'").append(it.next().name()).append("'");
		}
		StringBuilder result = new StringBuilder();
		try (Connection connection = dataSource.getConnection();
				Statement statement = connection.createStatement();
				ResultSet rows = statement.executeQuery("select module, count(*) from signature where module in (" + modules + ") group by module order by module")) {
			while (rows.next()) {
				result.append(result.length() > 0 ? ", " : "").append(rows.getLong(2)).append(" ").append(rows.getString(1));
			}
		}
		return result.length() > 0 ? result.toString() : null;
	}

	private TableResult upgradeTable(ValueTable table, Step what, Map<Long, SecretKey> departmentKeys, ExecutorService executor) throws Exception {
		long start = System.currentTimeMillis();
		TableResult result = new TableResult();
		// first id, last id and rows of each chunk
		ArrayList<long[]> chunks = getChunks(table, what, result);
		if (chunks.isEmpty()) {
			jobOutput.println(table.getLabel() + ": nothing to do");
			return result;
		}
		jobOutput.println(table.getLabel() + ": " + result.rows.get() + " rows");
		ArrayList<Future<?>> futures = new ArrayList<Future<?>>(chunks.size());
		Iterator<long[]> chunksIt = chunks.iterator();
		while (chunksIt.hasNext()) {
			long[] chunk = chunksIt.next();
			futures.add(executor.submit(() -> upgradeChunkInThread(table, what, chunk, chunks.size(), departmentKeys, result)));
		}
		Iterator<Future<?>> futuresIt = futures.iterator();
		while (futuresIt.hasNext()) {
			try {
				futuresIt.next().get();
			} catch (ExecutionException e) {
				if (e.getCause() instanceof Error) {
					throw (Error) e.getCause();
				}
				throw (Exception) e.getCause();
			}
		}
		StringBuilder left = new StringBuilder();
		if (result.unreadable.get() > 0l) {
			left.append(", ").append(result.unreadable.get()).append(" values no department key at hand opens");
		}
		if (result.failedRows.get() > 0l) {
			left.append(", ").append(result.failedRows.get()).append(" rows failed");
		}
		long busy = result.rows.get() - result.failedRows.get() - result.read.get();
		if (busy > 0l) {
			left.append(", ").append(busy).append(" rows in use or changed meanwhile");
		}
		jobOutput.println(table.name + ": " + result.updated.get() + " rows updated in " + (System.currentTimeMillis() - start) / 1000l + " s, "
				+ result.getLeft() + " rows left" + left);
		return result;
	}

	private ArrayList<long[]> getChunks(ValueTable table, Step what, TableResult result) throws SQLException {
		ArrayList<long[]> chunks = new ArrayList<long[]>();
		try (Connection connection = dataSource.getConnection()) {
			boolean autoCommit = connection.getAutoCommit();
			// or the driver reads all rows at once
			connection.setAutoCommit(false);
			try (Statement statement = connection.createStatement()) {
				statement.setFetchSize(ID_FETCH_SIZE);
				try (ResultSet ids = statement.executeQuery(table.getIdsSql(what))) {
					long[] chunk = null;
					while (ids.next()) {
						long id = ids.getLong(1);
						if (result.rows.getAndIncrement() % table.chunkSize == 0l) {
							chunk = new long[] { id, id, 0l };
							chunks.add(chunk);
						}
						chunk[1] = id;
						chunk[2]++;
					}
				}
			} finally {
				connection.rollback();
				connection.setAutoCommit(autoCommit);
			}
		}
		return chunks;
	}

	private void upgradeChunkInThread(ValueTable table, Step what, long[] chunk, int chunkCount, Map<Long, SecretKey> departmentKeys,
			TableResult result) {
		JobOutput.setLinePrefixThreadNumber(JobOutput.getCurrentThreadNumber());
		try {
			upgradeChunk(table, what, chunk[0], chunk[1], departmentKeys, result);
		} catch (Exception e) {
			// rolled back: the rows stay as they were, the others go on
			result.failedRows.addAndGet(chunk[2]);
			jobOutput.println(table.name + " id " + chunk[0] + " to " + chunk[1] + ": not upgraded: " + JobOutput.getErrorText(e));
		} finally {
			long chunks = result.chunks.incrementAndGet();
			if (chunks % PROGRESS_CHUNKS == 0l) {
				jobOutput.println(table.name + ": " + chunks + " of " + chunkCount + " chunks, " + result.updated.get() + " rows updated");
			}
			JobOutput.clearLinePrefixThreadNumber();
		}
	}

	private void upgradeChunk(ValueTable table, Step what, long firstId, long lastId, Map<Long, SecretKey> departmentKeys, TableResult result) throws Exception {
		try (Connection connection = dataSource.getConnection()) {
			boolean autoCommit = connection.getAutoCommit();
			connection.setAutoCommit(false);
			boolean committed = false;
			try {
				long[] counts = upgradeChunk(connection, table, what, firstId, lastId, departmentKeys);
				connection.commit();
				committed = true;
				result.updated.addAndGet(counts[0]);
				result.unreadable.addAndGet(counts[1]);
				result.read.addAndGet(counts[2]);
				result.incomplete.addAndGet(counts[3]);
			} finally {
				if (!committed) {
					connection.rollback();
				}
				connection.setAutoCommit(autoCommit);
			}
		}
	}

	/**
	 * @return the rows updated, the values not opened, the rows read and the rows updated in part
	 */
	private long[] upgradeChunk(Connection connection, ValueTable table, Step what, long firstId, long lastId, Map<Long, SecretKey> departmentKeys)
			throws Exception {
		long[] counts = new long[] { 0l, 0l, 0l, 0l };
		try (PreparedStatement select = connection.prepareStatement(table.getSelectSql(what));
				PreparedStatement update = connection.prepareStatement(table.getUpdateSql(what))) {
			select.setLong(1, firstId);
			select.setLong(2, lastId);
			try (ResultSet rows = select.executeQuery()) {
				while (rows.next()) {
					counts[2]++;
					long id = rows.getLong(1);
					SecretKey departmentKey = departmentKeys.get(rows.getLong(2));
					boolean updated = false;
					long unreadable = counts[1];
					int column = 3;
					int parameter = 1;
					Iterator<Value> valuesIt = table.values.iterator();
					while (valuesIt.hasNext()) {
						Value value = valuesIt.next();
						byte[] encrypted = rows.getBytes(column++);
						byte[] iv = rows.getBytes(column++);
						String md5 = rows.getString(column++);
						byte[][] hashes = new byte[value.hashes.size()][];
						boolean legacyValue = what.values && encrypted != null && CryptoUtil.isLegacyValue(iv);
						boolean legacyHashes = false;
						for (int i = 0; i < hashes.length; i++) {
							hashes[i] = rows.getBytes(column++);
							legacyHashes |= what.hashes && encrypted != null && CryptoUtil.isLegacySearchHash(hashes[i]);
						}
						if (legacyValue || legacyHashes) {
							OpenedValue opened = null;
							try {
								opened = openValue(iv, encrypted, md5, departmentKey, departmentKeys.values());
							} catch (InvalidClassException e) {
								jobOutput.println(table.name + " id " + id + ", " + value.column + ": unexpected type: " + e.getMessage());
							}
							if (opened != null) {
								if (legacyValue) {
									CipherText cipherText = encryptValue(opened);
									encrypted = cipherText.getCipherText();
									iv = cipherText.getIv();
								}
								for (int i = 0; i < hashes.length; i++) {
									if (what.hashes && CryptoUtil.isLegacySearchHash(hashes[i])) {
										hashes[i] = value.hashes.get(i).getHash(opened.key, opened.plainText);
									}
								}
								updated = true;
							} else {
								counts[1]++;
							}
						}
						if (what.values) {
							update.setBytes(parameter++, encrypted);
							update.setBytes(parameter++, iv);
						}
						if (what.hashes) {
							for (int i = 0; i < hashes.length; i++) {
								update.setBytes(parameter++, hashes[i]);
							}
						}
					}
					if (updated) {
						update.setLong(parameter, id);
						update.addBatch();
						counts[0]++;
						if (counts[1] > unreadable) {
							counts[3]++;
						}
					}
				}
			}
			if (counts[0] > 0l) {
				update.executeBatch();
			}
		}
		return counts;
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
