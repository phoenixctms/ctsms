// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.lang.reflect.Proxy;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.AnimalContactParticulars;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.ECRF;
import org.phoenixctms.ctsms.domain.ECRFField;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntry;
import org.phoenixctms.ctsms.domain.ECRFFieldStatusEntryDao;
import org.phoenixctms.ctsms.domain.ECRFFieldValue;
import org.phoenixctms.ctsms.domain.ECRFFieldValueDao;
import org.phoenixctms.ctsms.domain.ECRFStatusEntry;
import org.phoenixctms.ctsms.domain.InputFieldValue;
import org.phoenixctms.ctsms.domain.KeyPair;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.ProbandContactParticulars;
import org.phoenixctms.ctsms.domain.ProbandListEntry;
import org.phoenixctms.ctsms.domain.Signature;
import org.phoenixctms.ctsms.domain.Trial;
import org.phoenixctms.ctsms.domain.User;
import org.phoenixctms.ctsms.enumeration.KeyPairAlgorithm;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.ServiceExceptionCodes;
import org.phoenixctms.ctsms.vo.SignatureVO;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The current eCRF and trial signatures: what they find, and who can make and check them.
 */
public class EcrfSignatureTest {

	private static final Timestamp NOW = Timestamp.valueOf("2026-12-22 10:00:00.123");
	private java.security.KeyPair keys;
	private java.security.KeyPair otherKeys;
	private SecretKey siteKey;
	private Department site;
	private Department otherSite;
	private User signee;
	private Proband proband;
	private ECRFStatusEntry form;
	private ArrayList<ECRFFieldValue> values;
	private ECRFFieldValueDao valueDao;
	private ECRFFieldStatusEntryDao issueDao;

	@BeforeClass
	public void createKeys() throws Exception {
		keys = CryptoUtil.createKeyPair();
		otherKeys = CryptoUtil.createKeyPair();
	}

	private static Department department(long id) {
		Department result = Department.Factory.newInstance();
		result.setId(id);
		result.setNameL10nKey("site_" + id);
		return result;
	}

	private static User user(long id, Department department, java.security.KeyPair keys) {
		User result = User.Factory.newInstance();
		result.setId(id);
		result.setName("user_" + id);
		result.setDepartment(department);
		KeyPair keyPair = KeyPair.Factory.newInstance();
		keyPair.setId(id + 1l);
		keyPair.setAlgorithm(CryptoUtil.KEY_PAIR_ALGORITHM);
		keyPair.setPublicKey(keys.getPublic().getEncoded());
		keyPair.setOwner(result);
		result.setKeyPair(keyPair);
		return result;
	}

	private ECRFFieldValue value(long id, String text) {
		InputFieldValue inputFieldValue = InputFieldValue.Factory.newInstance();
		inputFieldValue.setId(id + 1l);
		inputFieldValue.setStringValue(text);
		ECRFField field = ECRFField.Factory.newInstance();
		field.setId(id + 2l);
		ECRFFieldValue result = ECRFFieldValue.Factory.newInstance();
		result.setId(id);
		result.setEcrfField(field);
		result.setValue(inputFieldValue);
		result.setModifiedTimestamp(new Timestamp(NOW.getTime() - 1000l));
		result.setModifiedUser(signee);
		return result;
	}

	private void setName(SecretKey key, String firstName, String lastName) throws Exception {
		ProbandContactParticulars particulars = proband.getPersonParticulars();
		CipherText cipherText = CryptoUtil.encrypt(key, CoreUtil.serialize(firstName));
		particulars.setFirstNameIv(cipherText.getIv());
		particulars.setEncryptedFirstName(cipherText.getCipherText());
		cipherText = CryptoUtil.encrypt(key, CoreUtil.serialize(lastName));
		particulars.setLastNameIv(cipherText.getIv());
		particulars.setEncryptedLastName(cipherText.getCipherText());
		Date dateOfBirth = new SimpleDateFormat("yyyy-MM-dd").parse("1980-02-29");
		cipherText = CryptoUtil.encrypt(key, CoreUtil.serialize(dateOfBirth));
		particulars.setDateOfBirthIv(cipherText.getIv());
		particulars.setEncryptedDateOfBirth(cipherText.getCipherText());
	}

	@BeforeMethod
	public void createForm() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		CoreUtil.clearUserContext();
		site = department(1l);
		otherSite = department(2l);
		siteKey = CryptoUtil.createRandomKey();
		signee = user(10l, site, keys);
		proband = Proband.Factory.newInstance();
		proband.setId(20l);
		proband.setPerson(true);
		proband.setDepartment(site);
		proband.setPersonParticulars(ProbandContactParticulars.Factory.newInstance());
		setName(siteKey, "Ada", "Lovelace");
		ProbandListEntry listEntry = ProbandListEntry.Factory.newInstance();
		listEntry.setId(30l);
		listEntry.setProband(proband);
		ECRF ecrf = ECRF.Factory.newInstance();
		ecrf.setId(40l);
		ecrf.setTitle("vital signs");
		form = ECRFStatusEntry.Factory.newInstance();
		form.setId(50l);
		form.setEcrf(ecrf);
		form.setListEntry(listEntry);
		values = new ArrayList<ECRFFieldValue>();
		values.add(value(200l, "b"));
		values.add(value(100l, "a"));
		valueDao = (ECRFFieldValueDao) Proxy.newProxyInstance(ECRFFieldValueDao.class.getClassLoader(), new Class[] { ECRFFieldValueDao.class },
				(proxy, method, args) -> new ArrayList<ECRFFieldValue>(values));
		issueDao = (ECRFFieldStatusEntryDao) Proxy.newProxyInstance(ECRFFieldStatusEntryDao.class.getClassLoader(), new Class[] { ECRFFieldStatusEntryDao.class },
				(proxy, method, args) -> new ArrayList<ECRFFieldStatusEntry>());
	}

	@AfterMethod
	public void clear() {
		CoreUtil.clearUserContext();
	}

	private void login(User user, java.security.KeyPair userKeys, SecretKey departmentKey) throws Exception {
		CoreUtil.clearUserContext();
		CoreUtil.getUserContext().setUser(user, null);
		CoreUtil.getUserContext().setPrivateKey(userKeys.getPrivate());
		CoreUtil.getUserContext().setDepartmentKey(departmentKey);
	}

	private Signature newSignature() {
		Signature result = Signature.Factory.newInstance();
		result.setSignee(CoreUtil.getUser());
		result.setTimestamp(NOW);
		return result;
	}

	private Signature sign() throws Exception {
		login(signee, keys, siteKey);
		Signature result = newSignature();
		result.setEcrfStatusEntry(form);
		EcrfSignature.sign(result, valueDao, issueDao);
		return result;
	}

	private String verify(Signature signature) throws Exception {
		return EcrfSignature.verify(signature, null, valueDao, issueDao).toString();
	}

	private String verifyFromOtherSite(Signature signature) throws Exception {
		login(user(11l, otherSite, otherKeys), otherKeys, CryptoUtil.createRandomKey());
		return verify(signature);
	}

	@Test
	public void testValid() throws Exception {
		Signature signature = sign();
		Assert.assertEquals(signature.getModule(), EcrfSignature.MODULE);
		Assert.assertEquals(signature.getAlgorithm(), EntitySignature.ALGORITHM);
		Assert.assertSame(signature.getKeyPair(), signee.getKeyPair());
		Assert.assertEquals(verify(signature), "valid");
		// the order of the rows and a record version of the subject do not matter, nor does encrypting the name again
		values.add(values.remove(0));
		proband.setVersion(7l);
		setName(siteKey, "Ada", "Lovelace");
		Assert.assertEquals(verify(signature), "valid");
		// a subject is not to be guessed from the digest: the salt is another one each time
		Assert.assertNotEquals(sign().getSubjectDigest(), signature.getSubjectDigest());
		StringBuilder comment = new StringBuilder();
		Assert.assertTrue(EcrfSignature.verify(signature, comment, valueDao, issueDao).isValid());
		Assert.assertFalse(comment.toString().contains("Lovelace"));
	}

	@Test
	public void testContentChanged() throws Exception {
		Signature signature = sign();
		values.get(0).getValue().setStringValue("c");
		Assert.assertEquals(verify(signature), "content changed since");
		values.get(0).getValue().setStringValue("b");
		Assert.assertEquals(verify(signature), "valid");
		values.remove(0);
		Assert.assertEquals(verify(signature), "content changed since");
	}

	@Test
	public void testRowsUpToATime() throws Exception {
		Signature signature = sign();
		ECRFFieldValue later = value(300l, "later");
		later.setModifiedTimestamp(new Timestamp(NOW.getTime() + 1l));
		Assert.assertFalse(EcrfSignature.isModifiedAfter(form, NOW, valueDao, issueDao));
		values.add(later);
		Assert.assertTrue(EcrfSignature.isModifiedAfter(form, NOW, valueDao, issueDao));
		Assert.assertEquals(verify(signature), "content changed since");
		Assert.assertTrue(EcrfSignature.verify(signature, siteKey, NOW, null, valueDao, issueDao).isValid());
		// an earlier signature made again
		EcrfSignature.sign(signature, keys.getPrivate(), siteKey, NOW, valueDao, issueDao);
		Assert.assertTrue(EcrfSignature.verify(signature, siteKey, NOW, null, valueDao, issueDao).isValid());
		Assert.assertEquals(verify(signature), "content changed since");
	}

	@Test
	public void testNotAuthentic() throws Exception {
		Signature signature = sign();
		form.setId(51l);
		Assert.assertEquals(verify(signature), "not authentic");
		form.setId(50l);
		signature.setTimestamp(new Timestamp(NOW.getTime() + 1l));
		Assert.assertEquals(verify(signature), "not authentic");
		signature.setTimestamp(NOW);
		Assert.assertEquals(verify(signature), "valid");
		// digests replaced along with the content
		values.get(0).getValue().setStringValue("c");
		signature.setContentDigest(sign().getContentDigest());
		Assert.assertEquals(verify(signature), "not authentic");
		values.get(0).getValue().setStringValue("b");
		// signed by somebody else
		signature = sign();
		User other = user(12l, site, otherKeys);
		signature.setSignee(other);
		Assert.assertEquals(verify(signature), "not authentic");
		signature.setKeyPair(other.getKeyPair());
		Assert.assertEquals(verify(signature), "not authentic");
	}

	@Test
	public void testSignatureOutlivesItsKeyPair() throws Exception {
		Signature signature = sign();
		signee.setKeyPair(user(10l, site, otherKeys).getKeyPair());
		Assert.assertEquals(verify(signature), "valid");
	}

	@Test
	public void testSubjectChanged() throws Exception {
		Signature signature = sign();
		setName(siteKey, "Ada", "King");
		Assert.assertEquals(verify(signature), "subject changed since");
		setName(siteKey, "Ada", "Lovelace");
		proband.setBlinded(true);
		Assert.assertEquals(verify(signature), "subject changed since");
		// seen from every site
		Assert.assertEquals(verifyFromOtherSite(signature), "subject changed since");
	}

	@Test
	public void testUserOfAnotherSite() throws Exception {
		Signature signature = sign();
		Assert.assertEquals(verifyFromOtherSite(signature), "subject not checkable");
		SignatureVO vo = new SignatureVO();
		EcrfSignature.verify(signature, null, valueDao, issueDao).toSignatureVO(vo);
		Assert.assertFalse(vo.getValid());
		Assert.assertTrue(SignatureVerification.isOnlySubjectNotCheckable(vo));
		values.get(0).getValue().setStringValue("c");
		Assert.assertEquals(verify(signature), "content changed since, subject not checkable");
		EcrfSignature.verify(signature, null, valueDao, issueDao).toSignatureVO(vo);
		Assert.assertFalse(SignatureVerification.isOnlySubjectNotCheckable(vo));
		// cannot sign for the subject
		Signature refused = newSignature();
		refused.setEcrfStatusEntry(form);
		try {
			EcrfSignature.sign(refused, valueDao, issueDao);
			Assert.fail("signed for a subject of another site");
		} catch (ServiceException e) {
			Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.CANNOT_SIGN_PROBAND_OF_OTHER_DEPARTMENT);
		}
		// but once it is blinded
		proband.setBlinded(true);
		proband.getPersonParticulars().setAlias("A-1");
		EcrfSignature.sign(refused, valueDao, issueDao);
		Assert.assertNull(refused.getEncryptedSubjectSalt());
		Assert.assertEquals(verify(refused), "valid");
		login(signee, keys, siteKey);
		Assert.assertEquals(verify(refused), "valid");
		proband.getPersonParticulars().setAlias("A-2");
		Assert.assertEquals(verify(refused), "subject changed since");
	}

	@Test
	public void testAnimalAndSubjectWithoutParticulars() throws Exception {
		proband.setPersonParticulars(null);
		Signature signature = sign();
		Assert.assertNull(signature.getEncryptedSubjectSalt());
		Assert.assertEquals(verifyFromOtherSite(signature), "valid");
		proband.setPerson(false);
		AnimalContactParticulars particulars = AnimalContactParticulars.Factory.newInstance();
		particulars.setAnimalName("Dolly");
		proband.setAnimalParticulars(particulars);
		Assert.assertEquals(verify(signature), "subject changed since");
		signature = sign();
		Assert.assertEquals(verifyFromOtherSite(signature), "valid");
		particulars.setAnimalName("Polly");
		Assert.assertEquals(verify(signature), "subject changed since");
	}

	@Test
	public void testSubjectMovesToAnotherSite() throws Exception {
		Signature signature = sign();
		SecretKey newKey = CryptoUtil.createRandomKey();
		setName(newKey, "Ada", "Lovelace");
		proband.setDepartment(otherSite);
		Assert.assertTrue(EcrfSignature.reEncryptSubjectSalt(signature, siteKey, newKey));
		Assert.assertEquals(verify(signature), "subject not checkable");
		login(user(11l, otherSite, otherKeys), otherKeys, newKey);
		Assert.assertEquals(verify(signature), "valid");
	}

	@Test
	public void testFormGivenToASubjectOfAnotherSite() throws Exception {
		Signature signature = sign();
		SecretKey otherKey = CryptoUtil.createRandomKey();
		setName(otherKey, "Grace", "Hopper");
		proband.setDepartment(otherSite);
		Assert.assertTrue(EcrfSignature.removeSubjectSalt(signature));
		Assert.assertEquals(verify(signature), "subject changed since");
		login(user(11l, otherSite, otherKeys), otherKeys, otherKey);
		Assert.assertEquals(verify(signature), "subject changed since");
		// the new subject can move on
		Assert.assertFalse(EcrfSignature.reEncryptSubjectSalt(signature, otherKey, CryptoUtil.createRandomKey()));
	}

	@Test
	public void testOutdatedKeyPairCannotSign() throws Exception {
		signee.getKeyPair().setAlgorithm(KeyPairAlgorithm.RSA_1024);
		try {
			sign();
			Assert.fail("signed with an outdated key pair");
		} catch (ServiceException e) {
			Assert.assertEquals(e.getErrorCode(), ServiceExceptionCodes.SIGNATURE_KEY_PAIR_OUTDATED);
		}
	}

	@Test
	public void testTrial() throws Exception {
		login(signee, keys, siteKey);
		Trial trial = Trial.Factory.newInstance();
		trial.setId(60l);
		trial.setName("trial");
		trial.setDepartment(site);
		ProbandListEntry listEntry = form.getListEntry();
		listEntry.addEcrfStatusEntries(form);
		trial.addProbandListEntries(listEntry);
		Signature signature = newSignature();
		signature.setTrial(trial);
		TrialSignature.sign(signature);
		Assert.assertEquals(signature.getModule(), TrialSignature.MODULE);
		Assert.assertEquals(TrialSignature.verify(signature, null).toString(), "valid");
		// not signed
		trial.setVersion(3l);
		setName(siteKey, "Ada", "King");
		listEntry.setVersion(2l);
		Assert.assertEquals(TrialSignature.verify(signature, null).toString(), "valid");
		listEntry.setPosition(2l);
		Assert.assertEquals(TrialSignature.verify(signature, null).toString(), "content changed since");
		listEntry.setPosition(0l);
		form.setRepeatIndex(1l);
		Assert.assertEquals(TrialSignature.verify(signature, null).toString(), "content changed since");
		form.setRepeatIndex(null);
		trial.setId(61l);
		Assert.assertEquals(TrialSignature.verify(signature, null).toString(), "not authentic, content changed since");
	}
}
