// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.util.Arrays;
import java.util.Date;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.domain.AnimalContactParticulars;
import org.phoenixctms.ctsms.domain.Proband;
import org.phoenixctms.ctsms.domain.ProbandContactParticulars;
import org.phoenixctms.ctsms.domain.Signature;

/**
 * The subject of a signed eCRF by a digest of its own. A person that is not blinded is signed with the name and the date
 * of birth, which are stored encrypted with the key of the subject's site: a digest of them alone would let who reads the
 * database test guessed names, so it is made with a random salt, stored encrypted with the same key. Every other subject
 * (blinded: id and alias; an animal; a subject without particulars: the id) is signed without salt, and everybody can
 * check it.
 */
final class SignedSubject {

	private final static int SALT_LENGTH = 32;

	private SignedSubject() {
	}

	/**
	 * The subject is signed with values encrypted for its site.
	 */
	static boolean isEncrypted(Proband proband) {
		return proband.isPerson() && !proband.isBlinded() && proband.getPersonParticulars() != null;
	}

	private static byte[] getDigest(Proband proband, SecretKey departmentKey, byte[] salt) throws Exception {
		SignedContent content = new SignedContent();
		// the form that is signed is part of the digest
		if (proband.isPerson()) {
			ProbandContactParticulars particulars = proband.getPersonParticulars();
			if (particulars == null) {
				content.text("form", "id").number("id", proband.getId());
			} else if (proband.isBlinded()) {
				content.text("form", "person alias").number("id", proband.getId()).text("alias", particulars.getAlias());
			} else {
				content.text("form", "person").text("salt", SignedContent.toHex(salt)).number("id", proband.getId())
						.text("firstName", (String) CryptoUtil.decryptValue(particulars.getFirstNameIv(), departmentKey, particulars.getEncryptedFirstName()))
						.text("lastName", (String) CryptoUtil.decryptValue(particulars.getLastNameIv(), departmentKey, particulars.getEncryptedLastName()))
						.date("dateOfBirth", (Date) CryptoUtil.decryptValue(particulars.getDateOfBirthIv(), departmentKey, particulars.getEncryptedDateOfBirth()));
			}
		} else {
			AnimalContactParticulars particulars = proband.getAnimalParticulars();
			if (particulars == null) {
				content.text("form", "id").number("id", proband.getId());
			} else if (proband.isBlinded()) {
				content.text("form", "animal alias").number("id", proband.getId()).text("alias", particulars.getAlias());
			} else {
				content.text("form", "animal").number("id", proband.getId()).text("name", particulars.getAnimalName()).date("dateOfBirth", particulars.getDateOfBirth());
			}
		}
		return content.getDigest();
	}

	/**
	 * Sets the digest of the subject, and the salt it was made with.
	 *
	 * @param departmentKey of the subject's site, not needed if the subject is not signed with encrypted values
	 */
	static void sign(Signature signature, Proband proband, SecretKey departmentKey) throws Exception {
		if (isEncrypted(proband)) {
			if (departmentKey == null) {
				throw new IllegalArgumentException("the key of the subject's site is required");
			}
			byte[] salt = CryptoUtil.createRandomBytes(SALT_LENGTH);
			signature.setSubjectDigest(getDigest(proband, departmentKey, salt));
			CipherText cipherText = CryptoUtil.encrypt(departmentKey, salt);
			signature.setSubjectSaltIv(cipherText.getIv());
			signature.setEncryptedSubjectSalt(cipherText.getCipherText());
		} else {
			signature.setSubjectDigest(getDigest(proband, null, null));
			signature.setSubjectSaltIv(null);
			signature.setEncryptedSubjectSalt(null);
		}
	}

	/**
	 * @param departmentKey of the subject's site, null if it is not at hand
	 * @return null if the subject cannot be checked
	 */
	static Boolean isChanged(Signature signature, Proband proband, SecretKey departmentKey) throws Exception {
		boolean encrypted = signature.getEncryptedSubjectSalt() != null;
		if (encrypted != isEncrypted(proband)) {
			// e.g. blinded since: seen without the key
			return true;
		}
		byte[] digest;
		if (encrypted) {
			if (departmentKey == null) {
				return null;
			}
			try {
				digest = getDigest(proband, departmentKey, CryptoUtil.decrypt(signature.getSubjectSaltIv(), departmentKey, signature.getEncryptedSubjectSalt()));
			} catch (Exception e) {
				// stored with another key
				return null;
			}
		} else {
			digest = getDigest(proband, null, null);
		}
		return !Arrays.equals(digest, signature.getSubjectDigest());
	}

	/**
	 * The signed form is given to a subject of another site. The salt is encrypted for the site before: nobody could check
	 * the subject, nor could the salt move with it. Without the salt, a person is seen to be another one.
	 */
	static boolean removeSalt(Signature signature) {
		if (signature.getEncryptedSubjectSalt() == null) {
			return false;
		}
		signature.setSubjectSaltIv(null);
		signature.setEncryptedSubjectSalt(null);
		return true;
	}

	/**
	 * The subject moves to another site.
	 */
	static boolean reEncryptSalt(Signature signature, SecretKey oldDepartmentKey, SecretKey newDepartmentKey) throws Exception {
		if (signature.getEncryptedSubjectSalt() == null) {
			return false;
		}
		CipherText cipherText = CryptoUtil.encrypt(newDepartmentKey, CryptoUtil.decrypt(signature.getSubjectSaltIv(), oldDepartmentKey, signature.getEncryptedSubjectSalt()));
		signature.setSubjectSaltIv(cipherText.getIv());
		signature.setEncryptedSubjectSalt(cipherText.getCipherText());
		return true;
	}
}
