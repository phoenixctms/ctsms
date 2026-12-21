package org.phoenixctms.ctsms.web.adapt;

import java.util.Collection;
import java.util.Date;

import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;

public class InquiryValueOutVOStringAdapter extends InputFieldValueStringAdapter<InquiryValueOutVO> {

	public InquiryValueOutVOStringAdapter(int textClipMaxLength) {
		super(textClipMaxLength);
	}

	@Override
	protected boolean getBooleanValue(InquiryValueOutVO value) {
		return value.getBooleanValue();
	}

	@Override
	protected Date getDateValue(InquiryValueOutVO value) {
		return value.getDateValue();
	}

	@Override
	protected String getFileName(InquiryValueOutVO value) {
		return value.getFileValue() != null ? value.getFileValue().getFileName() : null;
	}

	@Override
	protected Long getFileSize(InquiryValueOutVO value) {
		return value.getFileValue() != null ? value.getFileValue().getSize() : null;
	}

	@Override
	protected Double getFloatValue(InquiryValueOutVO value) {
		return value.getFloatValue();
	}

	@Override
	protected InputFieldOutVO getInputField(InquiryValueOutVO value) {
		return value != null ? value.getInquiry().getField() : null;
	}

	@Override
	protected Long getLongValue(InquiryValueOutVO value) {
		return value.getLongValue();
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> getSelectionSetValues(
			InquiryValueOutVO value) {
		return value.getSelectionValues();
	}

	@Override
	protected String getTextValue(InquiryValueOutVO value) {
		return value.getTextValue();
	}

	@Override
	protected Date getTimestampValue(InquiryValueOutVO value) {
		return value.getTimestampValue();
	}

	@Override
	protected Date getTimeValue(InquiryValueOutVO value) {
		return value.getTimeValue();
	}

	@Override
	protected LightInputFieldUnitOutVO getUnit(InquiryValueOutVO value) {
		return value.getUnit();
	}
}
