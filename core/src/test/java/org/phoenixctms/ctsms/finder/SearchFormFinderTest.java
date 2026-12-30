// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import static org.phoenixctms.ctsms.enumeration.CriterionRestriction.*;
import static org.phoenixctms.ctsms.enumeration.CriterionTie.*;
import static org.phoenixctms.ctsms.finder.FinderDataset.*;

import java.util.List;
import java.util.function.Supplier;

import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.enumeration.DBModule;
import org.phoenixctms.ctsms.vo.CriterionInstantVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.testng.annotations.Test;

/**
 * What the form of the statement of a search could change (a set of ids, around it the records in their order): the order, pages, the nesting of set operations, patterns.
 */
public class SearchFormFinderTest extends SearchTestBase {

	private static CriterionInstantVO proband(CriterionRestriction restriction, long id) {
		return where("proband.id", restriction, id);
	}

	private void searchAndCount(String name, PSFVO psf, Supplier<CriterionInstantVO[]> criterions) throws Exception {
		search(name, DBModule.PROBAND_DB, psf, criterions.get());
		call(name + ", count", () -> count(DBModule.PROBAND_DB, criteria(criterions.get()), null));
	}

	private void searchAndCount(String name, Supplier<CriterionInstantVO[]> criterions) throws Exception {
		searchAndCount(name, psf(null, null, "id", true), criterions);
	}

	/**
	 * "intersect" comes before the others, those from the left to the right.
	 */
	@Test
	public void setsWithoutBrackets() throws Exception {
		for (CriterionTie first : List.of(UNION, INTERSECT, EXCEPT)) {
			for (CriterionTie second : List.of(UNION, INTERSECT, EXCEPT)) {
				searchAndCount(first + ", " + second, () -> new CriterionInstantVO[] { proband(LE, PROBAND_ANNA_MARIA), tie(first), proband(GE, PROBAND_BERTA), tie(second),
						proband(NE, PROBAND_ANNA_MARIA), and(proband(LE, PROBAND_BLINDED_1)) });
			}
		}
		searchAndCount("four", () -> new CriterionInstantVO[] { proband(EQ, PROBAND_ANNA), tie(UNION), proband(GE, PROBAND_ANNA_MARIA), tie(INTERSECT), proband(LE, PROBAND_BLINDED_1),
				tie(EXCEPT), proband(EQ, PROBAND_ANNA_MARIA), tie(INTERSECT), where("proband.person", EQ, true) });
	}

	@Test
	public void setsInBrackets() throws Exception {
		for (CriterionTie first : List.of(UNION, INTERSECT, EXCEPT)) {
			for (CriterionTie second : List.of(UNION, INTERSECT, EXCEPT)) {
				searchAndCount("(" + first + "), " + second, () -> new CriterionInstantVO[] { tie(LEFT_PARENTHESIS), proband(LE, PROBAND_ANNA_MARIA), tie(first),
						proband(GE, PROBAND_BERTA), tie(RIGHT_PARENTHESIS), tie(second), proband(NE, PROBAND_ANNA_MARIA), and(proband(LE, PROBAND_BLINDED_1)) });
				searchAndCount(first + ", (" + second + ")", () -> new CriterionInstantVO[] { proband(LE, PROBAND_ANNA_MARIA), tie(first), tie(LEFT_PARENTHESIS),
						proband(GE, PROBAND_BERTA), tie(second), proband(NE, PROBAND_ANNA_MARIA), and(proband(LE, PROBAND_BLINDED_1)), tie(RIGHT_PARENTHESIS) });
			}
		}
		searchAndCount("two pairs", () -> new CriterionInstantVO[] { tie(LEFT_PARENTHESIS), proband(LE, PROBAND_ANNA_MARIA), tie(EXCEPT), proband(EQ, PROBAND_BERTA),
				tie(RIGHT_PARENTHESIS), tie(UNION), tie(LEFT_PARENTHESIS), proband(GE, PROBAND_BLINDED_1), tie(INTERSECT), where("proband.person", EQ, true), tie(RIGHT_PARENTHESIS) });
		searchAndCount("brackets twice", () -> new CriterionInstantVO[] { tie(LEFT_PARENTHESIS), tie(LEFT_PARENTHESIS), proband(LE, PROBAND_ANNA_MARIA), tie(UNION),
				proband(EQ, PROBAND_BLINDED_1), tie(RIGHT_PARENTHESIS), tie(EXCEPT), proband(EQ, PROBAND_ANNA), tie(RIGHT_PARENTHESIS), tie(INTERSECT), where("proband.person", EQ, true) });
	}

	@Test
	public void pagesOfSets() throws Exception {
		for (int first = 0; first < 9; first += 3) {
			searchAndCount("page from " + first, psf(first, 3, "id", false), () -> new CriterionInstantVO[] { proband(LE, PROBAND_BERTA), tie(UNION), proband(GE, PROBAND_BLINDED_1) });
		}
		searchAndCount("page by a value", psf(1, 2, "rating", true), () -> new CriterionInstantVO[] { proband(LE, PROBAND_BERTA), tie(UNION), proband(GE, PROBAND_BLINDED_1) });
	}

	/**
	 * Without a sort field: by id.
	 */
	@Test
	public void defaultOrder() throws Exception {
		search("page of all", DBModule.PROBAND_DB, psf(2, 4, null, true));
		search("page of a set", DBModule.PROBAND_DB, psf(1, 3, null, false), proband(GE, PROBAND_BLINDED_1), tie(UNION), proband(LE, PROBAND_BERTA));
	}

	/**
	 * Records with the same value are sorted by id, so that each is on one page.
	 */
	@Test
	public void sameValues() throws Exception {
		for (String field : List.of("person", "department", "category")) {
			for (boolean ascending : List.of(true, false)) {
				search(field + (ascending ? "" : ", descending"), DBModule.PROBAND_DB, psf(null, null, field, ascending));
				search(field + (ascending ? "" : ", descending") + ", second page", DBModule.PROBAND_DB, psf(4, 4, field, ascending));
			}
		}
	}

	/**
	 * Animals have no year of birth of a person: they are at the end, in descending order at the begin.
	 */
	@Test
	public void sortByOtherRecord() throws Exception {
		for (String field : List.of("personParticulars.yearOfBirth", "animalParticulars.animalName", "category.nameL10nKey", "physician.id")) {
			for (boolean ascending : List.of(true, false)) {
				search(field + (ascending ? "" : ", descending"), DBModule.PROBAND_DB, psf(null, null, field, ascending));
				search(field + (ascending ? "" : ", descending") + ", page of a set", DBModule.PROBAND_DB, psf(1, 3, field, ascending), proband(LE, PROBAND_BERTA), tie(UNION),
						proband(GE, PROBAND_BLINDED_1));
			}
		}
	}

	/**
	 * A record that another one refers to: sorted by its own id, whichever side has the foreign key.
	 */
	@Test
	public void sortByRecordOfOtherRecord() throws Exception {
		for (String field : List.of("keyPair.user", "identity.department")) {
			for (boolean ascending : List.of(true, false)) {
				search(field + (ascending ? "" : ", descending"), DBModule.USER_DB, psf(null, null, field, ascending));
			}
		}
	}

	/**
	 * "%" is any text, "_" any character, and "\\" takes this meaning away. The filter of a column has them too.
	 */
	@Test
	public void patterns() throws Exception {
		for (String term : List.of("TRIAL%", "%", "TRIAL_ONE", "TRIAL\\-ONE", "TRIAL\\_ONE", "%\\%%", "%\\\\%", "trial%", "", "TRIAL-ONE\\")) {
			for (CriterionRestriction restriction : List.of(LIKE, ILIKE, NOT_LIKE, NOT_ILIKE)) {
				call(restriction + " " + term, () -> getOutcome(() -> find(DBModule.TRIAL_DB, criteria(where("trial.name", restriction, term)), null)));
			}
		}
		for (String filter : List.of("%", "_", "L-O", "l_o", "\\", "\\-", "\\\\", "%\\%")) {
			call("filter " + filter, () -> getOutcome(() -> find(DBModule.TRIAL_DB, criteria(), psf(null, null, "id", true, "name", filter))));
		}
	}

	@Test
	public void enumerations() throws Exception {
		for (CriterionRestriction restriction : List.of(EQ, NE, LIKE, NOT_LIKE, ILIKE, NOT_ILIKE)) {
			for (String term : List.of("INTEGER", "integer", "%TE%", "unknown")) {
				call(restriction + " " + term, () -> getOutcome(() -> find(DBModule.INPUT_FIELD_DB, criteria(where("inputField.fieldType", restriction, term)), null)));
			}
		}
		for (CriterionRestriction restriction : List.of(IS_NULL, IS_NOT_NULL)) {
			call(restriction.name(), () -> getOutcome(() -> find(DBModule.TRIAL_DB, criteria(where("trial.randomization", restriction)), null)));
		}
	}

	/**
	 * Encrypted texts are found by the hashes of their parts.
	 */
	@Test
	public void encryptedTexts() throws Exception {
		searchAndCount("part, in a set", () -> new CriterionInstantVO[] { where("proband.personParticulars.firstNameHash", LIKE, "Anna"), tie(EXCEPT),
				where("proband.personParticulars.firstNameHash", LIKE, "Maria") });
		searchAndCount("part or part", () -> new CriterionInstantVO[] { where("proband.personParticulars.firstNameHash", LIKE, "Maria"),
				or(where("proband.personParticulars.lastNameHash", LIKE, "Muster")) });
		searchAndCount("not a part, page", psf(1, 2, "id", false),
				() -> new CriterionInstantVO[] { where("proband.personParticulars.firstNameHash", NOT_LIKE, "Maria"), and(where("proband.person", EQ, true)) });
	}

	@Test
	public void largeNumbers() throws Exception {
		for (String key : List.of("inputField.minSelections", "inputField.longPreset", "inputField.longLowerLimit")) {
			for (CriterionRestriction restriction : List.of(EQ, NE, LT, GT)) {
				call(key + " " + restriction, () -> getOutcome(() -> find(DBModule.INPUT_FIELD_DB, criteria(where(key, restriction, Integer.MAX_VALUE + 1l)), null)));
			}
		}
	}

	/**
	 * A term without its value finds nothing, or fails where it cannot be empty.
	 */
	@Test
	public void withoutValue() throws Exception {
		for (String key : List.of("trial.name", "trial.randomization", "trial.dutySelfAllocationLocked", "trial.dutySelfAllocationLockedUntil", "trial.department.id", "trial.blockingPeriod")) {
			for (CriterionRestriction restriction : List.of(EQ, NE, GT, LIKE, ILIKE, NOT_LIKE)) {
				call(key + " " + restriction, () -> getOutcome(() -> find(DBModule.TRIAL_DB, criteria(where(key, restriction)), null)));
			}
		}
		for (String key : List.of("inputField.floatPreset", "inputField.datePreset", "inputField.timePreset", "inputField.longPreset")) {
			call(key, () -> getOutcome(() -> find(DBModule.INPUT_FIELD_DB, criteria(where(key, EQ)), null)));
		}
	}
}
