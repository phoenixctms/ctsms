// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import org.phoenixctms.ctsms.vo.SignatureVO;

/**
 * What the verification of a signature found. The signatures of the former modules only tell valid from invalid.
 */
public final class SignatureVerification {

	private final boolean valid;
	private final Boolean authentic;
	private final Boolean contentChanged;
	private final Boolean subjectChanged;
	private final Boolean subjectCheckable;

	/**
	 * Of a former module.
	 */
	SignatureVerification(boolean valid) {
		this.valid = valid;
		authentic = null;
		contentChanged = null;
		subjectChanged = null;
		subjectCheckable = null;
	}

	/**
	 * @param subjectChanged   null if the subject cannot be checked, or if there is none
	 * @param subjectCheckable null if the signature has no subject
	 */
	SignatureVerification(boolean authentic, boolean contentChanged, Boolean subjectChanged, Boolean subjectCheckable) {
		this.authentic = authentic;
		this.contentChanged = contentChanged;
		this.subjectChanged = subjectChanged;
		this.subjectCheckable = subjectCheckable;
		valid = authentic && !contentChanged && !Boolean.TRUE.equals(subjectChanged) && !Boolean.FALSE.equals(subjectCheckable);
	}

	public boolean isValid() {
		return valid;
	}

	/**
	 * Made with the key of the signee, for this record. Null for a former module.
	 */
	public Boolean getAuthentic() {
		return authentic;
	}

	public Boolean getContentChanged() {
		return contentChanged;
	}

	/**
	 * A corrected name or date of birth, or a subject blinded since.
	 */
	public Boolean getSubjectChanged() {
		return subjectChanged;
	}

	/**
	 * False if the name of the subject was signed, and the verifier does not have the key of the subject's site.
	 */
	public Boolean getSubjectCheckable() {
		return subjectCheckable;
	}

	/**
	 * Nothing was found, but the subject could not be checked.
	 */
	public static boolean isOnlySubjectNotCheckable(SignatureVO signature) {
		return Boolean.FALSE.equals(signature.getSubjectCheckable()) && Boolean.TRUE.equals(signature.getAuthentic()) && !Boolean.TRUE.equals(signature.getContentChanged());
	}

	public void toSignatureVO(SignatureVO target) {
		target.setValid(valid);
		target.setAuthentic(authentic);
		target.setContentChanged(contentChanged);
		target.setSubjectChanged(subjectChanged);
		target.setSubjectCheckable(subjectCheckable);
	}

	@Override
	public String toString() {
		if (valid) {
			return "valid";
		}
		if (authentic == null) {
			return "not valid";
		}
		StringBuilder result = new StringBuilder();
		if (!authentic) {
			result.append(", not authentic");
		}
		if (contentChanged) {
			result.append(", content changed since");
		}
		if (Boolean.TRUE.equals(subjectChanged)) {
			result.append(", subject changed since");
		}
		if (Boolean.FALSE.equals(subjectCheckable)) {
			result.append(", subject not checkable");
		}
		return result.substring(2);
	}
}
