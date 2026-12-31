// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.criteria;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.io.File;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.hibernate.QueryException;
import org.hibernate.Session;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.type.StandardBasicTypes;
import org.hibernate.engine.spi.LoadQueryInfluencers;
import org.hibernate.query.spi.HqlInterpretation;
import org.hibernate.query.spi.QueryOptions;
import org.hibernate.query.sqm.internal.DomainParameterXref;
import org.hibernate.query.sqm.tree.select.SqmSelectStatement;
import org.hibernate.sql.ast.tree.select.SelectStatement;
import org.hibernate.type.BindableType;
import org.phoenixctms.ctsms.PostgreSQLDialect;
import org.phoenixctms.ctsms.domain.ECRF;
import org.phoenixctms.ctsms.domain.ECRFField;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryImpl;
import org.phoenixctms.ctsms.domain.ECRFFieldValueImpl;
import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.ProbandGroup;
import org.phoenixctms.ctsms.domain.ProbandGroupImpl;
import org.phoenixctms.ctsms.domain.ProbandImpl;
import org.phoenixctms.ctsms.domain.ProbandListEntryImpl;
import org.phoenixctms.ctsms.domain.ProbandListEntryTag;
import org.phoenixctms.ctsms.domain.TrialImpl;
import org.phoenixctms.ctsms.domain.VisitScheduleItem;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * The HQL of each construct of the criteria builder, and that Hibernate can translate it with the mappings of all entities. Needs no database.
 */
public class CriteriaRenderingTest {

	private static final String DOMAIN = "org.phoenixctms.ctsms.domain.";
	private static final String GROUP = " from " + DOMAIN + "ProbandGroupImpl this_";
	private static final String JOURNAL = " from " + DOMAIN + "JournalEntryImpl this_";
	private File[] mappings;
	private StandardServiceRegistry registry;
	private SessionFactoryImplementor sessionFactory;
	private Session session;

	@BeforeClass
	public void open() throws Exception {
		registry = new StandardServiceRegistryBuilder()
				.applySetting("hibernate.dialect", PostgreSQLDialect.class.getName())
				.applySetting("hibernate.temp.use_jdbc_metadata_defaults", "false")
				.applySetting("hibernate.cache.use_second_level_cache", "false")
				.build();
		MetadataSources sources = new MetadataSources(registry);
		mappings = new File(ProbandGroup.class.getResource("ProbandGroup.orm.xml").toURI()).getParentFile().listFiles((directory, name) -> name.endsWith(".orm.xml"));
		Arrays.sort(mappings);
		for (File mapping : mappings) {
			sources.addFile(mapping);
		}
		sessionFactory = (SessionFactoryImplementor) sources.buildMetadata().buildSessionFactory();
		session = sessionFactory.openSession();
	}

	@AfterClass(alwaysRun = true)
	public void close() {
		if (session != null) {
			session.close();
		}
		if (sessionFactory != null) {
			sessionFactory.close();
		}
		if (registry != null) {
			StandardServiceRegistryBuilder.destroy(registry);
		}
	}

	private String translate(String hql) {
		HqlInterpretation<Object> query = sessionFactory.getQueryEngine().interpretHql(hql, Object.class);
		SqmSelectStatement<?> statement = (SqmSelectStatement<?>) query.getSqmStatement();
		SelectStatement select = sessionFactory.getQueryEngine().getSqmTranslatorFactory()
				.createSelectTranslator(statement, QueryOptions.NONE, DomainParameterXref.from(statement), query.getParameterMetadata().createBindings(sessionFactory),
						new LoadQueryInfluencers(sessionFactory), sessionFactory.getSqlTranslationEngine(), false)
				.translate().getSqlAst();
		return sessionFactory.getJdbcServices().getJdbcEnvironment().getSqlAstTranslatorFactory().buildSelectTranslator(sessionFactory, select)
				.translate(null, QueryOptions.NONE).getSqlString();
	}

	/**
	 * @return the SQL
	 */
	private String check(Criteria criteria, String hql) {
		assertEquals(criteria.toHql(), hql);
		return translate(hql);
	}

	private Criteria groups() {
		return new Criteria(session, ProbandGroup.class);
	}

	private void checkCondition(Criterion criterion, String condition) {
		check(groups().add(criterion), "select this_" + GROUP + " where " + condition);
	}

	private void checkSqlCondition(Criterion criterion, String condition, String sqlCondition) {
		String sql = check(groups().add(criterion), "select this_" + GROUP + " where " + condition);
		assertTrue(sql.replaceAll("pgi1_\\d+", "g").endsWith(" where " + sqlCondition), sql);
	}

	private void checkProjection(Projection projection, String select) {
		check(new Criteria(session, JournalEntry.class).setProjection(projection), "select " + select);
	}

	private void checkFails(Criteria criteria, String message) {
		QueryException e = expectThrows(QueryException.class, criteria::toHql);
		assertTrue(e.getMessage().startsWith(message), e.getMessage());
	}

	@Test
	public void root() {
		check(groups(), "select this_" + GROUP);
		check(new Criteria(session, ProbandGroupImpl.class, "group"), "select group_ from " + DOMAIN + "ProbandGroupImpl group_");
		assertEquals(groups().getAlias(), "this");
		assertSame(groups().getEntityClass(), ProbandGroupImpl.class);
	}

	@Test
	public void comparisons() {
		checkCondition(Restrictions.eq("title", "a"), "this_.title = :p1");
		checkCondition(Restrictions.ne("title", "a"), "this_.title <> :p1");
		checkCondition(Restrictions.gt("id", 1L), "this_.id > :p1");
		checkCondition(Restrictions.ge("id", 1L), "this_.id >= :p1");
		checkCondition(Restrictions.lt("id", 1L), "this_.id < :p1");
		checkCondition(Restrictions.le("id", 1L), "this_.id <= :p1");
		checkCondition(Restrictions.between("id", 1L, 2L), "this_.id between :p1 and :p2");
		checkCondition(Restrictions.in("id", 1L, 2L), "this_.id in (:p1)");
		checkCondition(Restrictions.isNull("title"), "this_.title is null");
		checkCondition(Restrictions.isNotNull("trial"), "fk(this_.trial) is not null");
		checkCondition(Restrictions.idEq(1L), "this_.id = :p1");
		checkCondition(Restrictions.eqProperty("title", "this.token"), "this_.title = this_.token");
	}

	/**
	 * @param sizes of the lists the values are split into
	 */
	private void checkInList(int count, String condition, int... sizes) {
		List<Object> values = new ArrayList<Object>();
		for (long i = 0; i < count; i++) {
			values.add(i);
		}
		HqlRenderer renderer = new HqlRenderer(groups().add(Restrictions.in("id", values)).query, new EntityMetadata.Factory(sessionFactory));
		assertEquals(renderer.render(), "select this_" + GROUP + " where " + condition);
		List<Object> bound = new ArrayList<Object>();
		for (int i = 0; i < sizes.length; i++) {
			Collection<?> list = (Collection<?>) renderer.getParameters().get(i).value;
			assertEquals(list.size(), sizes[i]);
			bound.addAll(list);
		}
		assertEquals(renderer.getParameters().size(), sizes.length);
		assertEquals(new ArrayList<Object>(new LinkedHashSet<Object>(bound)), values);
	}

	@Test
	public void inLists() {
		checkInList(0, "1 = 0");
		checkCondition(Restrictions.not(Restrictions.in("id")), "not (1 = 0)");
		checkInList(1, "this_.id in (:p1)", 1);
		checkInList(64, "this_.id in (:p1)", 64);
		checkInList(65, "this_.id in (:p1)", 128);
		checkInList(128, "this_.id in (:p1)", 128);
		checkInList(1024, "this_.id in (:p1)", 1024);
		checkInList(1025, "(this_.id in (:p1) or this_.id in (:p2))", 1024, 1);
		checkInList(2500, "(this_.id in (:p1) or this_.id in (:p2) or this_.id in (:p3))", 1024, 1024, 512);
	}

	@Test
	public void junctions() {
		Criterion a = Restrictions.eq("title", "a");
		Criterion b = Restrictions.isNull("token");
		checkCondition(Restrictions.and(a, b), "(this_.title = :p1 and this_.token is null)");
		checkCondition(Restrictions.or(b, a), "(this_.token is null or this_.title = :p1)");
		checkCondition(Restrictions.disjunction().add(a).add(Restrictions.and(a, b)), "(this_.title = :p1 or (this_.title = :p2 and this_.token is null))");
		checkCondition(Restrictions.not(Restrictions.or(a, b)), "not ((this_.title = :p1 or this_.token is null))");
		checkCondition(Restrictions.disjunction(), "1 = 1");
		checkCondition(Restrictions.conjunction(), "1 = 1");
		check(groups().add(a).add(b), "select this_" + GROUP + " where this_.title = :p1 and this_.token is null");
	}

	@Test
	public void collections() {
		checkCondition(Restrictions.isEmpty("probandListEntries"), "this_.probandListEntries is empty");
		checkCondition(Restrictions.isNotEmpty("this.probandListEntries"), "this_.probandListEntries is not empty");
		checkCondition(Restrictions.sizeEq("probandListEntries", 1), "size(this_.probandListEntries) = :p1");
		checkCondition(Restrictions.sizeGt("probandListEntries", 1), "size(this_.probandListEntries) > :p1");
	}

	/**
	 * "is empty" of Hibernate 5 joins the table of the elements too.
	 */
	@Test
	public void manyToManyCollections() {
		String from = "select ecrf_ from " + DOMAIN + "ECRFImpl ecrf_ where ";
		String sql = check(new Criteria(session, ECRF.class, "ecrf").add(Restrictions.isEmpty("groups")),
				from + "not exists elements(ecrf_.groups)");
		assertTrue(sql.matches("select .* from ecrf (\\w+) where not exists\\(select 1 from ecrf_group (\\w+) where \\1\\.ID=\\2\\.ECRFS_FK\\)"), sql);
		check(new Criteria(session, ECRF.class, "ecrf").add(Restrictions.isNotEmpty("ecrf.groups")),
				from + "exists elements(ecrf_.groups)");
		// one of the outer query:
		DetachedCriteria entries = DetachedCriteria.forClass(ECRFFieldStatusEntryImpl.class, "entry").setProjection(Projections.id()).add(Restrictions.isEmpty("ecrf.groups"));
		check(new Criteria(session, ECRF.class, "ecrf").add(Subqueries.exists(entries)), from + "exists (select entry_.id from " + DOMAIN
				+ "ECRFFieldStatusEntryImpl entry_ where not exists elements(ecrf_.groups))");
	}

	/**
	 * Hibernate 5 takes "index" for the index of the collection.
	 */
	@Test
	public void collectionOfElementsWithIndex() {
		Criteria criteria = new Criteria(session, ECRFField.class, "field").addOrder(Order.asc("value.index"));
		criteria.createCriteria("fieldValues", "value", CriteriaSpecification.LEFT_JOIN, Restrictions.isNull("value.visit.id"));
		String sql = check(criteria, "select field_, value_ from " + DOMAIN + "ECRFFieldImpl field_ left join " + DOMAIN
				+ "ECRFFieldValueImpl value_ with field_.id = fk(value_.ecrfField) and fk(value_.visit) is null order by value_.index asc");
		assertTrue(sql.matches("select .* from ecrf_field (\\w+) left join ecrf_field_value (\\w+) on \\1\\.ID=\\2\\.ECRF_FIELD_FK and \\2\\.VISIT_FK is null order by \\2\\.INDEX"),
				sql);
		criteria = new Criteria(session, ECRFField.class, "field");
		criteria.createCriteria("fieldValues", "value");
		check(criteria, "select field_, value_ from " + DOMAIN + "ECRFFieldImpl field_ inner join " + DOMAIN + "ECRFFieldValueImpl value_ with field_.id = fk(value_.ecrfField)");
	}

	@Test
	public void patterns() {
		checkSqlCondition(Restrictions.like("title", "a", MatchMode.START), "sql_restriction('? like ?', this_.title, :p1) = true", "(g.TITLE like ?)=true");
		checkSqlCondition(Restrictions.ilike("title", "a", MatchMode.ANYWHERE), "sql_restriction('? ilike ?', this_.title, :p1) = true", "(g.TITLE ilike ?)=true");
		assertEquals(MatchMode.EXACT.toMatchString("a"), "a");
		assertEquals(MatchMode.START.toMatchString("a"), "a%");
		assertEquals(MatchMode.END.toMatchString("a"), "%a");
		assertEquals(MatchMode.ANYWHERE.toMatchString("a"), "%a%");
		// the value in lower case:
		HqlRenderer renderer = new HqlRenderer(groups().add(Restrictions.ilike("title", "aB", MatchMode.END)).query, new EntityMetadata.Factory(sessionFactory));
		renderer.render();
		assertEquals(renderer.getParameters().get(0).value, "%ab");
	}

	@Test
	public void sqlConditions() {
		checkSqlCondition(Restrictions.sqlRestriction("1 <> 1"), "sql_restriction('1 <> 1') = true", "(1 <> 1)=true");
		// columns become paths, in the order of the text:
		checkSqlCondition(
				Restrictions.sqlRestriction("lower(concat((select t.name from trial t where t.id = {alias}.trial_fk), ' - ', {alias}.TITLE)) like ?", "a", StandardBasicTypes.STRING),
				"sql_restriction('lower(concat((select t.name from trial t where t.id = ?), '' - '', ?)) like ?', fk(this_.trial), this_.title, :p1) = true",
				"(lower(concat((select t.name from trial t where t.id = g.TRIAL_FK), ' - ', g.TITLE)) like ?)=true");
		checkSqlCondition(Restrictions.sqlRestriction("? < {alias}.id", 1L, StandardBasicTypes.LONG), "sql_restriction('? < ?', :p1, this_.id) = true", "(? < g.ID)=true");
		// with "$" and "\", which mean something in regular expressions:
		checkSqlCondition(Restrictions.sqlRestriction("{alias}.title ~ '^a$' or {alias}.title = '\\1'"),
				"sql_restriction('? ~ ''^a$'' or ? = ''\\1''', this_.title, this_.title) = true", "(g.TITLE ~ '^a$' or g.TITLE = '\\1')=true");
		checkFails(groups().add(Restrictions.sqlRestriction("{alias}.nothing = 1")), "no property of " + DOMAIN + "ProbandGroupImpl with the column nothing");
		expectThrows(IllegalArgumentException.class, groups().add(Restrictions.sqlRestriction("{alias}.title = '?'"))::toHql);
		expectThrows(IllegalArgumentException.class, groups().add(Restrictions.sqlRestriction("{alias}.title = ?"))::toHql);
		expectThrows(IllegalArgumentException.class, groups().add(Restrictions.sqlRestriction("1 = 1", "a", StandardBasicTypes.STRING))::toHql);
		expectThrows(IllegalArgumentException.class, () -> Restrictions.sqlRestriction("? = ?", new Object[] { 1L, 2L }, new BindableType[] { StandardBasicTypes.LONG }));
	}

	@Test
	public void columns() {
		assertEquals(groups().getColumn("title").toLowerCase(), "title");
		assertEquals(groups().getColumn("trial").toLowerCase(), "trial_fk");
		Criteria particulars = new Criteria(session, Proband.class).createCriteria("personParticulars");
		assertEquals(particulars.getColumn("firstNameHash").toLowerCase(), "first_name_hash");
		expectThrows(QueryException.class, () -> groups().getColumn("probandListEntries"));
	}

	@Test
	public void joins() {
		Criteria criteria = groups();
		Criteria trial = criteria.createCriteria("trial", "trial0");
		trial.createCriteria("department", CriteriaSpecification.LEFT_JOIN).add(Restrictions.eq("nameL10nKey", "a"));
		criteria.createCriteria("probandListEntries").add(Restrictions.eq("proband.id", 1L));
		trial.add(Restrictions.eq("name", "b"));
		criteria.add(Restrictions.eq("trial0.name", "c"));
		criteria.add(Restrictions.eq("trial0.department.id", 2L));
		String from = GROUP + " inner join this_.trial trial0_ left join trial0_.department department_ inner join this_.probandListEntries probandListEntries_"
				+ " where department_.nameL10nKey = :p1 and fk(probandListEntries_.proband) = :p2 and trial0_.name = :p3 and trial0_.name = :p4 and fk(trial0_.department) = :p5";
		check(criteria, "select this_, trial0_, department_, probandListEntries_" + from);
		// settings of a join are those of the query:
		check(trial.setProjection(Projections.rowCount()), "select count(*)" + from);
		assertEquals(trial.getAlias(), "trial0");
		assertSame(criteria.getJoin("trial"), trial);
		assertNull(criteria.getJoin("department"));
		assertNull(trial.getJoin("department").getAlias());
	}

	/**
	 * It is the one of the mapping, neither the one of the calls nor of the names.
	 */
	@Test
	public void joinOrder() {
		Criteria criteria = new Criteria(session, Proband.class);
		criteria.createCriteria("department", "department");
		criteria.createCriteria("trialParticipations", "entry");
		criteria.createCriteria("personParticulars", "person");
		// not below the criteria it is created on, but below the one with the alias:
		criteria.createCriteria("entry.trial", "trial");
		check(criteria, "select this_, department_, entry_, person_, trial_ from " + DOMAIN + "ProbandImpl this_ inner join this_.personParticulars person_"
				+ " inner join this_.trialParticipations entry_ inner join entry_.trial trial_ inner join this_.department department_");
	}

	/**
	 * For all entities, as Hibernate sorts the properties by name. The mapping files have them by kind, and in the order of the model within a kind.
	 */
	@Test
	public void propertyOrder() throws Exception {
		Set<String> tags = Set.of("basic", "many-to-one", "one-to-many", "one-to-one", "many-to-many");
		DocumentBuilder parser = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		int sorted = 0;
		for (File mapping : mappings) {
			Document document = parser.parse(mapping);
			String entityName = ((Element) document.getElementsByTagName("entity").item(0)).getAttribute("class");
			Map<String, List<String>> namesByTag = new LinkedHashMap<String, List<String>>();
			for (Node node = document.getElementsByTagName("attributes").item(0).getFirstChild(); node != null; node = node.getNextSibling()) {
				if (tags.contains(node.getNodeName())) {
					namesByTag.computeIfAbsent(node.getNodeName(), tag -> new ArrayList<String>()).add(((Element) node).getAttribute("name"));
				}
			}
			List<String> names = PropertyOrder.of(sessionFactory).getPropertyNames(entityName);
			for (List<String> namesOfTag : namesByTag.values()) {
				List<String> expected = new ArrayList<String>(names);
				expected.retainAll(namesOfTag);
				assertEquals(namesOfTag, expected, mapping.getName());
			}
			List<String> namesOfHibernate = Arrays.asList(sessionFactory.getMappingMetamodel().getEntityDescriptor(entityName).getPropertyNames());
			assertEquals(new HashSet<String>(namesOfHibernate), new HashSet<String>(names), mapping.getName());
			if (names.equals(namesOfHibernate)) {
				sorted++;
			}
		}
		// otherwise the test shows nothing
		assertTrue(sorted < mappings.length / 2, sorted + " of " + mappings.length);
	}

	@Test
	public void joinConditions() {
		Criteria criteria = new Criteria(session, ProbandListEntryTag.class, "tag");
		criteria.createCriteria("tagValues", "value", CriteriaSpecification.LEFT_JOIN, Restrictions.eq("listEntry.id", 1L));
		check(criteria, "select tag_, value_ from " + DOMAIN + "ProbandListEntryTagImpl tag_ left join tag_.tagValues value_ with fk(value_.listEntry) = :p1");
		// with a join before it:
		criteria = new Criteria(session, ECRF.class);
		criteria.createCriteria("visits", "visit", CriteriaSpecification.LEFT_JOIN);
		criteria.createCriteria("ecrfStatusEntries", "entry", CriteriaSpecification.LEFT_JOIN, Restrictions.eqProperty("entry.visit.id", "visit.id"));
		check(criteria, "select this_, visit_, entry_ from " + DOMAIN
				+ "ECRFImpl this_ left join this_.visits visit_ left join this_.ecrfStatusEntries entry_ with fk(entry_.visit) = visit_.id");
	}

	@Test
	public void aliases() {
		Criteria criteria = groups();
		assertSame(criteria.createAlias("trial", "trial"), criteria);
		criteria.createAlias("trial.department", "department", CriteriaSpecification.LEFT_JOIN);
		check(criteria, "select this_, trial_, department_" + GROUP + " inner join this_.trial trial_ left join trial_.department department_");
		// joins without an alias of the same name:
		criteria = new Criteria(session, Proband.class);
		criteria.createCriteria("children").createCriteria("children");
		check(criteria, "select this_, children_, children_1_ from " + DOMAIN + "ProbandImpl this_ inner join this_.children children_ inner join children_.children children_1_");
		// an alias comes before a property of the same name:
		criteria = groups();
		criteria.createCriteria("trial", "trial");
		check(criteria.setProjection(Projections.property("trial.name")).add(Restrictions.eq("trial.id", 1L)),
				"select trial_.name" + GROUP + " inner join this_.trial trial_ where trial_.id = :p1");
		criteria = groups();
		criteria.createCriteria("trial", "a");
		criteria.createCriteria("probandListEntries", "a");
		checkFails(criteria, "duplicate alias: a");
		criteria = groups();
		criteria.createCriteria("trial");
		criteria.createCriteria("trial", "a");
		checkFails(criteria, "duplicate association path");
	}

	@Test
	public void wrongNames() {
		checkFails(groups().add(Restrictions.eq("nothing", 1L)), "no property of " + DOMAIN + "ProbandGroupImpl");
		// HQL itself would join the trial:
		checkFails(groups().add(Restrictions.eq("trial.name", "a")), "no property of " + DOMAIN + "ProbandGroupImpl, or its association is not joined");
		checkFails(groups().addOrder(Order.asc("trial.name")), "no property of");
		checkFails(groups().add(Restrictions.eq("probandListEntries", 1L)), "no property of");
		checkFails(groups().add(Restrictions.isEmpty("title")), "no collection of");
		checkFails(groups().setProjection(Projections.groupProperty("trial")), "association instead of a value");
		checkFails(groups().setProjection(Projections.max("trial")), "association instead of a value");
		Criteria criteria = groups();
		criteria.createCriteria("title");
		checkFails(criteria, "no association of");
		expectThrows(IllegalArgumentException.class, () -> groups().createCriteria("trial", 4));
	}

	@Test
	public void orders() {
		check(groups().addOrder(Order.asc("title")).addOrder(Order.desc("trial.id")).addOrder(Order.asc("trial")),
				"select this_" + GROUP + " order by this_.title asc, this_.trial.id desc, this_.trial asc");
		Criteria criteria = groups();
		criteria.createCriteria("trial", CriteriaSpecification.LEFT_JOIN).addOrder(Order.desc("name"));
		check(criteria, "select this_, trial_" + GROUP + " left join this_.trial trial_ order by trial_.name desc");
		Map<String, String> texts = new LinkedHashMap<String, String>();
		check(groups().addOrder(new L10nOrder("title", true, texts)), "select this_" + GROUP + " order by this_.title asc");
		texts.put("a", "it's");
		texts.put("b", "c");
		String sql = check(groups().addOrder(new L10nOrder("title", false, texts)),
				"select this_" + GROUP + " order by case this_.title when 'a' then 'it''s' when 'b' then 'c' else this_.title end desc");
		assertTrue(sql.contains("when 'a' then 'it''s' when 'b' then 'c' else"), sql);
	}

	@Test
	public void projections() {
		checkProjection(Projections.id(), "this_.id" + JOURNAL);
		checkProjection(Projections.property("title"), "this_.title" + JOURNAL);
		checkProjection(Projections.property("trial.id"), "this_.trial.id" + JOURNAL);
		checkProjection(Projections.rowCount(), "count(*)" + JOURNAL);
		checkProjection(Projections.count("id"), "count(this_.id)" + JOURNAL);
		checkProjection(Projections.countDistinct("id"), "count(distinct this_.id)" + JOURNAL);
		checkProjection(Projections.max("id"), "max(this_.id)" + JOURNAL);
		checkProjection(Projections.min("id"), "min(this_.id)" + JOURNAL);
		checkProjection(Projections.sum("id"), "sum(this_.id)" + JOURNAL);
		checkProjection(Projections.distinct(Projections.projectionList().add(Projections.id()).add(Projections.property("title"))), "distinct this_.id, this_.title" + JOURNAL);
		checkProjection(Projections.projectionList().add(Projections.groupProperty("trial.id")).add(Projections.max("id")).add(Projections.groupProperty("title")),
				"this_.trial.id, max(this_.id), this_.title" + JOURNAL + " group by this_.trial.id, this_.title");
		// back to the entities:
		check(groups().setProjection(Projections.rowCount()).setProjection(null), "select this_" + GROUP);
	}

	/**
	 * Selects the id of an association, the criteria makes the entity of it.
	 */
	@Test
	public void selectedAssociations() {
		String sql = check(new Criteria(session, JournalEntry.class).setProjection(Projections.distinct(Projections.property("modifiedUser"))),
				"select distinct this_.modifiedUser.id" + JOURNAL);
		assertTrue(sql.matches("select distinct (\\w+)\\.MODIFIED_USER_FK from JOURNAL_ENTRY \\1"), sql);
		Criteria criteria = groups();
		criteria.createCriteria("probandListEntries", "entry");
		criteria.setProjection(Projections.projectionList().add(Projections.property("title")).add(Projections.property("trial")).add(Projections.property("entry.proband"))
				.add(Projections.property("entry.proband.id")));
		check(criteria, "select this_.title, this_.trial.id, entry_.proband.id, entry_.proband.id" + GROUP + " inner join this_.probandListEntries entry_");
		List<EntityMetadata> entities = new HqlRenderer(criteria.query, new EntityMetadata.Factory(sessionFactory)).getSelectedEntities();
		assertEquals(entities.size(), 4);
		assertNull(entities.get(0));
		assertSame(entities.get(1).getMappedClass(), TrialImpl.class);
		assertSame(entities.get(2).getMappedClass(), ProbandImpl.class);
		assertNull(entities.get(3));
	}

	/**
	 * As the activity in the journal: an expression to group by, and one next to it that is not.
	 */
	@Test
	public void sqlProjections() {
		Criteria criteria = new Criteria(session, JournalEntry.class);
		criteria.createAlias("criteria", "criteria", CriteriaSpecification.LEFT_JOIN);
		criteria.setProjection(Projections.projectionList()
				.add(Projections.sqlGroupProjection("date_trunc('hour', {alias}.modified_timestamp) as modifiedHour", "date_trunc('hour', {alias}.modified_timestamp)",
						new String[] { "modifiedHour" }, new BindableType[] { StandardBasicTypes.TIMESTAMP }))
				.add(Projections.groupProperty("systemMessage"))
				.add(Projections.groupProperty("criteria.module"))
				.add(Projections.rowCount())
				.add(Projections.sqlProjection("sum(case when {alias}.system_message_code = 'logon' then 1 else 0 end) as logonCount", new String[] { "logonCount" },
						new BindableType[] { StandardBasicTypes.LONG })));
		String sql = check(criteria,
				"select cast(sql('date_trunc(''hour'', ?)', this_.modifiedTimestamp) as timestamp), this_.systemMessage, criteria_.module, count(*),"
						+ " cast(sql('sum(case when ? = ''logon'' then 1 else 0 end)', this_.systemMessageCode) as long)" + JOURNAL
						+ " left join this_.criteria criteria_ group by sql('date_trunc(''hour'', ?)', this_.modifiedTimestamp), this_.systemMessage, criteria_.module");
		assertTrue(sql.startsWith("select cast(date_trunc('hour', "), sql);
		assertTrue(sql.contains("cast(sum(case when "), sql);
		assertTrue(sql.contains(" group by date_trunc('hour', "), sql);
		checkProjection(Projections.sqlProjection("max({alias}.id) as maxId", new String[] { "maxId" }, new BindableType[] { StandardBasicTypes.LONG }),
				"cast(sql('max(?)', this_.id) as long)" + JOURNAL);
		expectThrows(IllegalArgumentException.class,
				() -> Projections.sqlProjection("max({alias}.id)", new String[] { "maxId" }, new BindableType[] { StandardBasicTypes.LONG }));
	}

	/**
	 * As the dates of a visit schedule: columns of several criteria in one condition, projection or order.
	 */
	@Test
	public void sqlOfSeveralCriteria() {
		Criteria criteria = new Criteria(session, VisitScheduleItem.class, "item");
		Criteria tag = criteria.createCriteria("startTag", CriteriaSpecification.LEFT_JOIN);
		Criteria values = tag.createCriteria("tagValues", "startTagValues", CriteriaSpecification.LEFT_JOIN);
		Criteria value = values.createCriteria("value", "startValue", CriteriaSpecification.LEFT_JOIN);
		assertEquals(criteria.getSqlColumn("offsetSeconds"), "{item}.OFFSET_SECONDS");
		assertEquals(values.getSqlColumn("listEntry"), "{startTagValues}.LIST_ENTRY_FK");
		assertEquals(groups().getSqlColumn("title"), "{this}.TITLE");
		expectThrows(QueryException.class, () -> tag.getSqlColumn("title"));
		expectThrows(QueryException.class, () -> new Criteria(session, VisitScheduleItem.class, "alias").getSqlColumn("start"));
		String start = value.getSqlColumn("timestampValue") + " + coalesce(" + criteria.getSqlColumn("offsetSeconds") + ",0) * interval '1 seconds'";
		SqlProjection projection = (SqlProjection) Projections.sqlProjection(start + " as tagStart", new String[] { "tagStart" }, new BindableType[] { StandardBasicTypes.TIMESTAMP });
		assertEquals(projection.getSql(), start);
		criteria.add(Restrictions.sqlRestriction("(" + start + ") >= ?", new Timestamp(0L), StandardBasicTypes.TIMESTAMP));
		criteria.setProjection(Projections.projectionList().add(Projections.id()).add(projection));
		criteria.addOrder(new SqlOrder("(case {item}.mode when 'TAGS' then (" + start + ") else ({alias}.start) end) desc, " + criteria.getSqlColumn("id") + " asc"));
		String sql = check(criteria, "select item_.id, cast(sql('? + coalesce(?,0) * interval ''1 seconds''', startValue_.timestampValue, item_.offsetSeconds) as timestamp) from "
				+ DOMAIN + "VisitScheduleItemImpl item_ left join item_.startTag startTag_ left join startTag_.tagValues startTagValues_"
				+ " left join startTagValues_.value startValue_"
				+ " where sql_restriction('(? + coalesce(?,0) * interval ''1 seconds'') >= ?', startValue_.timestampValue, item_.offsetSeconds, :p1) = true"
				+ " order by sql('(case ? when ''TAGS'' then (? + coalesce(?,0) * interval ''1 seconds'') else (?) end) desc, ? asc',"
				+ " item_.mode, startValue_.timestampValue, item_.offsetSeconds, item_.start, item_.id)");
		assertTrue(sql.matches(".* order by \\(case (\\w+)\\.MODE when 'TAGS' then \\((\\w+)\\.TIMESTAMP_VALUE \\+ coalesce\\(\\1\\.OFFSET_SECONDS,0\\) \\* interval '1 seconds'\\)"
				+ " else \\(\\1\\.START\\) end\\) desc, \\1\\.ID asc"), sql);
		checkFails(groups().add(Restrictions.sqlRestriction("{nothing}.title is null")), "no criteria with the alias: nothing");
		expectThrows(IllegalArgumentException.class, groups().add(Restrictions.sqlRestriction("{this} is null"))::toHql);
		// one of the outer query:
		DetachedCriteria entries = DetachedCriteria.forClass(ProbandListEntryImpl.class, "entry").setProjection(Projections.id())
				.add(Restrictions.sqlRestriction("{alias}.group_fk = {group}.id"));
		check(new Criteria(session, ProbandGroup.class, "group").add(Subqueries.exists(entries)), "select group_ from " + DOMAIN
				+ "ProbandGroupImpl group_ where exists (select entry_.id from " + DOMAIN + "ProbandListEntryImpl entry_ where sql_restriction('? = ?', fk(entry_.group), group_.id) = true)");
	}

	@Test
	public void sqlOrders() {
		String sql = check(groups().addOrder(Order.asc("title")).addOrder(new SqlOrder("lower({alias}.token) asc, {alias}.id desc")),
				"select this_" + GROUP + " order by this_.title asc, sql('lower(?) asc, ? desc', this_.token, this_.id)");
		assertTrue(sql.matches(".* order by (\\w+)\\.TITLE,lower\\(\\1\\.TOKEN\\) asc, \\1\\.ID desc"), sql);
	}

	@Test
	public void projectionAliases() {
		Criteria criteria = groups();
		criteria.createCriteria("probandListEntries", "entries");
		criteria.setProjection(Projections.projectionList().add(Projections.groupProperty("trial.id")).add(Projections.alias(Projections.count("entries.id"), "entryCount")));
		String sql = check(criteria.addOrder(Order.desc("entryCount")).addOrder(Order.asc("trial.id")),
				"select this_.trial.id, count(entries_.id) as entryCount_" + GROUP
						+ " inner join this_.probandListEntries entries_ group by this_.trial.id order by entryCount_ desc, this_.trial.id asc");
		assertTrue(sql.matches("select .*,count\\(\\w+\\.ID\\) from .* order by 2 desc,\\w+\\.TRIAL_FK"), sql);
		// before a property of the same name, and beside a join of the same name:
		criteria = groups();
		criteria.createCriteria("trial", "title");
		check(criteria.setProjection(Projections.distinct(Projections.alias(Projections.property("token"), "title"))).addOrder(Order.asc("title")),
				"select distinct this_.token as title_1_" + GROUP + " inner join this_.trial title_ order by title_1_ asc");
		checkFails(groups().setProjection(Projections.alias(Projections.rowCount(), "groupCount")).addOrder(Order.asc("otherCount")), "no property of ");
		expectThrows(IllegalArgumentException.class, () -> Projections.alias(Projections.projectionList(), "columns"));
	}

	private static Projection sqlMax(String sql, String groupBy) {
		return Projections.sqlGroupProjection(sql, groupBy, new String[] { "maxId" }, new BindableType[] { StandardBasicTypes.LONG });
	}

	@Test
	public void sqlGroupProjections() {
		String sql = check(groups().setProjection(Projections.projectionList().add(Projections.max("id")).add(sqlMax("max({alias}.id) as maxId", "{alias}.trial_fk"))),
				"select max(this_.id), cast(sql('max(?)', this_.id) as long)" + GROUP + " group by sql('?', fk(this_.trial))");
		assertTrue(sql.matches("select max\\((\\w+)\\.ID\\),cast\\(max\\(\\1\\.ID\\) as bigint\\) from PROBAND_GROUP \\1 group by \\1\\.TRIAL_FK"), sql);
		// as a subquery, its columns are those of its own root:
		DetachedCriteria last = DetachedCriteria.forClass(ECRFFieldStatusEntryImpl.class, "entry1").setProjection(Projections.projectionList().add(sqlMax("max({alias}.id) as maxId", "{alias}.queue")));
		last.add(Restrictions.eqProperty("listEntry.id", "entry0.listEntry.id"));
		check(new Criteria(session, ECRFFieldStatusEntry.class, "entry0").add(Subqueries.propertyIn("id", last)),
				"select entry0_ from " + DOMAIN + "ECRFFieldStatusEntryImpl entry0_ where entry0_.id in (select cast(sql('max(?)', entry1_.id) as long) from " + DOMAIN
						+ "ECRFFieldStatusEntryImpl entry1_ where fk(entry1_.listEntry) = fk(entry0_.listEntry) group by sql('?', entry1_.queue))");
		expectThrows(IllegalArgumentException.class, () -> sqlMax("max({alias}.id)", "{alias}.title"));
		expectThrows(IllegalArgumentException.class,
				() -> Projections.sqlGroupProjection("max({alias}.id) as a, min({alias}.id) as b", "{alias}.title", new String[] { "a", "b" },
						new BindableType[] { StandardBasicTypes.LONG, StandardBasicTypes.LONG }));
	}

	@Test
	public void subqueries() {
		DetachedCriteria entries = DetachedCriteria.forClass(ProbandListEntryImpl.class, "entry");
		entries.setProjection(Projections.id());
		entries.add(Restrictions.eqProperty("group.id", "group0.id"));
		entries.createCriteria("lastStatus").createCriteria("status", "status").add(Restrictions.eq("count", true));
		String subquery = "(select entry_.id from " + DOMAIN + "ProbandListEntryImpl entry_ inner join entry_.lastStatus lastStatus_ inner join lastStatus_.status status_"
				+ " where fk(entry_.group) = group0_.id and status_.count = :p2)";
		String outer = "select group0_ from " + DOMAIN + "ProbandGroupImpl group0_ where group0_.title = :p1 and ";
		check(new Criteria(session, ProbandGroup.class, "group0").add(Restrictions.eq("title", "a")).add(Subqueries.exists(entries)), outer + "exists " + subquery);
		check(new Criteria(session, ProbandGroup.class, "group0").add(Restrictions.eq("title", "a")).add(Subqueries.notExists(entries)), outer + "not exists " + subquery);
		// the root of a subquery without an alias:
		DetachedCriteria values = DetachedCriteria.forClass(ECRFFieldValueImpl.class).setProjection(Projections.max("id"));
		String max = "(select max(this_1_.id) from " + DOMAIN + "ECRFFieldValueImpl this_1_)";
		checkCondition(Subqueries.propertyIn("id", values), "this_.id in " + max);
		checkCondition(Subqueries.propertyEq("id", values), "this_.id = " + max);
		checkCondition(Subqueries.lt(1L, values), ":p1 < " + max);
		// used twice:
		checkCondition(Restrictions.or(Subqueries.propertyIn("id", values), Subqueries.lt(1L, values)),
				"(this_.id in " + max + " or :p1 < " + max.replace("this_1_", "this_2_") + ")");
		checkFails(groups().add(Subqueries.exists(DetachedCriteria.forClass(ProbandListEntryImpl.class))), "subquery without a projection");
		// not taken for a property of the outer query:
		checkFails(groups().add(Subqueries.exists(DetachedCriteria.forClass(ProbandListEntryImpl.class).setProjection(Projections.id()).add(Restrictions.isNull("randomize")))),
				"no property of " + DOMAIN + "ProbandListEntryImpl");
	}

	@Test
	public void reset() {
		Criteria criteria = groups().add(Restrictions.eq("title", "a")).addOrder(Order.asc("id"));
		criteria.createCriteria("trial");
		criteria.reset(false);
		check(criteria, "select this_" + GROUP + " order by this_.id asc");
		criteria.reset(true);
		check(criteria, "select this_" + GROUP);
	}

	/**
	 * Names of properties can be words of HQL.
	 */
	@Test
	public void allProperties() {
		List<EntityPersister> persisters = new ArrayList<EntityPersister>();
		sessionFactory.getMappingMetamodel().forEachEntityDescriptor(persisters::add);
		for (EntityPersister persister : persisters) {
			Criteria criteria = new Criteria(session, persister.getMappedClass());
			String[] names = persister.getPropertyNames();
			org.hibernate.type.Type[] types = persister.getPropertyTypes();
			for (int i = 0; i < names.length; i++) {
				if (types[i].isCollectionType()) {
					criteria.add(Restrictions.isEmpty(names[i]));
				} else {
					criteria.add(Restrictions.isNull(names[i]));
				}
				if (types[i].isAssociationType()) {
					criteria.createCriteria(names[i], CriteriaSpecification.LEFT_JOIN);
				} else {
					criteria.addOrder(Order.asc(names[i]));
				}
			}
			translate(criteria.toHql());
		}
	}

	/**
	 * What needs no database to return.
	 */
	@Test
	public void noRows() {
		List<?> rows = groups().setMaxResults(0).list();
		assertTrue(rows.isEmpty());
		assertNull(groups().setMaxResults(0).uniqueResult());
	}
}
