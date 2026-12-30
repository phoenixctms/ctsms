// This file is part of the Phoenix CTMS project (www.phoenixctms.org),
// distributed under LGPL v2.1. Copyright (C) 2011 - 2026.
//
package org.phoenixctms.ctsms.finder;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.phoenixctms.ctsms.domain.JournalEntry;
import org.phoenixctms.ctsms.domain.JournalEntryDao;
import org.phoenixctms.ctsms.domain.ProbandListEntry;
import org.phoenixctms.ctsms.domain.ProbandListEntryDao;
import org.phoenixctms.ctsms.domain.ProbandListStatusEntry;
import org.phoenixctms.ctsms.domain.StaffDao;
import org.phoenixctms.ctsms.enumeration.ProbandListStatusLogLevel;
import org.phoenixctms.ctsms.enumeration.VariablePeriod;
import org.phoenixctms.ctsms.service.inventory.InventoryServiceImpl;
import org.phoenixctms.ctsms.service.trial.TrialServiceImpl;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.SystemMessageCodes;
import org.phoenixctms.ctsms.vo.MaintenanceScheduleItemInVO;
import org.testng.annotations.Test;

/**
 * Service methods on the dataset of the finder tests, called without their interceptors (logon, permissions). The results only: what a call reads on its way is a matter of the
 * finders.
 */
public class ServiceFinderTest extends FinderTestBase {

	@Override
	protected boolean isRecorded(String sql) {
		return false;
	}

	private static List<String> getJournal(String systemMessageCode) throws Exception {
		Collection<JournalEntry> entries = getDao(JournalEntryDao.class).loadAll();
		return entries.stream().filter(entry -> systemMessageCode.equals(entry.getSystemMessageCode()))
				.map(entry -> entry.getStaff() != null ? "staff " + entry.getStaff().getId() : entry.getSystemMessageModule().name()).collect(Collectors.toList());
	}

	private static List<String> addMaintenanceItem(Long companyContactId, Long responsiblePersonId, Long responsiblePersonProxyId) throws Exception {
		MaintenanceScheduleItemInVO item = new MaintenanceScheduleItemInVO();
		item.setInventoryId(FinderDataset.INVENTORY_ROOM);
		item.setTypeId(FinderDataset.MAINTENANCE_TYPE_HIDDEN);
		item.setTitle("maintenance");
		item.setDate(FinderDataset.getDate("2026-06-10"));
		item.setCharge(0.0);
		item.setReminderPeriod(VariablePeriod.MONTH);
		item.setCompanyContactId(companyContactId);
		item.setResponsiblePersonId(responsiblePersonId);
		item.setResponsiblePersonProxyId(responsiblePersonProxyId);
		getBean(InventoryServiceImpl.class).addMaintenanceScheduleItem(null, item);
		return getJournal(SystemMessageCodes.MAINTENANCE_SCHEDULE_ITEM_CREATED);
	}

	// each person of the item gets a journal entry, whichever of them there are
	@Test
	public void addMaintenanceScheduleItem() throws Exception {
		call("nobody", () -> addMaintenanceItem(null, null, null));
		call("responsible person", () -> addMaintenanceItem(null, FinderDataset.STAFF_1, null));
		call("proxy", () -> addMaintenanceItem(null, null, FinderDataset.STAFF_2));
		call("responsible person and proxy", () -> addMaintenanceItem(null, FinderDataset.STAFF_1, FinderDataset.STAFF_2));
		call("company contact", () -> addMaintenanceItem(FinderDataset.STAFF_ORGANISATION, null, null));
	}

	// one of its maintenance items has a proxy (STAFF_1), but no responsible person
	@Test
	public void deleteInventory() throws Exception {
		call("maintenance item with a proxy only", () -> {
			getBean(InventoryServiceImpl.class).deleteInventory(null, FinderDataset.INVENTORY_DEVICE, false, true, null, null, null, null);
			return new Object[] { String.join(", ", getJournal(SystemMessageCodes.INVENTORY_DELETED_MAINTENANCE_ITEM_DELETED)),
					getDao(StaffDao.class).load(FinderDataset.STAFF_1).getResponsiblePersonProxyMaintenanceItems().size() };
		});
	}

	// the export converts the status entries of the list entries, the entities have to keep theirs
	@Test
	public void exportProbandList() throws Exception {
		for (ProbandListStatusLogLevel logLevel : new ProbandListStatusLogLevel[] { null, ProbandListStatusLogLevel.ENROLLMENT }) {
			call("log level " + logLevel, () -> {
				// the status entries are only in the export of a user who may decrypt
				CoreUtil.getUserContext().getInheritedUser().setDecrypt(true);
				getBean(TrialServiceImpl.class).exportProbandList(null, FinderDataset.TRIAL_1, null, logLevel);
				Collection<ProbandListEntry> entries = getDao(ProbandListEntryDao.class).loadAll();
				Collection<Object> statusEntries = entries.stream().flatMap(entry -> ((Collection<?>) entry.getStatusEntries()).stream()).collect(Collectors.toList());
				return new Object[] { statusEntries.size(), statusEntries.stream().allMatch(ProbandListStatusEntry.class::isInstance) };
			});
		}
	}
}
