package org.phoenixctms.ctsms.executable.xls;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.phoenixctms.ctsms.domain.InputField;
import org.phoenixctms.ctsms.domain.InputFieldDao;
import org.phoenixctms.ctsms.domain.InputFieldUnit;
import org.phoenixctms.ctsms.domain.InputFieldUnitDao;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.fileprocessors.xls.RowProcessor;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.InputFieldUnitInVO;
import org.springframework.beans.factory.annotation.Autowired;

public class InputFieldUnitRowProcessor extends RowProcessor {

	private static class UnitRow {

		private final String[] values;
		private final long rowNumber;

		private UnitRow(String[] values, long rowNumber) {
			this.values = values;
			this.rowNumber = rowNumber;
		}
	}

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
	// the rows by input field name; the limits depend on the field type, which is known only when the input field row is processed
	private final HashMap<String, ArrayList<UnitRow>> unitRowMap;
	private boolean sheetFound;
	@Autowired
	protected InputFieldDao inputFieldDao;
	@Autowired
	protected InputFieldUnitDao inputFieldUnitDao;

	public InputFieldUnitRowProcessor() {
		super();
		filterDupes = false;
		acceptCommentsIndex = 0;
		unitRowMap = new HashMap<String, ArrayList<UnitRow>>();
	}

	private String getTextValue(String[] values, int index) {
		String value = getColumnValue(values, index);
		return CommonUtil.isEmptyString(value) ? null : value;
	}

	@Override
	public String getSheetName() {
		return SHEET_NAME;
	}

	/**
	 * The units read for a field, or null to leave its units as they are if the workbook has no units sheet (exported before units existed).
	 */
	public Set<InputFieldUnitInVO> getUnits(String fieldName, InputFieldType fieldType) throws Exception {
		if (!sheetFound) {
			return null;
		}
		LinkedHashSet<InputFieldUnitInVO> result = new LinkedHashSet<InputFieldUnitInVO>();
		ArrayList<UnitRow> rows = unitRowMap.get(fieldName);
		if (rows == null) {
			return result;
		}
		InputField inputField = inputFieldDao.searchUniqueNameL10nKey(fieldName);
		long position = 0l;
		Iterator<UnitRow> it = rows.iterator();
		while (it.hasNext()) {
			UnitRow row = it.next();
			String value = getTextValue(row.values, VALUE_COLUMN_INDEX);
			String name = getTextValue(row.values, NAME_COLUMN_INDEX);
			InputFieldUnitInVO unitIn = new InputFieldUnitInVO();
			if (inputField != null) {
				unitIn.setFieldId(inputField.getId());
				Iterator<InputFieldUnit> unitsIt = inputFieldUnitDao.findByFieldValue(inputField.getId(), value).iterator();
				if (unitsIt.hasNext()) {
					InputFieldUnit unit = unitsIt.next();
					unitIn.setId(unit.getId());
					unitIn.setVersion(unit.getVersion());
				}
			}
			unitIn.setValue(value);
			unitIn.setName(name != null ? name : value);
			unitIn.setLocalized(Boolean.parseBoolean(getColumnValue(row.values, LOCALIZED_COLUMN_INDEX)));
			unitIn.setPreset(Boolean.parseBoolean(getColumnValue(row.values, PRESET_COLUMN_INDEX)));
			String positionText = getTextValue(row.values, POSITION_COLUMN_INDEX);
			position = positionText != null ? Long.parseLong(positionText) : position + 1l;
			unitIn.setPosition(position);
			String lowerLimit = getTextValue(row.values, LOWER_LIMIT_COLUMN_INDEX);
			String upperLimit = getTextValue(row.values, UPPER_LIMIT_COLUMN_INDEX);
			if (InputFieldType.INTEGER.equals(fieldType)) {
				unitIn.setLongLowerLimit(lowerLimit != null ? Long.valueOf(lowerLimit) : null);
				unitIn.setLongUpperLimit(upperLimit != null ? Long.valueOf(upperLimit) : null);
			} else {
				unitIn.setFloatLowerLimit(lowerLimit != null ? Double.valueOf(lowerLimit) : null);
				unitIn.setFloatUpperLimit(upperLimit != null ? Double.valueOf(upperLimit) : null);
			}
			unitIn.setValidationErrorMsg(getTextValue(row.values, VALIDATION_ERROR_MSG_COLUMN_INDEX));
			context.addPdfText(this, row.rowNumber, "name", unitIn.getName());
			context.addPdfText(this, row.rowNumber, "validation error message", unitIn.getValidationErrorMsg());
			result.add(unitIn);
		}
		return result;
	}

	@Override
	public void init() throws Throwable {
		super.init();
		unitRowMap.clear();
		sheetFound = false;
	}

	@Override
	protected int lineHashCode(String[] values) {
		HashCodeBuilder builder = new HashCodeBuilder(1249046965, -82296885);
		for (int i = 0; i < COLUMN_COUNT; i++) {
			builder.append(getColumnValue(values, i));
		}
		return builder.toHashCode();
	}

	@Override
	public void postProcess() {
	}

	@Override
	protected boolean processHeaderRow(String[] values) throws Throwable {
		sheetFound = true;
		return super.processHeaderRow(values);
	}

	@Override
	protected int processRow(String[] values, long rowNumber) throws Throwable {
		String fieldName = getColumnValue(values, FIELD_NAME_COLUMN_INDEX);
		ArrayList<UnitRow> rows = unitRowMap.get(fieldName);
		if (rows == null) {
			rows = new ArrayList<UnitRow>();
			unitRowMap.put(fieldName, rows);
		}
		rows.add(new UnitRow(values, rowNumber));
		jobOutput.println("unit for field '" + fieldName + "' read: " + getColumnValue(values, VALUE_COLUMN_INDEX));
		return 1;
	}

	@Override
	protected boolean testNotNullRowFields(String[] values, long rowNumber) {
		if (CommonUtil.isEmptyString(getColumnValue(values, FIELD_NAME_COLUMN_INDEX))) {
			return false;
		}
		if (CommonUtil.isEmptyString(getColumnValue(values, VALUE_COLUMN_INDEX))) {
			jobOutput.println("row " + rowNumber + ": empty value");
			return false;
		}
		return true;
	}
}
