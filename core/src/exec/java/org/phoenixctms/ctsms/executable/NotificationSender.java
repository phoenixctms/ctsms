package org.phoenixctms.ctsms.executable;

import java.util.ArrayList;
import java.util.Iterator;

import org.phoenixctms.ctsms.Search;
import org.phoenixctms.ctsms.SearchParameter;
import org.phoenixctms.ctsms.domain.Department;
import org.phoenixctms.ctsms.domain.DepartmentDao;
import org.phoenixctms.ctsms.domain.JobDao;
import org.phoenixctms.ctsms.enumeration.JobModule;
import org.phoenixctms.ctsms.service.shared.ToolsService;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Prepares and sends the notifications of a site (-dlk, a site job), or without a site those of every site that has
 * no site job for it (the global cron lines): the sites with site jobs get their notifications from these only, the
 * others (e.g. without a cron user) as before.
 */
public class NotificationSender {

	private final static String PREPARE_NOTIFICATIONS_JOB_TYPE = "prepare_notifications";
	private final static String SEND_NOTIFICATIONS_JOB_TYPE = "send_notifications";

	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private JobDao jobDao;
	@Autowired
	private ToolsService toolsService;
	private JobOutput jobOutput;

	public NotificationSender() {
	}

	/**
	 * The sites to process: the one of the name key, or without one, the sites without a site job of the type.
	 */
	private ArrayList<Long> getDepartmentIds(String departmentL10nKey, String jobTypeNameL10nKey) throws Exception {
		ArrayList<Long> result = new ArrayList<Long>();
		Long departmentId = ExecUtil.departmentL10nKeyToId(departmentL10nKey, departmentDao, jobOutput);
		if (departmentId != null) {
			result.add(departmentId);
			return result;
		}
		Iterator<Department> it = departmentDao.loadAll().iterator();
		while (it.hasNext()) {
			Department department = it.next();
			if (jobDao.search(new Search(new SearchParameter[] {
					new SearchParameter("department.id", department.getId(), SearchParameter.EQUAL_COMPARATOR),
					new SearchParameter("type.module", JobModule.DEPARTMENT_JOB, SearchParameter.EQUAL_COMPARATOR),
					new SearchParameter("type.nameL10nKey", jobTypeNameL10nKey, SearchParameter.EQUAL_COMPARATOR) })).isEmpty()) {
				result.add(department.getId());
			} else {
				jobOutput.println("department " + department.getNameL10nKey() + " skipped: it has a " + jobTypeNameL10nKey + " site job");
			}
		}
		return result;
	}

	public long prepareNotifications(String departmentL10nKey) throws Exception {
		jobOutput.println("department l10n key: " + departmentL10nKey);
		long count = 0l;
		Iterator<Long> it = getDepartmentIds(departmentL10nKey, PREPARE_NOTIFICATIONS_JOB_TYPE).iterator();
		while (it.hasNext()) {
			count += toolsService.prepareNotifications(it.next());
		}
		jobOutput.println(count + " notifications prepared");
		return count;
	}

	public long processNotifications(String departmentL10nKey, Integer limit) throws Exception {
		jobOutput.println("department l10n key: " + departmentL10nKey);
		PSFVO psf = new PSFVO();
		psf.setSortField("id");
		psf.setSortOrder(true);
		if (limit != null && limit >= 0) {
			psf.setFirst(0);
			psf.setPageSize(limit);
			jobOutput.println("limit: " + limit);
		}
		long emailSentCount = 0l;
		long pending = 0l;
		// the limit applies to each site, as with the site jobs
		Iterator<Long> it = getDepartmentIds(departmentL10nKey, SEND_NOTIFICATIONS_JOB_TYPE).iterator();
		while (it.hasNext()) {
			psf.setRowCount(null);
			emailSentCount += toolsService.processNotifications(it.next(), psf);
			pending += psf.getRowCount() != null ? psf.getRowCount() : 0l;
		}
		jobOutput.println("emails sent to " + emailSentCount + " recipients of " + pending + " pending notifications");
		return emailSentCount;
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
