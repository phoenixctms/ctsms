// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Random;

import org.phoenixctms.ctsms.domain.ProbandDao;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * The columns with the photo and the comments of subjects can hold long values: an index on one of them could not (about 2.7 kB). An attribute of the model gets a unique
 * constraint if "is unique" is not unticked. Runs with the finder tests, as it needs their database; it has no snapshot and changes nothing.
 */
public class LongValueTest {

	private static final int LENGTH = 200000;

	@DataProvider
	public Object[][] columns() {
		return new Object[][] {
				{ "proband_contact_particulars", "encrypted_data" },
				{ "proband_contact_particulars", "encrypted_file_name" },
				{ "proband_contact_particulars", "encrypted_comment" },
				{ "proband_contact_detail_value", "encrypted_comment" },
				{ "proband_status_entry", "encrypted_comment" },
				{ "proband_list_status_entry", "encrypted_reason" },
				{ "diagnosis", "encrypted_comment" },
				{ "medication", "encrypted_comment" },
				{ "procedure", "encrypted_comment" },
				{ "money_transfer", "encrypted_comment" },
				{ "journal_entry", "encrypted_comment" },
				{ "file", "encrypted_comment" },
		};
	}

	@Test(dataProvider = "columns")
	public void testLongValue(String table, String column) throws Exception {
		// loads the dataset first:
		FinderTestBase.getDao(ProbandDao.class);
		// like an encrypted value: it cannot be compressed
		byte[] value = new byte[LENGTH];
		new Random(1).nextBytes(value);
		try (Connection connection = FinderDatabase.openConnection()) {
			connection.setAutoCommit(false);
			try (PreparedStatement statement = connection.prepareStatement("update " + table + " set " + column + " = ? where id = (select min(id) from " + table + ")")) {
				statement.setBytes(1, value);
				Assert.assertEquals(statement.executeUpdate(), 1);
			} finally {
				connection.rollback();
			}
		}
	}
}
