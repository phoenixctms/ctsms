// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.security;

import java.util.HashMap;

import org.phoenixctms.ctsms.util.CommonUtil;

/**
 * The columns with the search hashes of encrypted values. The column is part of what is hashed (see
 * CryptoUtil.hashForSearch), so the same value has other hashes in another column. For that reason the name of a table
 * or column here must never change without storing its hashes again.
 */
public enum SearchHashColumn {

	BANK_ACCOUNT_ACCOUNT_HOLDER_NAME("bank_account", "account_holder_name_hash"),
	BANK_ACCOUNT_ACCOUNT_NUMBER("bank_account", "account_number_hash"),
	BANK_ACCOUNT_BANK_CODE_NUMBER("bank_account", "bank_code_number_hash"),
	BANK_ACCOUNT_BANK_NAME("bank_account", "bank_name_hash"),
	BANK_ACCOUNT_BIC("bank_account", "bic_hash"),
	BANK_ACCOUNT_IBAN("bank_account", "iban_hash"),
	DIAGNOSIS_COMMENT("diagnosis", "comment_hash"),
	FILE_COMMENT("file", "comment_hash"),
	FILE_FILE_NAME("file", "file_name_hash"),
	FILE_TITLE("file", "title_hash"),
	JOB_FILE_NAME("job", "file_name_hash"),
	JOURNAL_ENTRY_COMMENT("journal_entry", "comment_hash"),
	JOURNAL_ENTRY_TITLE("journal_entry", "title_hash"),
	MEDICATION_COMMENT("medication", "comment_hash"),
	MONEY_TRANSFER_COMMENT("money_transfer", "comment_hash"),
	PROBAND_ADDRESS_CARE_OF("proband_address", "care_of_hash"),
	PROBAND_ADDRESS_CITY_NAME("proband_address", "city_name_hash"),
	PROBAND_ADDRESS_COUNTRY_NAME("proband_address", "country_name_hash"),
	PROBAND_ADDRESS_DOOR_NUMBER("proband_address", "door_number_hash"),
	PROBAND_ADDRESS_ENTRANCE("proband_address", "entrance_hash"),
	PROBAND_ADDRESS_HOUSE_NUMBER("proband_address", "house_number_hash"),
	PROBAND_ADDRESS_PROVINCE("proband_address", "province_hash"),
	PROBAND_ADDRESS_STREET_NAME("proband_address", "street_name_hash"),
	PROBAND_ADDRESS_ZIP_CODE("proband_address", "zip_code_hash"),
	PROBAND_CONTACT_DETAIL_VALUE_COMMENT("proband_contact_detail_value", "comment_hash"),
	PROBAND_CONTACT_DETAIL_VALUE_VALUE("proband_contact_detail_value", "value_hash"),
	PROBAND_CONTACT_PARTICULARS_CITIZENSHIP("proband_contact_particulars", "citizenship_hash"),
	PROBAND_CONTACT_PARTICULARS_COMMENT("proband_contact_particulars", "comment_hash"),
	PROBAND_CONTACT_PARTICULARS_DATE_OF_BIRTH("proband_contact_particulars", "date_of_birth_hash"),
	PROBAND_CONTACT_PARTICULARS_FILE_NAME("proband_contact_particulars", "file_name_hash"),
	PROBAND_CONTACT_PARTICULARS_FIRST_NAME("proband_contact_particulars", "first_name_hash"),
	PROBAND_CONTACT_PARTICULARS_FIRST_NAME_NORMALIZED("proband_contact_particulars", "first_name_normalized_hash"),
	PROBAND_CONTACT_PARTICULARS_LAST_NAME("proband_contact_particulars", "last_name_hash"),
	PROBAND_CONTACT_PARTICULARS_LAST_NAME_NORMALIZED("proband_contact_particulars", "last_name_normalized_hash"),
	PROBAND_LIST_STATUS_ENTRY_REASON("proband_list_status_entry", "reason_hash"),
	PROBAND_STATUS_ENTRY_COMMENT("proband_status_entry", "comment_hash"),
	PROBAND_TAG_VALUE_VALUE("proband_tag_value", "value_hash"),
	PROCEDURE_COMMENT("procedure", "comment_hash");

	/**
	 * What CryptoUtil appends to the tokens of a hash. The hashes of before are AES blocks and nothing else, so the length
	 * of a hash tells which of the two it is.
	 */
	static final byte[] FORMAT_SUFFIX = new byte[] { 1 };
	static final int TOKEN_LENGTH = 16;
	private static final HashMap<String, SearchHashColumn> PROPERTIES = new HashMap<String, SearchHashColumn>();
	static {
		SearchHashColumn[] columns = values();
		for (int i = 0; i < columns.length; i++) {
			PROPERTIES.put(getPropertyKey(columns[i].getEntityName(), columns[i].getPropertyName()), columns[i]);
		}
	}

	private static String getPropertyKey(String entityName, String propertyName) {
		return entityName + "." + propertyName;
	}

	private static String toCamelCase(String name) {
		StringBuilder result = new StringBuilder();
		String[] words = name.split("_");
		for (int i = 0; i < words.length; i++) {
			result.append(i > 0 ? CommonUtil.capitalizeFirstChar(words[i], true) : words[i]);
		}
		return result.toString();
	}

	/**
	 * @param entityClass the entity or its implementation
	 * @return null if the property is no search hash
	 */
	public static SearchHashColumn fromProperty(Class<?> entityClass, String propertyName) {
		Class<?> current = entityClass;
		while (current != null) {
			SearchHashColumn column = PROPERTIES.get(getPropertyKey(current.getSimpleName(), propertyName));
			if (column != null) {
				return column;
			}
			current = current.getSuperclass();
		}
		return null;
	}

	/**
	 * @return null if the column is no search hash
	 */
	public static SearchHashColumn fromColumn(String tableName, String columnName) {
		SearchHashColumn[] columns = values();
		for (int i = 0; i < columns.length; i++) {
			if (columns[i].tableName.equals(tableName) && columns[i].columnName.equals(columnName)) {
				return columns[i];
			}
		}
		return null;
	}

	/**
	 * The SQL condition for a hash of before, which only the token of before (CryptoUtil.legacyHashForSearchFilter) finds.
	 */
	public static String getLegacySql(String column) {
		return "octet_length(" + column + ") % " + TOKEN_LENGTH + " = 0";
	}

	/**
	 * The SQL expression for the position of a token in a hash. Each row is searched for the token of its format. A null hash
	 * gives null.
	 *
	 * @param legacyToken the token of before, a parameter
	 * @param token       the parameter that follows it
	 */
	public static String getPositionSql(String legacyToken, String token, String column) {
		return "position(case when " + getLegacySql(column) + " then " + legacyToken + " else " + token + " end in " + column + ")";
	}

	private final String tableName;
	private final String columnName;

	private SearchHashColumn(String tableName, String columnName) {
		this.tableName = tableName;
		this.columnName = columnName;
	}

	public String getTableName() {
		return tableName;
	}

	public String getColumnName() {
		return columnName;
	}

	/**
	 * The table and the column, as they are hashed.
	 */
	public String getQualifiedName() {
		return tableName + "." + columnName;
	}

	public String getEntityName() {
		return CommonUtil.capitalizeFirstChar(toCamelCase(tableName), true);
	}

	public String getPropertyName() {
		return toCamelCase(columnName);
	}
}
