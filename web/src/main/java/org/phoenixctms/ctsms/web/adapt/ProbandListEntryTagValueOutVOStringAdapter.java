package org.phoenixctms.ctsms.web.adapt;

import java.util.Collection;
import java.util.Date;

import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;

public class ProbandListEntryTagValueOutVOStringAdapter extends InputFieldValueStringAdapter<ProbandListEntryTagValueOutVO> {

	public ProbandListEntryTagValueOutVOStringAdapter(int textClipMaxLength) {
		super(textClipMaxLength);
	}

	@Override
	protected boolean getBooleanValue(ProbandListEntryTagValueOutVO value) {
		return value.getBooleanValue();
	}

	@Override
	protected Date getDateValue(ProbandListEntryTagValueOutVO value) {
		return value.getDateValue();
	}

	@Override
	protected String getFileName(ProbandListEntryTagValueOutVO value) {
		return value.getFileValue() != null ? value.getFileValue().getFileName() : null;
	}

	@Override
	protected Long getFileSize(ProbandListEntryTagValueOutVO value) {
		return value.getFileValue() != null ? value.getFileValue().getSize() : null;
	}

	@Override
	protected Double getFloatValue(ProbandListEntryTagValueOutVO value) {
		return value.getFloatValue();
	}

	@Override
	protected InputFieldOutVO getInputField(ProbandListEntryTagValueOutVO value) {
		return value != null ? value.getTag().getField() : null;
	}

	@Override
	protected Long getLongValue(ProbandListEntryTagValueOutVO value) {
		return value.getLongValue();
	}

	@Override
	protected Collection<InputFieldSelectionSetValueOutVO> getSelectionSetValues(
			ProbandListEntryTagValueOutVO value) {
		return value.getSelectionValues();
	}

	@Override
	protected String getTextValue(ProbandListEntryTagValueOutVO value) {
		return value.getTextValue();
	}

	@Override
	protected Date getTimestampValue(ProbandListEntryTagValueOutVO value) {
		return value.getTimestampValue();
	}

	@Override
	protected Date getTimeValue(ProbandListEntryTagValueOutVO value) {
		return value.getTimeValue();
	}

	@Override
	protected LightInputFieldUnitOutVO getUnit(ProbandListEntryTagValueOutVO value) {
		return value.getUnit();
	}
}
