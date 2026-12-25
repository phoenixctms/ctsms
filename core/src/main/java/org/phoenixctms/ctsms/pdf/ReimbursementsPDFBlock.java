package org.phoenixctms.ctsms.pdf;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;

import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.DefaultMessages;
import org.phoenixctms.ctsms.util.DefaultSettings;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.MessageCodes;
import org.phoenixctms.ctsms.util.SettingCodes;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.BankAccountOutVO;
import org.phoenixctms.ctsms.vo.MoneyTransferByBankAccountSummaryDetailVO;
import org.phoenixctms.ctsms.vo.MoneyTransferByCostTypeSummaryDetailVO;
import org.phoenixctms.ctsms.vo.MoneyTransferByPaymentMethodSummaryDetailVO;
import org.phoenixctms.ctsms.vo.MoneyTransferSummaryVO;
import org.phoenixctms.ctsms.vo.PaymentMethodVO;
import org.phoenixctms.ctsms.vo.ProbandAddressOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.TrialTagVO;
import org.phoenixctms.ctsms.vo.TrialTagValueOutVO;

public class ReimbursementsPDFBlock {

	public enum BlockType {
		NEW_REIMBURSEMENT,
		NEW_PAGE,
		RECIPIENT_ADDRESS,
		SENDER_ADDRESS,
		FIRST_PAGE_DATE,
		FIRST_PAGE_SUBJECT,
		SALUTATION,
		TRIAL_TITLE,
		RETURN_ADDRESS,
		SECOND_PAGE_DATE,
		SECOND_PAGE_SUBJECT,
		TRIAL_TAGS,
		MONEY_TRANSFER_TABLE_HEAD,
		BANK_ACCOUNT_TABLE_ROW,
		PAYMENT_METHOD_TABLE_ROW,
		SIGNATURE_TOTAL,
		SPACER,
	}

	protected static String getAmount(Long departmentId, Double amount) {
		if (amount != null) {
			return L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.AMOUNT_LABEL, PDFUtil.DEFAULT_LABEL, amount,
					Settings.getString(SettingCodes.CURRENCY_SYMBOL, Bundle.SETTINGS, DefaultSettings.CURRENCY_SYMBOL));
		}
		return "";
	}

	protected static String getTrialTagName(Long departmentId, TrialTagVO tag) {
		return L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.TRIAL_TAG_NAME_LABEL, PDFUtil.DEFAULT_LABEL,
				L10nUtil.getTrialTagName(Locales.REIMBURSEMENTS_PDF, tag.getNameL10nKey()));
	}

	protected MoneyTransferByBankAccountSummaryDetailVO byBankAccountSummaryDetail;
	protected MoneyTransferByPaymentMethodSummaryDetailVO byPaymentMethodSummaryDetail;
	protected MoneyTransferSummaryVO summary;
	protected ProbandAddressOutVO address;
	protected ProbandOutVO proband;
	protected TrialOutVO trial;
	protected Collection<TrialTagValueOutVO> trialTagValues;
	protected Date now;
	protected BlockType type;
	protected boolean firstTableRow;
	protected boolean lastTableRow;
	protected boolean newPage = false;

	public ReimbursementsPDFBlock() {
		type = BlockType.SPACER;
	}

	public ReimbursementsPDFBlock(BlockType type) {
		this.type = type;
	}

	public ReimbursementsPDFBlock(Collection<TrialTagValueOutVO> trialTagValues) {
		this.trialTagValues = trialTagValues;
		this.type = BlockType.TRIAL_TAGS;
	}

	public ReimbursementsPDFBlock(Date now, BlockType type) {
		this.now = now;
		this.type = type;
	}

	public ReimbursementsPDFBlock(MoneyTransferByBankAccountSummaryDetailVO byBankAccountSummaryDetail, boolean first, boolean last) {
		this.byBankAccountSummaryDetail = byBankAccountSummaryDetail;
		this.type = BlockType.BANK_ACCOUNT_TABLE_ROW;
		this.firstTableRow = first;
		this.lastTableRow = last;
	}

	public ReimbursementsPDFBlock(MoneyTransferByPaymentMethodSummaryDetailVO byPaymentMethodSummaryDetail, boolean first, boolean last) {
		this.byPaymentMethodSummaryDetail = byPaymentMethodSummaryDetail;
		this.type = BlockType.PAYMENT_METHOD_TABLE_ROW;
		this.firstTableRow = first;
		this.lastTableRow = last;
	}

	public ReimbursementsPDFBlock(ProbandAddressOutVO address, ProbandOutVO proband, BlockType type) {
		this.address = address;
		this.proband = proband;
		this.type = type;
	}

	public ReimbursementsPDFBlock(ProbandOutVO proband, BlockType type) {
		this.proband = proband;
		this.type = type;
	}

	public ReimbursementsPDFBlock(ProbandOutVO proband, MoneyTransferSummaryVO summary) {
		this.proband = proband;
		this.summary = summary;
		this.type = BlockType.SIGNATURE_TOTAL;
	}

	public ReimbursementsPDFBlock(TrialOutVO trial, BlockType type) {
		this.trial = trial;
		this.type = type;
	}

	public ReimbursementsPDFBlock(TrialOutVO trial, ProbandOutVO proband, BlockType type) {
		this.proband = proband;
		this.trial = trial;
		this.type = type;
	}

	protected String getBankAccount(Long departmentId) {
		StringBuilder sb = new StringBuilder();
		if (byBankAccountSummaryDetail != null) {
			BankAccountOutVO bankAccount = byBankAccountSummaryDetail.getBankAccount();
			if (bankAccount.isDecrypted()) {
				if (bankAccount.getNa()) {
					sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.ACCOUNT_HOLDER_NAME_NA_LABEL, PDFUtil.DEFAULT_LABEL));
					sb.append(PDFUtil.PDF_LINE_BREAK);
					sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BANK_NAME_NA_LABEL, PDFUtil.DEFAULT_LABEL));
					sb.append(PDFUtil.PDF_LINE_BREAK);
					sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BIC_NA_LABEL, PDFUtil.DEFAULT_LABEL));
					sb.append(PDFUtil.PDF_LINE_BREAK);
					sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.IBAN_NA_LABEL, PDFUtil.DEFAULT_LABEL));
				} else {
					sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.ACCOUNT_HOLDER_NAME_LABEL, PDFUtil.DEFAULT_LABEL,
							bankAccount.getAccountHolderName()));
					sb.append(PDFUtil.PDF_LINE_BREAK);
					sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BANK_NAME_LABEL, PDFUtil.DEFAULT_LABEL,
							bankAccount.getBankName()));
					if (!CommonUtil.isEmptyString(bankAccount.getBic())) {
						sb.append(PDFUtil.PDF_LINE_BREAK);
						sb.append(
								L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BIC_LABEL, PDFUtil.DEFAULT_LABEL, bankAccount.getBic()));
					}
					if (!CommonUtil.isEmptyString(bankAccount.getIban())) {
						sb.append(PDFUtil.PDF_LINE_BREAK);
						sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.IBAN_LABEL, PDFUtil.DEFAULT_LABEL,
								bankAccount.getIban()));
					}
					if (!CommonUtil.isEmptyString(bankAccount.getBankCodeNumber())) {
						sb.append(PDFUtil.PDF_LINE_BREAK);
						sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BANK_CODE_NUMBER_LABEL, PDFUtil.DEFAULT_LABEL,
								bankAccount.getBankCodeNumber()));
					}
					if (!CommonUtil.isEmptyString(bankAccount.getAccountNumber())) {
						sb.append(PDFUtil.PDF_LINE_BREAK);
						sb.append(L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.ACCOUNT_NUMBER_LABEL, PDFUtil.DEFAULT_LABEL,
								bankAccount.getAccountNumber()));
					}
				}
			} else {
				sb.append(L10nUtil.getString(MessageCodes.ENCRYPTED_BANK_ACCOUNT_NAME, DefaultMessages.ENCRYPTED_PROBAND_ADDRESS));
			}
		}
		return sb.toString();
	}

	protected String getBodyGenderSpecificSalutation(Long departmentId) {
		return CommonUtil.getGenderSpecificSalutation(proband,
				L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BODY_MALE_SALUTATION, PDFUtil.DEFAULT_LABEL),
				L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.BODY_FEMALE_SALUTATION, PDFUtil.DEFAULT_LABEL));
	}

	protected String getCareOf() {
		if (address != null) {
			if (address.isDecrypted()) {
				return address.getCareOf();
			}
		}
		return "";
	}

	/**
	 * The department of the proband: its home country decides on the country line of the addresses (the other settings
	 * of the document are those of the department of the trial).
	 */
	protected Long getProbandDepartmentId() {
		return proband != null && proband.getDepartment() != null ? proband.getDepartment().getId() : null;
	}

	protected String getCountryName() {
		if (address != null) {
			if (address.isDecrypted()) {
				return address.getCountryName();
			}
		}
		return "";
	}

	protected String getGenderSpecificSalutation(Long departmentId) {
		return CommonUtil.getGenderSpecificSalutation(proband,
				L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.MALE_SALUTATION, PDFUtil.DEFAULT_LABEL),
				L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFLabelCodes.FEMALE_SALUTATION, PDFUtil.DEFAULT_LABEL));
	}

	public float getHeight(ReimbursementsPDFBlockCursor cursor) throws Exception {
		return renderBlock(null, cursor);
	}

	protected String getPaymentMethod() {
		if (byPaymentMethodSummaryDetail != null) {
			PaymentMethodVO methodVO = byPaymentMethodSummaryDetail.getMethod();
			return L10nUtil.getPaymentMethodName(Locales.REIMBURSEMENTS_PDF, methodVO.getNameL10nKey());
		}
		return "";
	}

	protected String getPaymentMethods() {
		StringBuilder result = new StringBuilder();
		if (summary != null) {
			Iterator<MoneyTransferByPaymentMethodSummaryDetailVO> it = summary.getTotalsByPaymentMethods().iterator();
			while (it.hasNext()) {
				MoneyTransferByPaymentMethodSummaryDetailVO detail = it.next();
				if (detail.getTotal() > 0.0d) {
					if (result.length() > 0) {
						result.append(", ");
					}
					result.append(L10nUtil.getPaymentMethodName(Locales.REIMBURSEMENTS_PDF, detail.getMethod().getNameL10nKey()));
				}
			}
		}
		return result.toString();
	}

	public ProbandOutVO getProband() {
		return proband;
	}

	protected String getProbandName(boolean withTitles, boolean withFirstName) {
		return CommonUtil.getProbandName(proband, withTitles, withFirstName,
				L10nUtil.getString(MessageCodes.ENCRYPTED_PROBAND_NAME, DefaultMessages.ENCRYPTED_PROBAND_NAME),
				L10nUtil.getString(MessageCodes.NEW_BLINDED_PROBAND_NAME, DefaultMessages.NEW_BLINDED_PROBAND_NAME),
				L10nUtil.getString(MessageCodes.BLINDED_PROBAND_NAME, DefaultMessages.BLINDED_PROBAND_NAME));
	}

	protected String getSignatureLabel(Long departmentId) {
		if (proband != null) {
			return L10nUtil.getReimbursementsPDFLabel(
					Locales.REIMBURSEMENTS_PDF, departmentId,
					ReimbursementsPDFLabelCodes.SIGNATURE_ANNOTATION,
					PDFUtil.DEFAULT_LABEL,
					getProbandName(true, true),
					now == null ? null
							: Settings.getSimpleDateFormat(ReimbursementsPDFSettingCodes.SIGNATURE_DATE_PATTERN, Bundle.REIMBURSEMENTS_PDF, departmentId,
									ReimbursementsPDFDefaultSettings.SIGNATURE_DATE_PATTERN, Locales.REIMBURSEMENTS_PDF,
									Settings.getBoolean(ReimbursementsPDFSettingCodes.DATE_USER_TIME_ZONE, Bundle.REIMBURSEMENTS_PDF, departmentId, ReimbursementsPDFDefaultSettings.DATE_USER_TIME_ZONE))
									.format(now));
		}
		return "";
	}

	protected String getStreetNameHouseNumberEntranceDoornumber() {
		StringBuilder sb = new StringBuilder();
		if (address != null) {
			if (address.isDecrypted()) {
				StringBuilder hed = new StringBuilder();
				CommonUtil.appendString(sb, address.getStreetName(), null, "?");
				CommonUtil.appendString(hed, address.getHouseNumber(), null, "?");
				CommonUtil.appendString(hed, address.getEntrance(), "/");
				CommonUtil.appendString(hed, address.getDoorNumber(), "/");
				CommonUtil.appendString(sb, hed.toString(), " ");
			} else {
				sb.append(L10nUtil.getString(MessageCodes.ENCRYPTED_PROBAND_ADDRESS, DefaultMessages.ENCRYPTED_PROBAND_ADDRESS));
			}
		}
		return sb.toString();
	}

	public TrialOutVO getTrial() {
		return trial;
	}

	public BlockType getType() {
		return type;
	}

	protected String getZipCodeCityName() {
		if (address != null) {
			if (address.isDecrypted()) {
				return CommonUtil.getZipCity(address.getProvince(), address.getZipCode(), address.getCityName());
			}
		}
		return "";
	}

	public boolean isLastTableRow() {
		return lastTableRow;
	}

	public float renderBlock(PDPageContentStream contentStream, ReimbursementsPDFBlockCursor cursor) throws Exception {
		float x;
		float x1;
		float x2;
		float y;
		float y1;
		float y2;
		float y3;
		String line;
		String line1;
		String line2;
		String line3;
		String line4;
		String line5;
		String line6;
		float height;
		Iterator it = null;
		double total;
		switch (type) {
			case RECIPIENT_ADDRESS:
				line1 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RECIPIENT_ADDRESS_LINE1, PDFUtil.DEFAULT_LABEL);
				line2 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RECIPIENT_ADDRESS_LINE2, PDFUtil.DEFAULT_LABEL,
						getGenderSpecificSalutation(cursor.getDepartmentId()), getProbandName(true, true));
				line3 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RECIPIENT_ADDRESS_LINE6, PDFUtil.DEFAULT_LABEL, getCareOf());
				line4 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RECIPIENT_ADDRESS_LINE3, PDFUtil.DEFAULT_LABEL,
						getStreetNameHouseNumberEntranceDoornumber());
				line5 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RECIPIENT_ADDRESS_LINE4, PDFUtil.DEFAULT_LABEL,
						getZipCodeCityName(), getCountryName());
				line6 = "";
				if (!PDFUtil.isInland(getProbandDepartmentId(), getCountryName())) {
					line6 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RECIPIENT_ADDRESS_LINE5, PDFUtil.DEFAULT_LABEL,
							getCountryName().toUpperCase());
				}
				x = cursor.getBlockX();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.ADDRESS_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.ADDRESS_Y);
				if (!CommonUtil.isEmptyString(line1)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line1, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				if (!CommonUtil.isEmptyString(line2)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line2, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				if (!CommonUtil.isEmptyString(line3)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line3, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				if (!CommonUtil.isEmptyString(line4)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line4, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				if (!CommonUtil.isEmptyString(line5)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line5, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				if (!CommonUtil.isEmptyString(line6)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line6, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				height = cursor.getBlockY() - y;
				break;
			case SENDER_ADDRESS:
				line1 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SENDER_ADDRESS_LINE1, PDFUtil.DEFAULT_LABEL);
				line2 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SENDER_ADDRESS_LINE2, PDFUtil.DEFAULT_LABEL,
						getProbandName(true, true));
				line3 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SENDER_ADDRESS_LINE6, PDFUtil.DEFAULT_LABEL, getCareOf());
				line4 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SENDER_ADDRESS_LINE3, PDFUtil.DEFAULT_LABEL,
						getStreetNameHouseNumberEntranceDoornumber());
				line5 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SENDER_ADDRESS_LINE4, PDFUtil.DEFAULT_LABEL,
						getZipCodeCityName(), getCountryName());
				line6 = "";
				if (!PDFUtil.isInland(getProbandDepartmentId(), getCountryName())) {
					line6 = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SENDER_ADDRESS_LINE5, PDFUtil.DEFAULT_LABEL,
							getCountryName().toUpperCase());
				}
				x = cursor.getBlockX() + cursor.getBlockWidth();
				y = cursor.getBlockY();
				if (!CommonUtil.isEmptyString(line1)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line1, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				if (!CommonUtil.isEmptyString(line2)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontE(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line2, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				if (!CommonUtil.isEmptyString(line3)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line3, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				if (!CommonUtil.isEmptyString(line4)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line4, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				if (!CommonUtil.isEmptyString(line5)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line5, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				if (!CommonUtil.isEmptyString(line6)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line6, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				height = cursor.getBlockY() - y;
				break;
			case FIRST_PAGE_DATE:
				line = L10nUtil.getReimbursementsPDFLabel(
						Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFLabelCodes.DATE,
						PDFUtil.DEFAULT_LABEL,
						now == null ? null
								: Settings.getSimpleDateFormat(ReimbursementsPDFSettingCodes.DATE_PATTERN, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.DATE_PATTERN, Locales.REIMBURSEMENTS_PDF,
										Settings.getBoolean(ReimbursementsPDFSettingCodes.DATE_USER_TIME_ZONE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
												ReimbursementsPDFDefaultSettings.DATE_USER_TIME_ZONE))
										.format(now));
				x = cursor.getBlockX() + cursor.getBlockWidth();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.FIRST_PAGE_DATE_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.FIRST_PAGE_DATE_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE11,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				height = cursor.getBlockY() - y;
				break;
			case FIRST_PAGE_SUBJECT:
				if (trial != null) {
					line = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.FIRST_PAGE_SUBJECT, PDFUtil.DEFAULT_LABEL, trial.getName());
				} else {
					line = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.FIRST_PAGE_SUBJECT_NO_TRIAL, PDFUtil.DEFAULT_LABEL);
				}
				x = cursor.getBlockX();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.FIRST_PAGE_SUBJECT_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.FIRST_PAGE_SUBJECT_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontB(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				height = cursor.getBlockY() - y;
				break;
			case SALUTATION:
				line = MessageFormat.format(getBodyGenderSpecificSalutation(cursor.getDepartmentId()), getGenderSpecificSalutation(cursor.getDepartmentId()), getProbandName(true, false));
				x = cursor.getBlockX();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.BODY_SALUTATION_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.BODY_SALUTATION_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE11,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_LEFT);
				}
				height = cursor.getBlockY() - y;
				break;
			case TRIAL_TITLE:
				line = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.TRIAL_TITLE, PDFUtil.DEFAULT_LABEL,
						trial != null ? trial.getTitle() : "");
				x = cursor.getBlockX() + cursor.getBlockWidth() / 2.0f;
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.TRIAL_TITLE_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TRIAL_TITLE_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderMultilineText(contentStream, cursor.getFontC(), PDFUtil.FontSize.SIZE11,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_CENTER, cursor.getBlockWidth());
				}
				height = cursor.getBlockY() - y;
				break;
			case RETURN_ADDRESS:
				line = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.RETURN_ADDRESS, PDFUtil.DEFAULT_LABEL);
				x = cursor.getBlockX();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.ADDRESS_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.ADDRESS_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderMultilineText(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE12,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_LEFT, cursor.getBlockWidth());
				}
				height = cursor.getBlockY() - y;
				break;
			case SECOND_PAGE_DATE:
				line = L10nUtil.getReimbursementsPDFLabel(
						Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFLabelCodes.DATE,
						PDFUtil.DEFAULT_LABEL,
						now == null ? null
								: Settings.getSimpleDateFormat(ReimbursementsPDFSettingCodes.DATE_PATTERN, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.DATE_PATTERN, Locales.REIMBURSEMENTS_PDF,
										Settings.getBoolean(ReimbursementsPDFSettingCodes.DATE_USER_TIME_ZONE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
												ReimbursementsPDFDefaultSettings.DATE_USER_TIME_ZONE))
										.format(now));
				x = cursor.getBlockX() + cursor.getBlockWidth();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.SECOND_PAGE_DATE_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.SECOND_PAGE_DATE_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontA(), PDFUtil.FontSize.SIZE11,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_RIGHT);
				}
				height = cursor.getBlockY() - y;
				break;
			case SECOND_PAGE_SUBJECT:
				if (trial != null) {
					line = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SECOND_PAGE_SUBJECT, PDFUtil.DEFAULT_LABEL, trial.getName(),
							getProbandName(false, true));
				} else {
					line = L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SECOND_PAGE_SUBJECT_NO_TRIAL, PDFUtil.DEFAULT_LABEL,
							getProbandName(false, true));
				}
				x = cursor.getBlockX();
				y = Settings.getFloat(ReimbursementsPDFSettingCodes.SECOND_PAGE_SUBJECT_Y, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.SECOND_PAGE_SUBJECT_Y);
				if (!CommonUtil.isEmptyString(line)) {
					y -= PDFUtil.renderMultilineText(contentStream, cursor.getFontE(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR), line, x, y,
							PDFUtil.Alignment.TOP_LEFT, cursor.getBlockWidth());
				}
				height = cursor.getBlockY() - y;
				break;
			case TRIAL_TAGS:
				y1 = cursor.getBlockY()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_TRIAL_TAGS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.Y_TRIAL_TAGS_INDENT);
				y2 = y1;
				x1 = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_TRIAL_TAGS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.X_TRIAL_TAGS_INDENT);
				x2 = x1
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_TRIAL_TAG_NAME_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_TRIAL_TAG_NAME_WIDTH);
				if (trialTagValues != null) {
					it = trialTagValues.iterator();
					while (it.hasNext()) {
						TrialTagValueOutVO tagValue = (TrialTagValueOutVO) it.next();
						y1 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
								Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
								getTrialTagName(cursor.getDepartmentId(), tagValue.getTag()), x1, y1, PDFUtil.Alignment.TOP_LEFT);
						y2 -= PDFUtil.renderMultilineText(
								contentStream,
								cursor.getFontE(),
								PDFUtil.FontSize.MEDIUM,
								Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
								tagValue.getValue(),
								x2,
								y2,
								PDFUtil.Alignment.TOP_LEFT,
								cursor.getBlockX() + cursor.getBlockWidth()
										- x2
										- Settings.getFloat(ReimbursementsPDFSettingCodes.X_TRIAL_TAGS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
												ReimbursementsPDFDefaultSettings.X_TRIAL_TAGS_INDENT));
						y1 = Math.min(y1, y2);
						if (it.hasNext()) {
							y1 -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_TRIAL_TAGS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.Y_TRIAL_TAGS_INDENT);
						}
						y2 = y1;
					}
				}
				y = y1 - Settings.getFloat(ReimbursementsPDFSettingCodes.Y_TRIAL_TAGS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.Y_TRIAL_TAGS_INDENT);
				height = cursor.getBlockY() - y;
				break;
			case MONEY_TRANSFER_TABLE_HEAD:
				y1 = cursor.getBlockY()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT);
				x = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH) / 2.0f;
				y1 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
						Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFLabelCodes.PAYMENT_METHOD_COLUMN_NAME, PDFUtil.DEFAULT_LABEL),
						x, y1, PDFUtil.Alignment.TOP_CENTER);
				y2 = cursor.getBlockY()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT);
				x = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH)
						+ (cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH)
								- Settings.getFloat(
										ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH))
								/ 2.0f;
				y2 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
						Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFLabelCodes.COST_TYPE_COLUMN_NAME, PDFUtil.DEFAULT_LABEL),
						x, y2, PDFUtil.Alignment.TOP_CENTER);
				y3 = cursor.getBlockY()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT);
				x = cursor.getBlockX()
						+ cursor.getBlockWidth()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH) / 2.0f;
				y3 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
						Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFLabelCodes.AMOUNT_COLUMN_NAME, PDFUtil.DEFAULT_LABEL),
						x, y3, PDFUtil.Alignment.TOP_CENTER);
				y = Math.min(y1, Math.min(y2, y3));
				y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_HEAD_FRAME_INDENT);
				height = cursor.getBlockY() - y;
				PDFUtil.renderFrame(contentStream, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR), cursor.getBlockX(), cursor.getBlockY(), cursor.getBlockWidth(), height,
						PDFUtil.Alignment.TOP_LEFT, Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
						cursor.getBlockX()
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
						cursor.getBlockY(),
						cursor.getBlockX()
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
						cursor.getBlockY() - height, Settings.getFloat(
								ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
						cursor.getBlockX()
								+ cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH),
						cursor.getBlockY(),
						cursor.getBlockX()
								+ cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH),
						cursor.getBlockY() - height, Settings.getFloat(
								ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				break;
			case BANK_ACCOUNT_TABLE_ROW:
			case PAYMENT_METHOD_TABLE_ROW:
				y1 = cursor.getBlockY();
				if (firstTableRow || newPage) {
					y1 -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
				}
				x = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT);
				if (byBankAccountSummaryDetail != null) {
					it = byBankAccountSummaryDetail.getByCostTypes().iterator();
					line = (firstTableRow ? getBankAccount(cursor.getDepartmentId()) : "");
					total = byBankAccountSummaryDetail.getTotal();
				} else if (byPaymentMethodSummaryDetail != null) {
					it = byPaymentMethodSummaryDetail.getByCostTypes().iterator();
					line = (firstTableRow ? getPaymentMethod() : "");
					total = byPaymentMethodSummaryDetail.getTotal();
				} else {
					it = null;
					line = "";
					total = 0.0d;
				}
				y1 -= PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontE(),
						PDFUtil.FontSize.MEDIUM,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						line,
						x,
						y1,
						PDFUtil.Alignment.TOP_LEFT,
						Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH)
								- 2.0f
										* Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
												ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT));
				y2 = cursor.getBlockY();
				if (firstTableRow || newPage) {
					y2 -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
				}
				y3 = y2;
				x1 = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH)
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT);
				x2 = cursor.getBlockX()
						+ cursor.getBlockWidth()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT);
				if (it != null) {
					while (it.hasNext()) {
						MoneyTransferByCostTypeSummaryDetailVO costTypeDetail = (MoneyTransferByCostTypeSummaryDetailVO) it.next();
						if (costTypeDetail.getCount() > 0l) {
							y2 -= PDFUtil.renderMultilineText(
									contentStream,
									cursor.getFontF(),
									PDFUtil.FontSize.MEDIUM,
									Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
											ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
									costTypeDetail.getCostType(),
									x1,
									y2,
									PDFUtil.Alignment.TOP_LEFT,
									x2
											- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
													ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH)
											- x1);
							if (costTypeDetail.getComments().size() > 0) {
								Iterator<String> commentsIt = costTypeDetail.getComments().iterator();
								while (commentsIt.hasNext()) {
									y2 -= PDFUtil.renderMultilineText(
											contentStream,
											cursor.getFontF(),
											PDFUtil.FontSize.SMALL, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
													ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
											commentsIt.next(),
											x1,
											y2,
											PDFUtil.Alignment.TOP_LEFT,
											x2
													- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
															ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH)
													- x1);
								}
							}
							y3 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM, Settings.getColor(
									ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
									getAmount(cursor.getDepartmentId(), costTypeDetail.getTotal()), x2, y3, PDFUtil.Alignment.TOP_RIGHT);
							y2 = Math.min(y2, y3)
									- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
											ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
							y3 = y2;
						}
					}
					y = y2;
				} else {
					y = y2
							- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
				}
				if (lastTableRow) {
					PDFUtil.renderLine(
							contentStream,
							Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
							cursor.getBlockX()
									+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
											ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
							y,
							cursor.getBlockX() + cursor.getBlockWidth(),
							y,
							Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_COLUMN_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_COLUMN_LINE_WIDTH));
					y2 = y
							- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
					y3 = y2;
					y2 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
									Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
							L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFLabelCodes.TOTAL_LABEL, PDFUtil.DEFAULT_LABEL),
							x1, y2, PDFUtil.Alignment.TOP_LEFT);
					y3 -= PDFUtil.renderTextLine(contentStream, cursor.getFontE(), PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
									Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
							L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									getAmount(cursor.getDepartmentId(), total), PDFUtil.DEFAULT_LABEL),
							x2, y3, PDFUtil.Alignment.TOP_RIGHT);
					y = Math.min(y1, Math.min(y2, y3));
					y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
				} else {
					y1 -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
					y = Math.min(y, y1);
				}
				height = cursor.getBlockY() - y;
				if (firstTableRow) {
					PDFUtil.renderLine(contentStream, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR), cursor.getBlockX(), cursor.getBlockY(), cursor.getBlockX() + cursor.getBlockWidth(),
							cursor.getBlockY(), Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				}
				PDFUtil.renderLine(contentStream, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR), cursor.getBlockX(), cursor.getBlockY(), cursor.getBlockX(), cursor.getBlockY() - height,
						Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderLine(contentStream, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR), cursor.getBlockX() + cursor.getBlockWidth(), cursor.getBlockY(),
						cursor.getBlockX() + cursor.getBlockWidth(), cursor.getBlockY() - height,
						Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
						cursor.getBlockX()
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
						cursor.getBlockY(),
						cursor.getBlockX()
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
						cursor.getBlockY() - height, Settings.getFloat(
								ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
						cursor.getBlockX()
								+ cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH),
						cursor.getBlockY(),
						cursor.getBlockX()
								+ cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH),
						cursor.getBlockY() - height, Settings.getFloat(
								ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				if (lastTableRow) {
					PDFUtil.renderLine(contentStream, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR), cursor.getBlockX(), cursor.getBlockY() - height,
							cursor.getBlockX() + cursor.getBlockWidth(), cursor.getBlockY() - height,
							Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				}
				break;
			case SIGNATURE_TOTAL:
				y = cursor.getBlockY()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.Y_TOTALS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.Y_TOTALS_INDENT);
				y -= PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontD(),
						PDFUtil.FontSize.MEDIUM,
						Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.COMPLETE_INSTRUCTION_PARAGRAPH, PDFUtil.DEFAULT_LABEL),
						cursor.getBlockX(),
						y,
						PDFUtil.Alignment.TOP_LEFT,
						cursor.getBlockWidth());
				x = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT);
				x1 = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH)
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT);
				x2 = cursor.getBlockX()
						+ cursor.getBlockWidth()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT);
				y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_TOTALS_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.Y_TOTALS_INDENT);
				y1 = y - Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
				y2 = y1;
				y3 = y1;
				total = summary.getTotal();
				line = getPaymentMethods();
				y1 -= PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontE(),
						PDFUtil.FontSize.MEDIUM,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						line,
						x,
						y1,
						PDFUtil.Alignment.TOP_LEFT,
						Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH)
								- 2.0f
										* Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
												ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_FRAME_INDENT));
				y2 -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.MEDIUM,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
								Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFLabelCodes.TOTAL_LABEL, PDFUtil.DEFAULT_LABEL),
						x1, y2, PDFUtil.Alignment.TOP_LEFT);
				y3 -= PDFUtil.renderTextLine(contentStream, cursor.getFontE(), PDFUtil.FontSize.MEDIUM,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_TEXT_COLOR,
								Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								getAmount(cursor.getDepartmentId(), total), PDFUtil.DEFAULT_LABEL),
						x2, y3, PDFUtil.Alignment.TOP_RIGHT);
				y1 = Math.min(y1, Math.min(y2, y3));
				y1 -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_PAYMENT_TABLE_FRAME_INDENT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.Y_PAYMENT_TABLE_FRAME_INDENT);
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
						cursor.getBlockX()
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
						y,
						cursor.getBlockX()
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_PAYMENT_TABLE_COLUMN_PAYMENT_METHOD_WIDTH),
						y1, Settings.getFloat(
								ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR),
						cursor.getBlockX()
								+ cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH),
						y,
						cursor.getBlockX()
								+ cursor.getBlockWidth()
								- Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_AMOUNT_COLUMN_WIDTH),
						y1, Settings.getFloat(
								ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				PDFUtil.renderFrame(contentStream, Settings.getColor(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_COLOR), cursor.getBlockX(), y, cursor.getBlockWidth(), y - y1,
						PDFUtil.Alignment.TOP_LEFT, Settings.getFloat(ReimbursementsPDFSettingCodes.PAYMENT_TABLE_FRAME_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.PAYMENT_TABLE_FRAME_LINE_WIDTH));
				y = y1 - Settings.getFloat(ReimbursementsPDFSettingCodes.Y_FRAME_UPPER_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.Y_FRAME_UPPER_INDENT_SIGNATURE);
				x = cursor.getBlockX()
						+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_FRAME_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_FRAME_INDENT_SIGNATURE);
				x1 = cursor.getBlockX()
						+ cursor.getBlockWidth()
						- Settings.getFloat(ReimbursementsPDFSettingCodes.X_FRAME_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
								ReimbursementsPDFDefaultSettings.X_FRAME_INDENT_SIGNATURE)
						- Settings.getFloat(ReimbursementsPDFSettingCodes.SIGNATURE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.SIGNATURE_LINE_LENGTH);
				if (Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LINE_LENGTH) > 0.0f) {
					x1 -= Settings.getFloat(ReimbursementsPDFSettingCodes.X_FRAME_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.X_FRAME_INDENT_SIGNATURE)
							+ Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LABEL_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LABEL_WIDTH)
							+ Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LINE_LENGTH);
				}
				y -= PDFUtil.renderMultilineText(
						contentStream,
						cursor.getFontD(),
						PDFUtil.FontSize.MEDIUM,
						Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
						L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SIGNATURE, PDFUtil.DEFAULT_LABEL),
						x,
						y,
						PDFUtil.Alignment.TOP_LEFT,
						x1
								- x
								- Settings.getFloat(ReimbursementsPDFSettingCodes.X_FRAME_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.X_FRAME_INDENT_SIGNATURE));
				y1 = y;
				PDFUtil.renderLine(
						contentStream,
						Settings.getColor(ReimbursementsPDFSettingCodes.FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.FRAME_COLOR),
						x1,
						y,
						x1
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.SIGNATURE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.SIGNATURE_LINE_LENGTH),
						y,
						Settings.getFloat(ReimbursementsPDFSettingCodes.SIGNATURE_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.SIGNATURE_LINE_WIDTH));
				y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_OFFSET_SIGNATURE_ANNOTATION, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.Y_OFFSET_SIGNATURE_ANNOTATION);
				y -= PDFUtil.renderTextLine(
						contentStream,
						cursor.getFontD(),
						PDFUtil.FontSize.TINY,
						Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
						getSignatureLabel(cursor.getDepartmentId()),
						x1
								+ Settings.getFloat(ReimbursementsPDFSettingCodes.SIGNATURE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
										ReimbursementsPDFDefaultSettings.SIGNATURE_LINE_LENGTH) / 2.0f,
						y, PDFUtil.Alignment.TOP_CENTER);
				y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_FRAME_LOWER_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
						ReimbursementsPDFDefaultSettings.Y_FRAME_LOWER_INDENT_SIGNATURE);
				height = cursor.getBlockY() - y;
				if (Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LINE_LENGTH) > 0.0f) {
					y = y1;
					x = x1
							+ Settings.getFloat(ReimbursementsPDFSettingCodes.SIGNATURE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.SIGNATURE_LINE_LENGTH)
							+ Settings.getFloat(ReimbursementsPDFSettingCodes.X_FRAME_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.X_FRAME_INDENT_SIGNATURE);
					x1 = x + Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LABEL_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LABEL_WIDTH);
					PDFUtil.renderMultilineText(
							contentStream,
							cursor.getFontD(),
							PDFUtil.FontSize.MEDIUM,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
							L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.SIGNATURE_DATE, PDFUtil.DEFAULT_LABEL),
							x,
							y,
							PDFUtil.Alignment.BOTTOM_LEFT,
							x1
									- x
									- Settings.getFloat(ReimbursementsPDFSettingCodes.X_FRAME_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
											ReimbursementsPDFDefaultSettings.X_FRAME_INDENT_SIGNATURE));
					PDFUtil.renderLine(contentStream,
							Settings.getColor(ReimbursementsPDFSettingCodes.FRAME_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.FRAME_COLOR), x1, y,
							x1 + Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LINE_LENGTH),
							y,
							Settings.getFloat(ReimbursementsPDFSettingCodes.SIGNATURE_LINE_WIDTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
									ReimbursementsPDFDefaultSettings.SIGNATURE_LINE_WIDTH));
					y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_OFFSET_SIGNATURE_ANNOTATION, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.Y_OFFSET_SIGNATURE_ANNOTATION);
					y -= PDFUtil.renderTextLine(contentStream, cursor.getFontD(), PDFUtil.FontSize.TINY,
							Settings.getColor(ReimbursementsPDFSettingCodes.TEXT_COLOR, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.TEXT_COLOR),
							L10nUtil.getReimbursementsPDFLabel(Locales.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFLabelCodes.DATE_ANNOTATION, PDFUtil.DEFAULT_LABEL),
							x1 + Settings.getFloat(ReimbursementsPDFSettingCodes.DATE_LINE_LENGTH, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.DATE_LINE_LENGTH)
									/ 2.0f,
							y, PDFUtil.Alignment.TOP_CENTER);
					y -= Settings.getFloat(ReimbursementsPDFSettingCodes.Y_FRAME_LOWER_INDENT_SIGNATURE, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(),
							ReimbursementsPDFDefaultSettings.Y_FRAME_LOWER_INDENT_SIGNATURE);
				}
				break;
			case SPACER:
				height = Settings.getFloat(ReimbursementsPDFSettingCodes.SPACER_HEIGHT, Bundle.REIMBURSEMENTS_PDF, cursor.getDepartmentId(), ReimbursementsPDFDefaultSettings.SPACER_HEIGHT);
				break;
			default:
				height = 0.0f;
				break;
		}
		return height;
	}

	public void setNewPage(boolean newPage) {
		this.newPage = newPage;
	}
}