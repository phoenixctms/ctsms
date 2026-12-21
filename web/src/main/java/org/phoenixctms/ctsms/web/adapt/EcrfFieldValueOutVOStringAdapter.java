package org.phoenixctms.ctsms.web.adapt;

import java.util.Collection;
import java.util.Date;

import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;

public class EcrfFieldValueOutVOStringAdapter extends InputFieldValueStringAdapter<ECRFFieldValueOutVO> {

	public EcrfFieldValueOutVOStringAdapter() {
		super();
	}

	public EcrfFieldValueOutVOStringAdapter(int textClipMaxLength) {
		super(textClipMaxLength);
	}

	@Override
	protected boolean getBooleanValue(ECRFFieldValueOutVO value) {
		return value.getBooleanValue();
	}

	@Override
	protected Date getDateValue(ECRFFieldValueOutVO value) {
		return value.getDateValue();
	}

	@Override
	protected String getFileName(ECRFFieldValueOutVO value) {
		return value.getFileValue() != null ? value.getFileValue().getFileName() : null;
	}

	@Override
	protected Long getFileSize(ECRFFieldValueOutVO value) {
		return value.getFileValue() != null ? value.getFileValue().getSize() : null;
	}

	@Override
	protected Double getFloatValue(ECRFFieldValueOutVO value) {
		return value.getFloatValue();
	}

	@Override
	protected InputFieldOutVO getInputField(ECRFFieldValueOutVO value) {
		return value != null ? value.getEcrfField().getField() : null;
	}

	@Override
	protected Long getLongValue(ECRFFieldValueOutVO value) {
		return value.getLongValue();
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> getSelectionSetValues(
			ECRFFieldValueOutVO value) {
		return value.getSelectionValues();
	}

	@Override
	protected String getTextValue(ECRFFieldValueOutVO value) {
		return value.getTextValue();
	}

	@Override
	protected Date getTimestampValue(ECRFFieldValueOutVO value) {
		return value.getTimestampValue();
	}

	@Override
	protected Date getTimeValue(ECRFFieldValueOutVO value) {
		return value.getTimeValue();
	}

	@Override
	protected LightInputFieldUnitOutVO getUnit(ECRFFieldValueOutVO value) {
		return value.getUnit();
	}
}
