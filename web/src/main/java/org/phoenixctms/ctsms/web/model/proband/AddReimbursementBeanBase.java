package org.phoenixctms.ctsms.web.model.proband;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.TimeZone;

import javax.faces.application.FacesMessage;
import javax.faces.event.ActionEvent;
import javax.faces.model.SelectItem;

import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.vo.MoneyTransferInVO;
import org.phoenixctms.ctsms.vo.ProbandAddressOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.JSValues;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.context.RequestContext;

public abstract class AddReimbursementBeanBase extends MoneyTransferBeanBase {

	private final static String MONEY_TRANSFER_COMMENT_SEPRATOR = "\n";

	public static void initMoneyTransferDefaultValues(MoneyTransferInVO in, Long probandId, Long trialId) {
		if (in != null) {
			in.setAmount(Settings.getDoubleNullable(SettingCodes.MONEY_TRANSFER_AMOUNT_PRESET, Bundle.SETTINGS, DefaultSettings.MONEY_TRANSFER_AMOUNT_PRESET));
			in.setBankAccountId(null);
			in.setId(null);
			in.setTrialId(trialId);
			in.setCostType(Messages.getString(MessageCodes.MONEY_TRANSFER_COST_TYPE_PRESET));
			in.setMethod(Settings.getPaymentMethod(SettingCodes.MONEY_TRANSFER_METHOD_PRESET, Bundle.SETTINGS, DefaultSettings.MONEY_TRANSFER_METHOD_PRESET));
			in.setProbandId(probandId);
			in.setReasonForPayment(Messages.getString(MessageCodes.REASON_FOR_PAYMENT_PRESET));
			in.setReference(Messages.getString(MessageCodes.REFERENCE_PRESET));
			in.setVoucherCode(Messages.getString(MessageCodes.VOUCHER_CODE_PRESET));
			in.setComment(Messages.getString(MessageCodes.MONEY_TRANSFER_COMMENT_PRESET));
			in.setTransactionTimestamp(new Date());
			in.setPaid(Settings.getBoolean(SettingCodes.MONEY_TRANSFER_PAID_PRESET, Bundle.SETTINGS, DefaultSettings.MONEY_TRANSFER_PAID_PRESET));
			in.setShowComment(Settings.getBoolean(SettingCodes.ADD_REIMBURSEMENT_SHOW_COMMENT, Bundle.SETTINGS, DefaultSettings.ADD_REIMBURSEMENT_SHOW_COMMENT));
			in.setVersion(null);
		}
	}

	protected ProbandOutVO proband;
	protected Long trialId;
	protected Long probandId;
	private ProbandAddressOutVO address;
	private double distance;
	private boolean addTravelExpense;
	private boolean addAccommodationExpense;
	private boolean addTicketExpense;
	private double travelExpenseFactor;
	private boolean travelOneWay;
	private double travelExpenseAmount;
	private double accommodationExpenseAmount;
	private double ticketExpenseAmount;
	private ArrayList<SelectItem> ticketTypes;
	private String ticketType;
	protected boolean addReimbursement;
	protected double reimbursementAmount;

	public AddReimbursementBeanBase() {
		super();
		change();
	}

	@Override
	public String addAction() {
		MoneyTransferInVO backup = new MoneyTransferInVO(in);
		in.setId(null);
		in.setVersion(null);
		sanitizeInVals();
		try {
			out = WebUtil.getServiceLocator().getProbandService().addMoneyTransfer(WebUtil.getAuthentication(), in,
					Settings.getLongNullable(SettingCodes.MAX_COST_TYPES_PER_TRIAL, Bundle.SETTINGS, DefaultSettings.MAX_COST_TYPES_PER_TRIAL));
			initIn();
			initSets(false);
			addOperationSuccessMessage(MessageCodes.ADD_OPERATION_SUCCESSFUL);
			return ADD_OUTCOME;
		} catch (ServiceException | IllegalArgumentException | AuthorisationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (AuthenticationException e) {
			in.copy(backup);
			Messages.addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			WebUtil.publishException(e);
		}
		return ERROR_OUTCOME;
	}

	// the visit start/stop timestamps, in the time zone the user sees them in
	private static String formatCommentDate(Date date) {
		if (date == null) {
			return null;
		}
		DateFormat dateFormat = new SimpleDateFormat(
				Settings.getString(SettingCodes.ADD_REIMBURSEMENT_COMMENT_DATE_PATTERN, Bundle.SETTINGS, DefaultSettings.ADD_REIMBURSEMENT_COMMENT_DATE_PATTERN));
		TimeZone timeZone = WebUtil.getTimeZone();
		if (timeZone != null && Settings.getBoolean(SettingCodes.DATE_TIME_USER_TIME_ZONE, Bundle.SETTINGS, DefaultSettings.DATE_TIME_USER_TIME_ZONE)) {
			dateFormat.setTimeZone(timeZone);
		}
		return dateFormat.format(date);
	}

	protected void appendAccommodationExpenseComment(StringBuilder comment, Date start, Date stop) {
		if (addAccommodationExpense) {
			if (comment.length() > 0) {
				comment.append(MONEY_TRANSFER_COMMENT_SEPRATOR);
			}
			comment.append(Messages.getMessage(
					MessageCodes.ADD_ACCOMMODATION_EXPENSE_COMMENT,
					formatCommentDate(start),
					formatCommentDate(stop),
					accommodationExpenseAmount,
					WebUtil.getCurrencySymbol()));
		}
	}

	protected void appendReimbursementComment(StringBuilder comment, Date start, String title) {
		if (CommonUtil.isEmptyString(title)) {
			title = "";
		}
		if (addReimbursement) {
			if (comment.length() > 0) {
				comment.append(MONEY_TRANSFER_COMMENT_SEPRATOR);
			}
			comment.append(Messages.getMessage(
					MessageCodes.ADD_REIMBURSEMENT_COMMENT,
					formatCommentDate(start),
					title,
					reimbursementAmount,
					WebUtil.getCurrencySymbol()));
		}
	}

	@Override
	protected void appendRequestContextCallbackArgs(boolean operationSuccess) {
		if (operationSuccess && in.getProbandId() != null) {
			RequestContext requestContext = WebUtil.appendRequestContextCallbackTabTitleArgs(null, JSValues.AJAX_MONEY_TRANSFER_TAB_TITLE_BASE64,
					JSValues.AJAX_MONEY_TRANSFER_COUNT,
					MessageCodes.MONEY_TRANSFERS_TAB_TITLE, MessageCodes.MONEY_TRANSFERS_TAB_TITLE_WITH_COUNT, WebUtil.getMoneyTransferCount(in.getProbandId(), null));
			requestContext.addCallbackParam(JSValues.AJAX_OPERATION_SUCCESS.toString(), operationSuccess);
			WebUtil.appendRequestContextCallbackTabTitleArgs(requestContext, JSValues.AJAX_PROBAND_JOURNAL_TAB_TITLE_BASE64, JSValues.AJAX_PROBAND_JOURNAL_ENTRY_COUNT,
					MessageCodes.PROBAND_JOURNAL_TAB_TITLE, MessageCodes.PROBAND_JOURNAL_TAB_TITLE_WITH_COUNT,
					WebUtil.getJournalCountSafe(JournalModule.PROBAND_JOURNAL, in.getProbandId()));
		}
	}

	protected void appendTicketExpenseComment(StringBuilder comment, Date start, String title) {
		if (CommonUtil.isEmptyString(title)) {
			title = "";
		}
		if (addTicketExpense) {
			if (comment.length() > 0) {
				comment.append(MONEY_TRANSFER_COMMENT_SEPRATOR);
			}
			comment.append(Messages.getMessage(
					MessageCodes.ADD_TICKET_EXPENSE_COMMENT,
					formatCommentDate(start),
					title,
					CommonUtil.isEmptyString(ticketType) ? Messages.getString(MessageCodes.EMPTY_TRAVEL_TICKET_TYPE) : ticketType,
					ticketExpenseAmount,
					WebUtil.getCurrencySymbol()));
		}
	}

	protected void appendTravelExpenseComment(StringBuilder comment, Date start, String title) {
		if (CommonUtil.isEmptyString(title)) {
			title = "";
		}
		if (addTravelExpense) {
			if (comment.length() > 0) {
				comment.append(MONEY_TRANSFER_COMMENT_SEPRATOR);
			}
			comment.append(Messages.getMessage(
					MessageCodes.ADD_TRAVEL_EXPENSE_COMMENT,
					formatCommentDate(start),
					title,
					travelOneWay ? "1" : "2",
					distance,
					travelExpenseFactor,
					travelExpenseAmount,
					WebUtil.getCurrencySymbol()));
		}
	}

	public double getAccommodationExpenseAmount() {
		return accommodationExpenseAmount;
	}

	public String getAddReimbursementLabel() {
		String reimbursementTitle = getReimbursementTitle();
		if (CommonUtil.isEmptyString(reimbursementTitle)) {
			return Messages.getString(MessageCodes.ADD_REIMBURSEMENT_LABEL);
		} else {
			return Messages.getMessage(MessageCodes.ADD_REIMBURSEMENT_FOR_LABEL, reimbursementTitle);
		}
	}

	public ProbandAddressOutVO getAddress() {
		return address;
	}

	public String getAddTravelExpenseLabel() {
		if (address != null) {
			return Messages.getMessage(MessageCodes.ADD_TRAVEL_EXPENSE_ADDRESS_LABEL, address.getCivicName());
		} else {
			return Messages.getString(MessageCodes.ADD_TRAVEL_EXPENSE_LABEL);
		}
	}

	protected abstract String getComment();

	public double getDistance() {
		return distance;
	}

	public double getReimbursementAmount() {
		return reimbursementAmount;
	}

	protected abstract String getReimbursementTitle();

	public double getTicketExpenseAmount() {
		return ticketExpenseAmount;
	}

	public String getTicketType() {
		return ticketType;
	}

	public ArrayList<SelectItem> getTicketTypes() {
		return ticketTypes;
	}

	public double getTravelExpenseAmount() {
		return travelExpenseAmount;
	}

	public void handleDistanceOneWayChange() {
		travelExpenseAmount = CommonUtil.multiplyDecimals(travelOneWay ? distance : 2.0d * distance, travelExpenseFactor);
	}

	protected void initIn() {
		if (in == null) {
			in = new MoneyTransferInVO();
		}
		if (out != null) {
			copyMoneyTransferOutToIn(in, out);
			probandId = in.getProbandId();
			trialId = in.getTrialId();
		} else {
			initMoneyTransferDefaultValues(in, probandId, trialId);
		}
	}

	@Override
	protected void initSpecificSets(boolean reset) {
		if (reset) {
			distance = 0.0d;
			travelOneWay = false;
			travelExpenseFactor = Settings.getDouble(SettingCodes.ADD_REIMBURSEMENT_TRAVEL_EXPENSES_FACTOR, Bundle.SETTINGS,
					DefaultSettings.ADD_REIMBURSEMENT_TRAVEL_EXPENSES_FACTOR);
			proband = WebUtil.getProband(in.getProbandId(), null, null, null);
			address = null;
			if (in.getProbandId() != null) {
				try {
					address = WebUtil.getServiceLocator().getProbandService().getWireTransferProbandAddress(WebUtil.getAuthentication(), in.getProbandId());
				} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
				} catch (AuthenticationException e) {
					WebUtil.publishException(e);
				}
			}
			travelExpenseAmount = 0.0d;
			addTravelExpense = address != null; // must be true, otherwise distance value is not retrieved && travelExpenseAmount > 0.0d;
			ticketExpenseAmount = 0.0d;
			ticketTypes = new ArrayList<SelectItem>();
			Iterator<String> it = Messages.getStringList(MessageCodes.TRAVEL_TICKET_TYPES).iterator();
			while (it.hasNext()) {
				String ticketType = it.next();
				ticketTypes.add(new SelectItem(ticketType, ticketType));
			}
			ticketType = null;
			addTicketExpense = ticketExpenseAmount > 0.0d;
			accommodationExpenseAmount = 0.0d;
			addAccommodationExpense = accommodationExpenseAmount > 0.0d;
		}
	}

	public boolean isAddAccommodationExpense() {
		return addAccommodationExpense;
	}

	public boolean isAddReimbursement() {
		return addReimbursement;
	}

	public boolean isAddTicketExpense() {
		return addTicketExpense;
	}

	public boolean isAddTravelExpense() {
		return addTravelExpense;
	}

	@Override
	public boolean isCreated() {
		return out != null;
	}

	public boolean isTravelOneWay() {
		return travelOneWay;
	}

	@Override
	public String resetAction() {
		out = null;
		initIn();
		initSets(true);
		return RESET_OUTCOME;
	}

	public void setAccommodationExpenseAmount(double accommodationExpenseAmount) {
		this.accommodationExpenseAmount = accommodationExpenseAmount;
	}

	public void setAddAccommodationExpense(boolean addAccommodationExpense) {
		this.addAccommodationExpense = addAccommodationExpense;
	}

	public void setAddReimbursement(boolean addReimbursement) {
		this.addReimbursement = addReimbursement;
	}

	public void setAddTicketExpense(boolean addTicketExpense) {
		this.addTicketExpense = addTicketExpense;
	}

	public void setAddTravelExpense(boolean addTravelExpense) {
		this.addTravelExpense = addTravelExpense;
	}

	public void setDistance(double distance) {
		this.distance = distance;
	}

	public void setProbandId(Long probandId) {
		this.probandId = probandId;
	}

	public void setReimbursementAmount(double reimbursementAmount) {
		this.reimbursementAmount = reimbursementAmount;
	}

	public void setTicketExpenseAmount(double ticketExpenseAmount) {
		this.ticketExpenseAmount = ticketExpenseAmount;
	}

	public void setTicketType(String ticketType) {
		this.ticketType = ticketType;
	}

	public void setTravelExpenseAmount(double travelExpenseAmount) {
		this.travelExpenseAmount = travelExpenseAmount;
	}

	public void setTravelOneWay(boolean travelOneWay) {
		this.travelOneWay = travelOneWay;
	}

	public void updateCommentAmount(ActionEvent event) {
		in.setAmount(CommonUtil.addDecimals(addTravelExpense ? travelExpenseAmount : 0.0d, addReimbursement ? reimbursementAmount : 0.0d,
				addAccommodationExpense ? accommodationExpenseAmount : 0.0d, addTicketExpense ? ticketExpenseAmount : 0.0d));
		in.setComment(getComment());
	}
}
