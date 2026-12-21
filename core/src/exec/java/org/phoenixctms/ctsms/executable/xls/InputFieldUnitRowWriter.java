package org.phoenixctms.ctsms.executable.xls;

import java.util.Iterator;

import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.fileprocessors.xls.RowWriter;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.LightInputFieldUnitOutVO;
import org.springframework.beans.factory.annotation.Autowired;

public class InputFieldUnitRowWriter extends RowWriter {

	private final static String SHEET_NAME = "inputfieldunits";
	private final static int FIELD_NAME_COLUMN_INDEX = 0;
	private final static int NAME_COLUMN_INDEX = 1;
	private final static int VALUE_COLUMN_INDEX = 2;
	private final static int LOCALIZED_COLUMN_INDEX = 3;
	private final static int PRESET_COLUMN_INDEX = 4;
	private final static int POSITION_COLUMN_INDEX = 5;
	private final static int LOWER_LIMIT_COLUMN_INDEX = 6;
	private final static int UPPER_LIMIT_COLUMN_INDEX = 7;
	private final static int VALIDATION_ERROR_MSG_COLUMN_INDEX = 8;
	private final static int COLUMN_COUNT = 9;
	@Autowired
	protected InputFieldService inputFieldService;

	public InputFieldUnitRowWriter() {
		super();
	}

	private static String toString(Object value) {
		return value != null ? value.toString() : null;
	}

	@Override
	public String getSheetName() {
		return SHEET_NAME;
	}

	@Override
	public void init() {
		super.init();
		context.getSpreadSheet(this);
	}

	@Override
	public void printRows() throws Throwable {
		printRows(inputFieldService.getInputField(context.getAuth(), context.getEntityId(this)));
	}

	@Override
	public void printHeaderRow() throws Exception {
		String[] values = new String[COLUMN_COUNT];
		values[FIELD_NAME_COLUMN_INDEX] = "input field name";
		values[NAME_COLUMN_INDEX] = "name";
		values[VALUE_COLUMN_INDEX] = "value";
		values[LOCALIZED_COLUMN_INDEX] = "localized";
		values[PRESET_COLUMN_INDEX] = "is preset";
		values[POSITION_COLUMN_INDEX] = "position";
		values[LOWER_LIMIT_COLUMN_INDEX] = "lower limit";
		values[UPPER_LIMIT_COLUMN_INDEX] = "upper limit";
		values[VALIDATION_ERROR_MSG_COLUMN_INDEX] = "validation error message";
		printRow(values, true);
	}

	public void printRows(InputFieldOutVO inputField) throws Throwable {
		boolean isInteger = InputFieldType.INTEGER.equals(inputField.getFieldType().getType());
		Iterator<LightInputFieldUnitOutVO> it = inputField.getUnits().iterator();
		while (it.hasNext()) {
			LightInputFieldUnitOutVO unit = it.next();
			String[] values = new String[COLUMN_COUNT];
			values[FIELD_NAME_COLUMN_INDEX] = inputField.getNameL10nKey();
			values[NAME_COLUMN_INDEX] = unit.getNameL10nKey();
			values[VALUE_COLUMN_INDEX] = unit.getValue();
			values[LOCALIZED_COLUMN_INDEX] = Boolean.toString(unit.getLocalized());
			values[PRESET_COLUMN_INDEX] = Boolean.toString(unit.getPreset());
			values[POSITION_COLUMN_INDEX] = Long.toString(unit.getPosition());
			values[LOWER_LIMIT_COLUMN_INDEX] = isInteger ? toString(unit.getLongLowerLimit()) : toString(unit.getFloatLowerLimit());
			values[UPPER_LIMIT_COLUMN_INDEX] = isInteger ? toString(unit.getLongUpperLimit()) : toString(unit.getFloatUpperLimit());
			values[VALIDATION_ERROR_MSG_COLUMN_INDEX] = unit.getValidationErrorMsgL10nKey();
			printRow(values);
		}
	}
}
