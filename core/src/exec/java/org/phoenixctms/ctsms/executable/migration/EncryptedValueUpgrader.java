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
import org.phoenixctms.ctsms.security.TrialSignature;
import org.phoenixctms.ctsms.util.JobOutput;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Stores the encrypted values of the database, which are AES-CBC from before AES-GCM, in AES-GCM (see
 * CryptoUtil.encryptValue). A step of {@link CryptoVersionUpgrader}, which has the department keys.
 * <p>
 * The serialized value stays the same byte by byte, so its search hash stays valid. Not touched: external files, the
 * files of jobs and the stored mass mail messages (large, and still readable), and the values signatures are made of as
 * long as there are such signatures, or new ones are made that way (see {@link EntitySignature#CIPHERTEXT_MODULES}).
 * <p>
 * Works on the columns and not on the entities: an entity update writes the row as a whole, and the pages of a table are
 * read by offset, too slow for the journal. Each chunk of rows is a transaction of its own. Its rows are locked, and rows
 * somebody else has locked are left for the next run, so it can run while the system is in use: it never waits for a
 * lock, and what it writes was read under the lock.
 */
public class EncryptedValueUpgrader {

	/**
	 * An encrypted column and its IV.
	 */
	static final class Value {

		final String column;
		final String ivColumn;
		// the MD5 of the content, if the content is encrypted as it is and not as a serialized value
		final String md5Column;

		private Value(String column, String ivColumn, String md5Column) {
			this.column = column;
			this.ivColumn = ivColumn;
			this.md5Column = md5Column;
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

		private String getLegacyCondition() {
			StringBuilder result = new StringBuilder("(");
			for (int i = 0; i < values.size(); i++) {
				Value value = values.get(i);
				result.append(i > 0 ? " or " : "").append("(t.").append(value.column).append(" is not null and octet_length(t.").append(value.ivColumn).append(") = ")
						.append(CryptoUtil.LEGACY_VALUE_IV_LENGTH).append(")");
			}
			return result.append(")").toString();
		}

		private String getIdsSql() {
			return "select t.id from " + name + " t where " + getLegacyCondition() + " order by t.id";
		}

		private String getSelectSql() {
			StringBuilder result = new StringBuilder("select t.id, ").append(departmentSql);
			Iterator<Value> it = values.iterator();
			while (it.hasNext()) {
				Value value = it.next();
				result.append(", t.").append(value.column).append(", t.").append(value.ivColumn).append(", ")
						.append(value.md5Column != null ? "t." + value.md5Column : "null");
			}
			return result.append(" from ").append(name).append(" t where t.id between ? and ? and ").append(getLegacyCondition())
					.append(" order by t.id for no key update of t skip locked").toString();
		}

		private String getUpdateSql() {
			StringBuilder result = new StringBuilder("update ").append(name).append(" set ");
			for (int i = 0; i < values.size(); i++) {
				result.append(i > 0 ? ", " : "").append(values.get(i).column).append(" = ?, ").append(values.get(i).ivColumn).append(" = ?");
			}
			return result.append(" where id = ?").toString();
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
			new ValueTable("journal_entry", USER_DEPARTMENT, CHUNK_SIZE, false, value("title"), value("comment")),
			new ValueTable("proband_contact_particulars", PARTICULARS_DEPARTMENT, CHUNK_SIZE, false, value("prefixed_title1"), value("prefixed_title2"),
					value("prefixed_title3"), value("postpositioned_title1"), value("postpositioned_title2"), value("postpositioned_title3"), value("citizenship"),
					value("file_name"), value("comment")),
			new ValueTable("proband_contact_particulars", PARTICULARS_DEPARTMENT, CHUNK_SIZE, true, value("first_name"), value("last_name"), value("date_of_birth")),
			new ValueTable("proband_contact_particulars", PARTICULARS_DEPARTMENT, IMAGE_CHUNK_SIZE, false, value("data")),
			new ValueTable("proband_address", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("country_name"), value("province"), value("zip_code"), value("city_name"),
					value("street_name"), value("house_number"), value("entrance"), value("door_number"), value("care_of")),
			new ValueTable("proband_contact_detail_value", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("value"), value("comment")),
			new ValueTable("proband_tag_value", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("value")),
			new ValueTable("proband_status_entry", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("comment")),
			new ValueTable("medication", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("comment")),
			new ValueTable("diagnosis", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("comment")),
			new ValueTable("procedure", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("comment")),
			new ValueTable("money_transfer", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("comment")),
			new ValueTable("bank_account", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("account_holder_name"), value("account_number"), value("bank_code_number"),
					value("iban"), value("bic"), value("bank_name")),
			new ValueTable("proband_list_status_entry", USER_DEPARTMENT, CHUNK_SIZE, false, value("reason")),
			new ValueTable("file", PROBAND_DEPARTMENT, CHUNK_SIZE, false, value("title"), value("comment"), value("file_name")),
			// only the files stored in the database: the column is empty for an external file
			new ValueTable("file", PROBAND_DEPARTMENT, FILE_CHUNK_SIZE, false, new Value("data", "data_iv", "md5")),
			new ValueTable("job", USER_DEPARTMENT, CHUNK_SIZE, false, value("file_name"))));

	private static Value value(String name) {
		return new Value("encrypted_" + name, name + "_iv", null);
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
		CipherText result = first != null ? upgradeValue(iv, encrypted, md5, first) : null;
		Iterator<SecretKey> it = keys.iterator();
		while (result == null && it.hasNext()) {
			SecretKey key = it.next();
			if (key != first) {
				result = upgradeValue(iv, encrypted, md5, key);
			}
		}
		return result;
	}

	private static CipherText upgradeValue(byte[] iv, byte[] encrypted, String md5, SecretKey key) throws Exception {
		byte[] plainText;
		try {
			plainText = CryptoUtil.decrypt(iv, key, encrypted);
			// one wrong key in 256 gives a valid padding, so the content has to be right as well:
			if (md5 != null) {
				CryptoUtil.verifyMD5(plainText, md5);
			} else {
				CryptoUtil.deserializeValue(plainText);
			}
		} catch (InvalidClassException e) {
			throw e;
		} catch (GeneralSecurityException | IOException | ClassNotFoundException e) {
			return null;
		}
		CipherText result = CryptoUtil.encrypt(key, plainText);
		if (!Arrays.equals(plainText, CryptoUtil.decrypt(result.getIv(), key, result.getCipherText()))) {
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
		Iterator<ValueTable> it = TABLES.iterator();
		while (it.hasNext()) {
			ValueTable table = it.next();
			if (table.signed) {
				String reason = getSignedReason(EnumSet.of(EcrfSignature.MODULE, TrialSignature.MODULE), getCiphertextSignatures());
				if (reason != null) {
					jobOutput.println(table.getLabel() + ": left as they are, " + reason);
					signed = ", without " + table.getLabel();
					continue;
				}
			}
			TableResult result = upgradeTable(table, departmentKeys, executor);
			updated += result.updated.get();
			left += result.getLeft();
		}
		jobOutput.println("encrypted values: " + updated + " rows updated, " + left + " rows left" + signed);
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

	private TableResult upgradeTable(ValueTable table, Map<Long, SecretKey> departmentKeys, ExecutorService executor) throws Exception {
		long start = System.currentTimeMillis();
		TableResult result = new TableResult();
		// first id, last id and rows of each chunk
		ArrayList<long[]> chunks = getChunks(table, result);
		if (chunks.isEmpty()) {
			jobOutput.println(table.getLabel() + ": nothing to do");
			return result;
		}
		jobOutput.println(table.getLabel() + ": " + result.rows.get() + " rows");
		ArrayList<Future<?>> futures = new ArrayList<Future<?>>(chunks.size());
		Iterator<long[]> chunksIt = chunks.iterator();
		while (chunksIt.hasNext()) {
			long[] chunk = chunksIt.next();
			futures.add(executor.submit(() -> upgradeChunkInThread(table, chunk, chunks.size(), departmentKeys, result)));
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

	private ArrayList<long[]> getChunks(ValueTable table, TableResult result) throws SQLException {
		ArrayList<long[]> chunks = new ArrayList<long[]>();
		try (Connection connection = dataSource.getConnection()) {
			boolean autoCommit = connection.getAutoCommit();
			// or the driver reads all rows at once
			connection.setAutoCommit(false);
			try (Statement statement = connection.createStatement()) {
				statement.setFetchSize(ID_FETCH_SIZE);
				try (ResultSet ids = statement.executeQuery(table.getIdsSql())) {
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

	private void upgradeChunkInThread(ValueTable table, long[] chunk, int chunkCount, Map<Long, SecretKey> departmentKeys, TableResult result) {
		JobOutput.setLinePrefixThreadNumber(JobOutput.getCurrentThreadNumber());
		try {
			upgradeChunk(table, chunk[0], chunk[1], departmentKeys, result);
		} catch (Exception e) {
			// rolled back: the rows stay as they were, the others go on
			result.failedRows.addAndGet(chunk[2]);
			jobOutput.println(table.name + " id " + chunk[0] + " to " + chunk[1] + ": not upgraded: " + e);
		} finally {
			long chunks = result.chunks.incrementAndGet();
			if (chunks % PROGRESS_CHUNKS == 0l) {
				jobOutput.println(table.name + ": " + chunks + " of " + chunkCount + " chunks, " + result.updated.get() + " rows updated");
			}
			JobOutput.clearLinePrefixThreadNumber();
		}
	}

	private void upgradeChunk(ValueTable table, long firstId, long lastId, Map<Long, SecretKey> departmentKeys, TableResult result) throws Exception {
		try (Connection connection = dataSource.getConnection()) {
			boolean autoCommit = connection.getAutoCommit();
			connection.setAutoCommit(false);
			boolean committed = false;
			try {
				long[] counts = upgradeChunk(connection, table, firstId, lastId, departmentKeys);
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
	private long[] upgradeChunk(Connection connection, ValueTable table, long firstId, long lastId, Map<Long, SecretKey> departmentKeys) throws Exception {
		long[] counts = new long[] { 0l, 0l, 0l, 0l };
		try (PreparedStatement select = connection.prepareStatement(table.getSelectSql());
				PreparedStatement update = connection.prepareStatement(table.getUpdateSql())) {
			select.setLong(1, firstId);
			select.setLong(2, lastId);
			try (ResultSet rows = select.executeQuery()) {
				while (rows.next()) {
					counts[2]++;
					long id = rows.getLong(1);
					SecretKey departmentKey = departmentKeys.get(rows.getLong(2));
					boolean updated = false;
					long unreadable = counts[1];
					for (int i = 0; i < table.values.size(); i++) {
						byte[] encrypted = rows.getBytes(3 + 3 * i);
						byte[] iv = rows.getBytes(4 + 3 * i);
						if (encrypted != null && CryptoUtil.isLegacyValue(iv)) {
							CipherText cipherText = null;
							try {
								cipherText = upgradeValue(iv, encrypted, rows.getString(5 + 3 * i), departmentKey, departmentKeys.values());
							} catch (InvalidClassException e) {
								jobOutput.println(table.name + " id " + id + ", " + table.values.get(i).column + ": unexpected type: " + e.getMessage());
							}
							if (cipherText != null) {
								encrypted = cipherText.getCipherText();
								iv = cipherText.getIv();
								updated = true;
							} else {
								counts[1]++;
							}
						}
						update.setBytes(1 + 2 * i, encrypted);
						update.setBytes(2 + 2 * i, iv);
					}
					if (updated) {
						update.setLong(1 + 2 * table.values.size(), id);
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
