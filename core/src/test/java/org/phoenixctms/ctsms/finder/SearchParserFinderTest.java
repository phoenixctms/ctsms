// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.EQ;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.GE;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.IS_NULL;
import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.LIKE;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.AND;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.EXCEPT;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.INTERSECT;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.LEFT_PARENTHESIS;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.OR;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.RIGHT_PARENTHESIS;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.UNION;
import static org.phoenixctms.ctsms.finder.FinderDataset.COURSE_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.DEPARTMENT_A;
import static org.phoenixctms.ctsms.finder.FinderDataset.INVENTORY_ROOM;
import static org.phoenixctms.ctsms.finder.FinderDataset.MASS_MAIL_LOCKED;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_ANNA;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_CARL;
import static org.phoenixctms.ctsms.finder.FinderDataset.PROBAND_REX;
import static org.phoenixctms.ctsms.finder.FinderDataset.STAFF_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.TRIAL_1;
import static org.phoenixctms.ctsms.finder.FinderDataset.USER_A;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

import org.phoenixctms.ctsms.domain.CriterionTieDao;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.CriterionValueType;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.query.QueryUtil;
import org.phoenixctms.ctsms.query.parser.CriterionIntermediateSetParser;
import org.phoenixctms.ctsms.query.parser.CriterionSyntaxParser;
import org.phoenixctms.ctsms.query.parser.SyntaxException;
import org.phoenixctms.ctsms.vo.CriteriaInstantVO;
import org.phoenixctms.ctsms.vo.CriterionInVO;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.IntermediateSetDetailVO;
import org.testng.annotations.Test;

/**
 * The parser of the criteria: syntax check, intermediate sets, and the terms as text. The errors are its own, so they are recorded like results.
 */
public class SearchParserFinderTest extends SearchTestBase {

	// Only the results: a record is found by its name among all of its kind, which are read in batches that differ from run to run. The finders have their own tests, and the
	// counts of the intermediate sets are searches like in SearchQueryFinderTest.
	@Override
	protected boolean isRecorded(String sql) {
		return false;
	}

	private void callParser(String name, FinderCall call) throws Exception {
		call(name, () -> {
			try {
				return call.call();
			} catch (SyntaxException e) {
				return new Object[] { "syntax error", e.getError().name(), e.getToken() != null ? format((CriterionInstantVO) e.getToken()) : null };
			} catch (ServiceException e) {
				return new Object[] { "error", e.getErrorCode() };
			}
		});
	}

	private void check(String name, CriterionInstantVO... criterions) throws Exception {
		callParser(name, () -> getBean(CriterionSyntaxParser.class).parseCriterions(terms(criterions), false, false));
	}

	private static CriterionInstantVO proband(long id) {
		return where("proband.id", EQ, id);
	}

	@Test
	public void syntax() throws Exception {
		callParser("null", () -> getBean(CriterionSyntaxParser.class).parseCriterions(null, false, false));
		check("no terms");
		check("term", proband(PROBAND_ANNA));
		check("and, or", proband(PROBAND_ANNA), or(proband(PROBAND_CARL)), and(where("proband.person", EQ, true)));
		check("or after and", proband(PROBAND_ANNA), and(proband(PROBAND_CARL)), or(where("proband.person", EQ, true)));
		check("brackets", tie(LEFT_PARENTHESIS), tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), or(proband(PROBAND_CARL)), tie(RIGHT_PARENTHESIS), tie(RIGHT_PARENTHESIS), tie(AND),
				tie(LEFT_PARENTHESIS), where("proband.person", EQ, true), tie(RIGHT_PARENTHESIS));
		check("sets", proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_CARL), or(proband(PROBAND_REX)), tie(INTERSECT), where("proband.person", EQ, true), tie(EXCEPT),
				proband(PROBAND_CARL));
	}

	@Test
	public void syntaxErrors() throws Exception {
		check("bracket opened after a closed one", tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), tie(RIGHT_PARENTHESIS), tie(LEFT_PARENTHESIS), proband(PROBAND_CARL),
				tie(RIGHT_PARENTHESIS));
		check("bracket opened after a term", proband(PROBAND_ANNA), tie(LEFT_PARENTHESIS), proband(PROBAND_CARL), tie(RIGHT_PARENTHESIS));
		check("bracket opened at the end", proband(PROBAND_ANNA), tie(AND), tie(LEFT_PARENTHESIS));
		check("bracket closed at the begin", tie(RIGHT_PARENTHESIS), proband(PROBAND_ANNA));
		check("empty brackets", tie(LEFT_PARENTHESIS), tie(RIGHT_PARENTHESIS));
		check("bracket closed after a tie", tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), tie(AND), tie(RIGHT_PARENTHESIS));
		check("tie at the begin", and(proband(PROBAND_ANNA)));
		check("tie after an opened bracket", tie(LEFT_PARENTHESIS), and(proband(PROBAND_ANNA)), tie(RIGHT_PARENTHESIS));
		check("tie after a tie", proband(PROBAND_ANNA), tie(AND), or(proband(PROBAND_CARL)));
		check("tie at the end", proband(PROBAND_ANNA), tie(OR));
		check("term after a closed bracket", tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), tie(RIGHT_PARENTHESIS), proband(PROBAND_CARL));
		check("term after a term", proband(PROBAND_ANNA), proband(PROBAND_CARL));
		check("bracket not closed", tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA));
		check("bracket not opened", proband(PROBAND_ANNA), tie(RIGHT_PARENTHESIS));
		check("closed before opened", proband(PROBAND_ANNA), tie(RIGHT_PARENTHESIS), tie(AND), tie(LEFT_PARENTHESIS), proband(PROBAND_CARL));
		check("set in the terms of a set", proband(PROBAND_ANNA), tie(AND), tie(LEFT_PARENTHESIS), proband(PROBAND_CARL), tie(UNION), proband(PROBAND_REX), tie(RIGHT_PARENTHESIS));
		check("terms of a set after it", tie(LEFT_PARENTHESIS), proband(PROBAND_CARL), tie(UNION), proband(PROBAND_REX), tie(RIGHT_PARENTHESIS), and(proband(PROBAND_ANNA)));
	}

	private static Object[] format(CriteriaInstantVO criteria, DBModule module) throws Exception {
		return criteria != null ? new Object[] { criteria.getCriterionExpression(), criteria.getSetOperationExpression(), count(module, criteria, null) } : null;
	}

	// like SearchServiceImpl:
	private static Object[] getIntermediateSets(CriteriaInstantVO criteria, boolean prettyPrint) throws Exception {
		DBModule module = DBModule.PROBAND_DB;
		QueryUtil.parseSearchQuery(criteria, module, getDao(CriterionTieDao.class));
		ArrayList<Object[]> result = new ArrayList<Object[]>();
		for (IntermediateSetDetailVO set : getBean(CriterionIntermediateSetParser.class).parseCriterions(new ArrayList<CriterionInstantVO>(criteria.getCriterions()), prettyPrint,
				false)) {
			result.add(new Object[] { set.getOperator() != null ? format(set.getOperator()) : null, format(set.getA(), module), format(set.getB(), module),
					format(set.getIntersection(), module), format(set.getCriteria(), module) });
		}
		return result.toArray();
	}

	private void callIntermediateSets(String name, CriterionInstantVO... criterions) throws Exception {
		callParser(name, () -> getIntermediateSets(criteria(criterions), false));
	}

	@Test
	public void intermediateSets() throws Exception {
		callIntermediateSets("no terms");
		callIntermediateSets("no sets", proband(PROBAND_ANNA), or(proband(PROBAND_CARL)));
		callIntermediateSets("two", where("proband.person", EQ, true), and(where("proband.id", GE, PROBAND_CARL)), tie(EXCEPT), proband(PROBAND_CARL));
		callIntermediateSets("three", where("proband.person", EQ, true), tie(EXCEPT), proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_REX));
		callIntermediateSets("intersect first", where("proband.person", EQ, true), tie(EXCEPT), where("proband.id", GE, PROBAND_CARL), tie(INTERSECT), proband(PROBAND_CARL));
		callIntermediateSets("brackets", where("proband.person", EQ, true), tie(EXCEPT), tie(LEFT_PARENTHESIS), proband(PROBAND_ANNA), tie(UNION), proband(PROBAND_CARL),
				tie(RIGHT_PARENTHESIS));
		callIntermediateSets("syntax error", proband(PROBAND_ANNA), tie(UNION));
		callParser("pretty", () -> getIntermediateSets(criteria(where("proband.person", EQ, true), tie(EXCEPT), proband(PROBAND_ANNA)), true));
	}

	private void write(String name, CriterionInstantVO... criterions) throws Exception {
		callParser(name, () -> getBean(CriterionSyntaxParser.class).parseCriterions(terms(criterions), true, false));
		callParser(name + ", obfuscated", () -> getBean(CriterionSyntaxParser.class).parseCriterions(terms(criterions), true, true));
		callParser(name + ", to edit", () -> getBean(CriterionSyntaxParser.class).formatCriterionText(terms(criterions), false));
		callParser(name + ", JSON", () -> getBean(CriterionSyntaxParser.class).formatCriterionText(terms(criterions), true));
	}

	// the names of the records in the text are read by the DAOs
	@Test
	public void text() throws Exception {
		write("tie at the end", proband(PROBAND_ANNA), tie(AND));
		write("ties", tie(LEFT_PARENTHESIS), where("trial.name", LIKE, "a\nb%"), or(where("trial.id", EQ, TRIAL_1)), tie(RIGHT_PARENTHESIS), and(where("trial.title", IS_NULL)), tie(UNION),
				where("trial.modifiedTimestamp", GE, "2026-06-10 10:30:00"));
		write("values", where("proband.person", EQ, true), and(where("proband.rating", EQ, 5l)), and(where("proband.autoDeleteDeadline", GE, "2026-06-10")),
				and(where("proband.inquiryValues.value.floatValue", EQ, 1.5)), and(where("proband.inquiryValues.value.timeValue", EQ, "10:30:00")),
				and(where("proband.personParticulars.firstNameHash", EQ, "Anna")));
		write("records", where("proband.department.id", EQ, DEPARTMENT_A), and(where("proband.trialParticipations.trial.id", EQ, TRIAL_1)),
				and(where("proband.physician.id", EQ, STAFF_1)), and(where("proband.massMailReceipts.massMail.id", EQ, MASS_MAIL_LOCKED)),
				and(where("proband.modifiedUser.id", EQ, USER_A)), and(where("proband.inquiryValues.inquiry.id", EQ, FinderDataset.INQUIRY_1)));
		write("proband", where("trial.probandListEntries.proband.id", EQ, PROBAND_REX));
		write("inventory", where("inventory.parent.id", EQ, INVENTORY_ROOM));
		write("course", where("staff.participations.course.id", EQ, COURSE_1));
		write("enumeration", where("inputField.fieldType", EQ, "INTEGER"));
		write("record without a value", where("trial.probandListEntries.proband.id", EQ));
		write("unknown record", where("trial.probandListEntries.proband.id", EQ, 0l));
		write("unknown entity record", where("trial.status.id", EQ, 0l));
	}

	private static String format(CriterionInVO criterion) {
		CriterionInstantVO term = new CriterionInstantVO();
		term.setTieId(criterion.getTieId());
		term.setPropertyId(criterion.getPropertyId());
		term.setRestrictionId(criterion.getRestrictionId());
		StringBuilder result = new StringBuilder(format(term));
		Object[] values = { criterion.getStringValue(), criterion.getLongValue(), criterion.getFloatValue(), criterion.getDateValue(), criterion.getTimeValue(),
				criterion.getTimestampValue(), criterion.getBooleanValue() ? true : null };
		for (Object value : values) {
			if (value != null) {
				result.append(" ").append(value instanceof java.util.Date ? new java.sql.Timestamp(((java.util.Date) value).getTime()) : value);
			}
		}
		return result.toString();
	}

	private static Object[] parse(DBModule module, String text, Integer max) throws Exception {
		Collection<CriterionInVO> criterions = getBean(CriterionSyntaxParser.class).parseCriterionText(module, text, max);
		return criterions.stream().map(SearchParserFinderTest::format).toArray();
	}

	private void read(DBModule module, String text) throws Exception {
		callParser(text.replace("\r", "\\r").replace('\n', '|'), () -> parse(module, text, null));
	}

	@Test
	public void readText() throws Exception {
		read(DBModule.TRIAL_DB, "");
		read(DBModule.TRIAL_DB, "# a comment\n// another\ntrial.name = TRIAL-ONE");
		read(DBModule.TRIAL_DB, "( Trial code = TRIAL-ONE\n\u2228 trial.id = 5 )\n\u2227 trial.title LENGTH_EQ 3\n\u222a\ntrial.name LIKE a\\nb%");
		read(DBModule.TRIAL_DB, "01:<trial.name = TRIAL-ONE> \u2216 02:<trial.id = 1>");
		read(DBModule.TRIAL_DB, "trial.department.id = Alpha site\n\u2227 trial.department.id = department_b\n\u2227 trial.department.id = 101");
		read(DBModule.TRIAL_DB, "trial.randomization = GROUP_COIN");
		read(DBModule.TRIAL_DB, "trial.members.staff.id = Doris Huber");
		read(DBModule.TRIAL_DB, "trial.probandListEntries.proband.id = " + PROBAND_REX);
		read(DBModule.TRIAL_DB, "trial.probandListEntries.proband.id = Rex");
		read(DBModule.PROBAND_DB, "proband.trialParticipations.trial.id = TRIAL-ONE");
		read(DBModule.PROBAND_DB, "proband.massMailReceipts.massMail.id = b");
		read(DBModule.PROBAND_DB, "proband.modifiedUser.id = user_a");
		read(DBModule.PROBAND_DB, "proband.inquiryValues.inquiry.field.id = field integer");
		read(DBModule.PROBAND_DB, "proband.person = true\n\u2227 proband.autoDeleteDeadline = 2026-06-10\n\u2227 proband.modifiedTimestamp >= 2026-06-10 10:30:00");
		read(DBModule.PROBAND_DB, "proband.inquiryValues.value.floatValue = 1.5\n\u2227 proband.inquiryValues.value.timeValue = 10:30");
		read(DBModule.STAFF_DB, "staff.participations.course.id = course of site B");
		read(DBModule.INVENTORY_DB, "inventory.parent.id = " + INVENTORY_ROOM);
		read(DBModule.MASS_MAIL_DB, "massMail.visitScheduleItems.id = B:V2");
		read(DBModule.COURSE_DB, "course.description IS_NOT_NULL\r\n\u2227 course.name=a\r\n# the end\r\n");
		read(DBModule.TRIAL_DB, "((trial.name = a (b)) \u2228 trial.id=5)");
		read(DBModule.TRIAL_DB, "(trial.name = a(b)c)\n# the end");
		read(DBModule.TRIAL_DB, "trial.id =");
		read(DBModule.PROBAND_DB, "proband.inquiryValues.value.floatValue = 1,5");
		read(DBModule.PROBAND_DB, "proband.modifiedTimestamp >= 2026-06-10");
		read(DBModule.INPUT_FIELD_DB, "Input field type = integer");
		callParser("null", () -> parse(DBModule.TRIAL_DB, null, null));
		ArrayList<Integer> lines = new ArrayList<Integer>();
		callParser("lines of the terms", () -> {
			getBean(CriterionSyntaxParser.class).parseCriterionText(DBModule.TRIAL_DB, "# a\n(trial.id = 1\n\n\u2228 trial.id = 2)", null, lines);
			return lines.toArray();
		});
	}

	@Test
	public void readTextWithErrors() throws Exception {
		read(DBModule.TRIAL_DB, "unknown = 1");
		read(DBModule.TRIAL_DB, "proband.rating = 1");
		read(DBModule.TRIAL_DB, "trial.name");
		read(DBModule.TRIAL_DB, "trial.name IS_EMPTY");
		read(DBModule.TRIAL_DB, "trial.id = x");
		read(DBModule.TRIAL_DB, "trial.name = a\n\u2227");
		// such a comment only before the first term:
		read(DBModule.TRIAL_DB, "trial.name = a\n// the end");
		read(DBModule.TRIAL_DB, "trial.name = a\n\u2227)");
		// three persons with the same name:
		read(DBModule.TRIAL_DB, "trial.members.staff.id = Flora Winter");
		read(DBModule.PROBAND_DB, "proband.inquiryValues.value.floatValue = x");
		read(DBModule.PROBAND_DB, "proband.autoDeleteDeadline = x");
		read(DBModule.PROBAND_DB, "proband.person = x");
		read(DBModule.PROBAND_DB, "proband.person = yes");
		read(DBModule.PROBAND_DB, "proband.person = 1");
		read(DBModule.PROBAND_DB, "proband.person = TRUE");
		read(DBModule.PROBAND_DB, "proband.person = False");
		read(DBModule.TRIAL_DB, "trial.name = a\n\u2227 \u2228 trial.name = b");
		read(DBModule.TRIAL_DB, "<trial.name = a");
		read(DBModule.TRIAL_DB, "<unknown = a>");
		read(DBModule.COURSE_DB, "course.description IS_NOT_NULL AND course.name = a");
		read(DBModule.COURSE_DB, "course.description IS_NOT_NULL a");
		read(DBModule.TRIAL_DB, "trial.department.id = nowhere");
		read(DBModule.TRIAL_DB, "trial.randomization = nothing");
		read(DBModule.TRIAL_DB, "trial.probandListEntries.proband.id = nobody");
		callParser("too many", () -> parse(DBModule.TRIAL_DB, "trial.id = 1\n\u2228 trial.id = 2", 1));
	}

	@Test
	public void readJson() throws Exception {
		read(DBModule.TRIAL_DB, "[]");
		read(DBModule.TRIAL_DB, "[{\"position\": 2, \"tie\": \"AND\", \"property\": \"trial.id\", \"restriction\": \"EQ\", \"longValue\": 321}, // the second\n"
				+ "{\"position\": 1, \"property\": \"trial.name\", \"restriction\": \"LIKE\", \"stringValue\": \"T%\"}]");
		read(DBModule.TRIAL_DB, "{\"module\": \"TRIAL_DB\", \"criterions\": [{\"tie\": \"UNION\"}, {\"propertyId\": 8004, \"restrictionId\": 722, \"value\": \"5\"}]}");
		read(DBModule.TRIAL_DB, "{\"property\": {\"id\": 8004}, \"restriction\": {\"name\": \"EQ\"}, \"longValue\": \"6\"}");
		read(DBModule.PROBAND_DB, "[{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"booleanValue\": true}, "
				+ "{\"property\": \"proband.autoDeleteDeadline\", \"restriction\": \"EQ\", \"dateValue\": \"2026-06-10\"}, "
				+ "{\"property\": \"proband.modifiedTimestamp\", \"restriction\": \"EQ\", \"timestampValue\": \"2026-06-10T10:30:00\"}, "
				+ "{\"property\": \"proband.inquiryValues.value.timeValue\", \"restriction\": \"EQ\", \"timeValue\": \"10:30:00\"}, "
				+ "{\"property\": \"proband.inquiryValues.value.floatValue\", \"restriction\": \"EQ\", \"floatValue\": 1.5}, "
				+ "{\"property\": \"proband.trialParticipations.trial.id\", \"restriction\": \"EQ\", \"value\": \"TRIAL-ONE\"}]");
		read(DBModule.TRIAL_DB, "{\"module\": \"STAFF_DB\", \"criterions\": []}");
		read(DBModule.TRIAL_DB, "{\"tieId\": 710, \"propertyId\": \"8004\", \"restriction\": {\"id\": 722}, \"value\": 7}");
		read(DBModule.PROBAND_DB, "[{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"value\": \"true\"}, "
				+ "{\"property\": \"proband.inquiryValues.value.floatValue\", \"restriction\": \"EQ\", \"value\": \"1.5\"}, "
				+ "{\"property\": \"proband.autoDeleteDeadline\", \"restriction\": \"EQ\", \"value\": \"2026-06-10\"}, "
				+ "{\"property\": \"proband.autoDeleteDeadline\", \"restriction\": \"EQ\", \"value\": null}]");
		read(DBModule.PROBAND_DB, "[{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"booleanValue\": \"FALSE\"}, "
				+ "{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"value\": true}]");
		read(DBModule.PROBAND_DB, "[{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"booleanValue\": \"yes\"}]");
		read(DBModule.PROBAND_DB, "[{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"booleanValue\": [\"yes\"]}]");
		read(DBModule.PROBAND_DB, "[{\"property\": \"proband.person\", \"restriction\": \"EQ\", \"value\": {\"booleanValue\": true}}]");
		read(DBModule.TRIAL_DB, "{\"propertyId\": 1, \"restrictionId\": 722}");
		read(DBModule.TRIAL_DB, "{\"other\": 1}");
		read(DBModule.TRIAL_DB, "[1]");
		read(DBModule.TRIAL_DB, "[{");
		read(DBModule.TRIAL_DB, "[{\"tie\": \"XOR\"}]");
		read(DBModule.TRIAL_DB, "[{\"property\": \"trial.unknown\"}]");
		read(DBModule.TRIAL_DB, "[{\"property\": \"trial.name\", \"restriction\": \"IS_EMPTY\"}]");
		read(DBModule.TRIAL_DB, "[{\"property\": \"trial.id\", \"restriction\": \"EQ\", \"longValue\": \"x\"}]");
	}

	// two properties with the same path
	@Test
	public void ambiguousPath() throws Exception {
		read(DBModule.TRIAL_DB, "trial.modifiedTimestamp IS_GT_NOW");
		read(DBModule.PROBAND_DB, "proband.inquiryValues.value.timeValue HOUR_EQ 5");
		read(DBModule.TRIAL_DB, "trial.name. = a");
	}

	private static List<FinderCriterionProperties.Property> getEntityProperties() {
		ArrayList<FinderCriterionProperties.Property> result = new ArrayList<FinderCriterionProperties.Property>();
		HashSet<String> entities = new HashSet<String>();
		for (DBModule module : DBModule.values()) {
			for (FinderCriterionProperties.Property property : FinderCriterionProperties.getAll(module)) {
				if (CriterionValueType.LONG.equals(property.valueType) && property.getEntity() != null && entities.add(property.getEntity())) {
					result.add(property);
				}
			}
		}
		return result;
	}

	// each kind of record a term can have as its value: the DAO that reads it
	@Test
	public void entities() throws Exception {
		for (FinderCriterionProperties.Property property : getEntityProperties()) {
			callParser(property.getEntity() + ", unknown id", () -> getBean(CriterionSyntaxParser.class).formatCriterionText(terms(where(property.key, EQ, 0l)), false));
			callParser(property.getEntity() + ", unknown name", () -> parse(property.module, property.key + " = nothing", null));
		}
	}

	@Test
	public void obfuscated() throws Exception {
		callParser("hashed value", () -> getBean(CriterionSyntaxParser.class).parseCriterions(
				terms(where("proband.personParticulars.firstNameHash", EQ, "Anna"), and(proband(PROBAND_ANNA))), false, true));
	}

	@Test
	public void ties() throws Exception {
		for (CriterionTie tie : CriterionTie.values()) {
			call(tie.name(), () -> QueryUtil.getSetExpressionTieName(tie, null));
		}
	}
}
