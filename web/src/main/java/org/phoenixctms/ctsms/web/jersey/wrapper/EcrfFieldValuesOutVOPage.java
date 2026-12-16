package org.phoenixctms.ctsms.web.jersey.wrapper;

import java.io.Serializable;
import java.util.Collection;

import com.google.gson.annotations.SerializedName;

/**
 * The saved values with the status entry id of the form they were saved in, to be sent with the next change of this form.
 */
public class EcrfFieldValuesOutVOPage<OUTVO extends Serializable, JsonVO extends Serializable> extends JsValuesOutVOPage<OUTVO, JsonVO> {

	@SerializedName("ecrf_status_entry_id")
	private Long ecrfStatusEntryId;

	public EcrfFieldValuesOutVOPage(Collection<OUTVO> rows, Collection<JsonVO> jsRows, Long ecrfStatusEntryId) {
		super(rows, jsRows, null);
		setEcrfStatusEntryId(ecrfStatusEntryId);
	}

	public Long getEcrfStatusEntryId() {
		return ecrfStatusEntryId;
	}

	public void setEcrfStatusEntryId(Long ecrfStatusEntryId) {
		this.ecrfStatusEntryId = ecrfStatusEntryId;
	}
}
