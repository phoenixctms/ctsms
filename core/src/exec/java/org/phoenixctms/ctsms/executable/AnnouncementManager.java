package org.phoenixctms.ctsms.executable;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;

import org.phoenixctms.ctsms.domain.Announcement;
import org.phoenixctms.ctsms.domain.AnnouncementDao;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.ExecDefaultSettings;
import org.phoenixctms.ctsms.util.ExecSettingCodes;
import org.phoenixctms.ctsms.util.ExecSettings;
import org.phoenixctms.ctsms.util.JobOutput;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Creates, hides and lists the announcements shown in the status bar of the web UI.
 */
public class AnnouncementManager {

	private static final int MAX_MESSAGE_LENGTH = 1024;
	// same order as AnnouncementDaoImpl.handleGetAnnouncement: newest first
	private static final Comparator<Announcement> NEWEST_FIRST = new Comparator<Announcement>() {

		@Override
		public int compare(Announcement a, Announcement b) {
			int result = b.getTimestamp().compareTo(a.getTimestamp());
			if (result == 0) {
				result = b.getId().compareTo(a.getId());
			}
			return result;
		}
	};
	@Autowired
	private AnnouncementDao announcementDao;
	private JobOutput jobOutput;

	public AnnouncementManager() {
	}

	public Announcement createAnnouncement(String message) throws Exception {
		message = message != null ? message.trim() : null;
		if (CommonUtil.isEmptyString(message)) {
			throw new IllegalArgumentException("announcement message required");
		}
		if (message.length() > MAX_MESSAGE_LENGTH) {
			throw new IllegalArgumentException("announcement message too long (" + message.length() + " characters, max. " + MAX_MESSAGE_LENGTH + ")");
		}
		Announcement announcement = Announcement.Factory.newInstance(message, new Timestamp(System.currentTimeMillis()), true);
		announcement = announcementDao.create(announcement);
		jobOutput.println("announcement ID " + announcement.getId() + " created: " + announcement.getMessage());
		return announcement;
	}

	private String formatAnnouncement(Announcement announcement) {
		return "ID " + announcement.getId() + " | "
				+ CommonUtil.formatDate(announcement.getTimestamp(), ExecSettings.getString(ExecSettingCodes.DATETIME_PATTERN, ExecDefaultSettings.DATETIME_PATTERN))
				+ " | " + (announcement.isVisible() ? "visible" : "hidden") + " | " + announcement.getMessage();
	}

	private ArrayList<Announcement> getAnnouncementsNewestFirst() {
		ArrayList<Announcement> announcements = new ArrayList<Announcement>(announcementDao.loadAll());
		Collections.sort(announcements, NEWEST_FIRST);
		return announcements;
	}

	public long hideAnnouncements(Long id) throws Exception {
		long count = 0l;
		if (id != null) {
			Announcement announcement = announcementDao.load(id);
			if (announcement == null) {
				throw new IllegalArgumentException("announcement ID " + id + " not found");
			}
			if (announcement.isVisible()) {
				announcement.setVisible(false);
				announcementDao.update(announcement);
				jobOutput.println("announcement ID " + id + " hidden");
				count++;
			} else {
				jobOutput.println("announcement ID " + id + " is already hidden");
			}
		} else {
			Iterator<Announcement> it = getAnnouncementsNewestFirst().iterator();
			while (it.hasNext()) {
				Announcement announcement = it.next();
				if (announcement.isVisible()) {
					announcement.setVisible(false);
					announcementDao.update(announcement);
					jobOutput.println("announcement ID " + announcement.getId() + " hidden");
					count++;
				}
			}
			jobOutput.println(count + " announcements hidden");
		}
		return count;
	}

	public long listAnnouncements() throws Exception {
		ArrayList<Announcement> announcements = getAnnouncementsNewestFirst();
		Announcement shown = announcementDao.getAnnouncement();
		Iterator<Announcement> it = announcements.iterator();
		while (it.hasNext()) {
			jobOutput.println(formatAnnouncement(it.next()));
		}
		jobOutput.println(announcements.size() + " announcements");
		if (shown != null) {
			jobOutput.println("currently shown: announcement ID " + shown.getId());
		} else {
			jobOutput.println("currently shown: none");
		}
		return announcements.size();
	}

	public void setJobOutput(JobOutput jobOutput) {
		this.jobOutput = jobOutput;
	}
}
