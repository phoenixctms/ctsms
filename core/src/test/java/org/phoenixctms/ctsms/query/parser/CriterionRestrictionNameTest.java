// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.query.parser;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Properties;

import org.phoenixctms.ctsms.UserContext;
import org.phoenixctms.ctsms.domain.CriterionRestrictionDao;
import org.phoenixctms.ctsms.enumeration.CriterionRestriction;
import org.phoenixctms.ctsms.enumeration.CriterionTie;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The comparison operators are named in the user's language. A criterion with a localized operator name, such as the German
 * "wie (Groß-/Kleinschr. egal)", must parse for users of that language, also when users of another language parsed before.
 */
public class CriterionRestrictionNameTest {

	private static final String BUNDLE = "ctsms-criterionrestrictions";
	// the operators whose names are words, and in German contain "Groß-/Kleinschr."
	private static final CriterionRestriction[] WORD_RESTRICTIONS = new CriterionRestriction[] { CriterionRestriction.LIKE, CriterionRestriction.ILIKE,
			CriterionRestriction.NOT_LIKE, CriterionRestriction.NOT_ILIKE, CriterionRestriction.REGEX, CriterionRestriction.IREGEX, CriterionRestriction.NOT_REGEX,
			CriterionRestriction.NOT_IREGEX };
	private static final String[] TIE_NAMES = new String[] { "∧", "∨", "∪", "∩", "∖", "(", ")" };
	private static final CriterionTie[] TIES = new CriterionTie[] { CriterionTie.AND, CriterionTie.OR, CriterionTie.UNION, CriterionTie.INTERSECT, CriterionTie.EXCEPT,
			CriterionTie.LEFT_PARENTHESIS, CriterionTie.RIGHT_PARENTHESIS };
	// made-up criterion parts: a property name, and a value closed by a parenthesis on the next line, as the query agent writes it
	private static final String PROPERTY = "Diagnosis code ";
	private static final String VALUE = "E10%";
	private Locale userLocale;

	private static Properties labels(String suffix) throws IOException {
		Properties labels = new Properties();
		InputStream in = CriterionRestrictionNameTest.class.getClassLoader().getResourceAsStream(BUNDLE + suffix + ".properties");
		Assert.assertNotNull(in, BUNDLE + suffix + ".properties");
		try {
			// a properties file is ISO-8859-1 with \\u escapes, which load() decodes
			labels.load(in);
		} finally {
			in.close();
		}
		return labels;
	}

	// every name the parser knows for the restrictions of a language: the labels and the keys
	private static String[] names(Properties labels) {
		ArrayList<String> names = new ArrayList<String>();
		for (CriterionRestriction restriction : CriterionRestriction.values()) {
			names.add(restriction.name());
			String label = labels.getProperty(restriction.name());
			if (label != null) {
				names.add(label);
			}
		}
		return names.toArray(new String[names.size()]);
	}

	private static void assertParses(Properties labels, String language) {
		String[] names = names(labels);
		for (CriterionRestriction restriction : WORD_RESTRICTIONS) {
			String label = labels.getProperty(restriction.name());
			Assert.assertNotNull(label, language + " " + restriction);
			String text = PROPERTY + label + " " + VALUE + "\n)";
			Assert.assertEquals(CriterionText.matchRestrictionName(text, PROPERTY.length(), names), label, language + " " + restriction);
			int valueStart = PROPERTY.length() + label.length() + 1;
			int valueEnd = CriterionText.scanValueEnd(text, valueStart, TIE_NAMES, TIES);
			Assert.assertEquals(text.substring(valueStart, valueEnd).trim(), VALUE, language + " " + restriction);
		}
	}

	@BeforeMethod
	public void saveUserLocale() {
		userLocale = CoreUtil.getUserContext().getLocale();
	}

	@AfterMethod
	public void restoreUserLocale() {
		CoreUtil.getUserContext().setLocale(userLocale);
	}

	@Test
	public void testEnglishNamesParse() throws IOException {
		assertParses(labels(""), "English");
	}

	@Test
	public void testGermanNamesParse() throws IOException {
		Properties german = labels("_de");
		Assert.assertEquals(german.getProperty(CriterionRestriction.ILIKE.name()), "wie (Groß-/Kleinschr. egal)");
		assertParses(german, "German");
	}

	@Test
	public void testGermanNameIsNoEnglishName() throws IOException {
		// what went wrong when the parser knew the English names only
		String text = PROPERTY + labels("_de").getProperty(CriterionRestriction.ILIKE.name()) + " " + VALUE + "\n)";
		Assert.assertNull(CriterionText.matchRestrictionName(text, PROPERTY.length(), names(labels(""))));
	}

	@Test
	public void testParserNamesFollowTheUserLanguage() throws Exception {
		// Spring creates L10nUtil and sets its bundle names; its constructor is private
		Constructor<L10nUtil> constructor = L10nUtil.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		constructor.newInstance().setCriterionRestrictionsBundleBasename(BUNDLE);
		CriterionSyntaxParser parser = new CriterionSyntaxParser();
		parser.setCriterionRestrictionDao(restrictionDao());
		String english = labels("").getProperty(CriterionRestriction.ILIKE.name());
		String german = labels("_de").getProperty(CriterionRestriction.ILIKE.name());
		UserContext context = CoreUtil.getUserContext();
		// an English user first: the parser is a singleton, and kept the first caller's names for all users
		context.setLocale(Locale.ENGLISH);
		Assert.assertEquals(parser.getRestrictionNameMap().get(CriterionRestriction.ILIKE), english);
		context.setLocale(Locale.GERMAN);
		Assert.assertEquals(parser.getRestrictionNameMap().get(CriterionRestriction.ILIKE), german);
		context.setLocale(Locale.ENGLISH);
		Assert.assertEquals(parser.getRestrictionNameMap().get(CriterionRestriction.ILIKE), english);
	}

	// the restrictions as the DAO loads them, with their keys as the label keys
	private static CriterionRestrictionDao restrictionDao() {
		final Collection<org.phoenixctms.ctsms.domain.CriterionRestriction> restrictions = new ArrayList<org.phoenixctms.ctsms.domain.CriterionRestriction>();
		long id = 1;
		for (CriterionRestriction restriction : CriterionRestriction.values()) {
			org.phoenixctms.ctsms.domain.CriterionRestriction entity = org.phoenixctms.ctsms.domain.CriterionRestriction.Factory.newInstance();
			entity.setId(Long.valueOf(id++));
			entity.setRestriction(restriction);
			entity.setNameL10nKey(restriction.name());
			restrictions.add(entity);
		}
		final HashMap<String, Object> results = new HashMap<String, Object>();
		results.put("loadAllSorted", restrictions);
		return (CriterionRestrictionDao) Proxy.newProxyInstance(CriterionRestrictionDao.class.getClassLoader(), new Class<?>[] { CriterionRestrictionDao.class },
				new InvocationHandler() {

					@Override
					public Object invoke(Object proxy, Method method, Object[] args) {
						if (results.containsKey(method.getName())) {
							return results.get(method.getName());
						}
						throw new UnsupportedOperationException(method.getName());
					}
				});
	}
}
