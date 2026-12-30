// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.regex.Pattern;

import org.hibernate.Hibernate;
import org.hibernate.SessionFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.persister.entity.EntityPersister;
import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldSelectionSetValueDao;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.ProbandDao;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The columns with the content of files and images (&lt;property lazy="true"&gt;) are not read with their record, but when asked for. Without the enhanced classes of the build
 * (LazyPropertyEnhancer) Hibernate reads them each time, without an error. Runs with the finder tests, as it needs their database; it has no snapshot and removes its rows.
 */
public class LazyPropertyTest {

	private static final long ID = 9999003;
	private static final String NAME = "lazy property test";
	private static final byte[] DATA = { 1, 2, 3 };
	private static final Pattern DATA_COLUMN = Pattern.compile("\\.DATA\\b", Pattern.CASE_INSENSITIVE);
	private static final int LAZY_ENTITIES = 10;

	private static void execute(String sql, Object... parameters) throws Exception {
		try (Connection connection = FinderDatabase.openConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
			for (int i = 0; i < parameters.length; i++) {
				statement.setObject(i + 1, parameters[i]);
			}
			statement.executeUpdate();
		}
	}

	private static <T> T inTransaction(Callable<T> call) throws Exception {
		return new TransactionTemplate(FinderTestBase.getBean(PlatformTransactionManager.class)).execute(status -> {
			try {
				return call.call();
			} catch (Exception e) {
				throw new IllegalStateException(e);
			}
		});
	}

	private static long countDataStatements(Callable<?> call) throws Exception {
		SqlRecorder.start();
		List<SqlRecorder.Execution> executions;
		try {
			call.call();
		} finally {
			executions = SqlRecorder.stop();
		}
		return executions.stream().filter(execution -> DATA_COLUMN.matcher(execution.getSql()).find()).count();
	}

	@BeforeMethod
	public void createRows() throws Exception {
		// loads the dataset first, which removes other rows:
		FinderTestBase.getDao(InputFieldDao.class);
		// the values the table wants, like in the rows of the dataset
		execute("insert into input_field select (jsonb_populate_record(f, jsonb_build_object('id', ?::bigint, 'name_l10n_key', ?::text))).* from input_field f where id = ?", ID, NAME,
				FinderDataset.FIELD_TEXT);
		execute("update input_field set data = ? where id = ?", DATA, ID);
		execute("insert into input_field_selection_set_value select (jsonb_populate_record(v, jsonb_build_object('id', ?::bigint, 'field_fk', ?::bigint))).*"
				+ " from input_field_selection_set_value v order by id limit 1", ID, ID);
		FinderTestBase.getBean(SessionFactory.class).getCache().evictAllRegions();
	}

	@AfterMethod(alwaysRun = true)
	public void removeRows() throws Exception {
		execute("delete from input_field_selection_set_value where id = ?", ID);
		execute("delete from input_field where id = ?", ID);
	}

	@Test
	public void testLoadedWhenAskedFor() throws Exception {
		InputFieldDao dao = FinderTestBase.getDao(InputFieldDao.class);
		inTransaction(() -> {
			InputField[] field = new InputField[1];
			Assert.assertEquals(countDataStatements(() -> field[0] = dao.load(ID)), 0);
			Assert.assertEquals(field[0].getNameL10nKey(), NAME);
			Assert.assertEquals(countDataStatements(() -> field[0].getData()), 1);
			Assert.assertEquals(field[0].getData(), DATA);
			return null;
		});
	}

	@Test
	public void testNotReadWithList() throws Exception {
		InputFieldDao dao = FinderTestBase.getDao(InputFieldDao.class);
		inTransaction(() -> {
			Assert.assertEquals(countDataStatements(() -> Integer.valueOf(dao.loadAll().size())), 0);
			return null;
		});
	}

	@Test
	public void testReference() throws Exception {
		InputFieldSelectionSetValueDao dao = FinderTestBase.getDao(InputFieldSelectionSetValueDao.class);
		inTransaction(() -> {
			InputField field = dao.load(ID).getField();
			Assert.assertEquals(field.getId(), Long.valueOf(ID));
			// a field that is not enhanced would be null here:
			Assert.assertEquals(field.getNameL10nKey(), NAME);
			Assert.assertNotNull(field.getFieldType());
			Assert.assertNotNull(field.getModifiedUser());
			Assert.assertEquals(field.getSelectionSetValues().size(), 1);
			Assert.assertEquals(field.getData(), DATA);
			return null;
		});
	}

	/**
	 * The contact details of all probands with one statement, and complete when the session is closed.
	 */
	@Test
	public void testReadInBatches() throws Exception {
		ProbandDao dao = FinderTestBase.getDao(ProbandDao.class);
		List<Proband> probands = new ArrayList<Proband>();
		SqlRecorder.start();
		List<SqlRecorder.Execution> executions;
		try {
			inTransaction(() -> probands.addAll(dao.loadAll()));
		} finally {
			executions = SqlRecorder.stop();
		}
		Assert.assertEquals(executions.stream().filter(execution -> execution.getSql().contains("PROBAND_CONTACT_PARTICULARS")).count(), 1);
		int count = 0;
		for (Proband proband : probands) {
			if (proband.getPersonParticulars() != null) {
				Assert.assertTrue(Hibernate.isInitialized(proband.getPersonParticulars()));
				Assert.assertNotNull(proband.getPersonParticulars().getGender());
				count++;
			}
		}
		Assert.assertTrue(count > 1);
	}

	@Test
	public void testKeptByUpdate() throws Exception {
		InputFieldDao dao = FinderTestBase.getDao(InputFieldDao.class);
		inTransaction(() -> {
			dao.load(ID).setExternalId("changed");
			return null;
		});
		inTransaction(() -> {
			Assert.assertEquals(dao.load(ID).getExternalId(), "changed");
			Assert.assertEquals(dao.load(ID).getData(), DATA);
			dao.load(ID).setData(new byte[] { 4 });
			return null;
		});
		inTransaction(() -> {
			Assert.assertEquals(dao.load(ID).getExternalId(), "changed");
			Assert.assertEquals(dao.load(ID).getData(), new byte[] { 4 });
			return null;
		});
	}

	@Test
	public void testAllEntitiesWithLazyPropertyAreEnhanced() throws Exception {
		int count = 0;
		List<EntityPersister> persisters = new ArrayList<EntityPersister>();
		((SessionFactoryImplementor) FinderTestBase.getBean(SessionFactory.class)).getMappingMetamodel().forEachEntityDescriptor(persisters::add);
		for (EntityPersister persister : persisters) {
			if (persister.hasLazyProperties()) {
				Assert.assertTrue(persister.getBytecodeEnhancementMetadata().isEnhancedForLazyLoading(), persister.getEntityName());
				count++;
			}
		}
		// Hibernate does not call a property lazy if the class is not enhanced
		Assert.assertEquals(count, LAZY_ENTITIES);
	}
}
