package org.phoenixctms.ctsms.web.model.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import org.phoenixctms.ctsms.enumeration.JournalModule;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CommonUtil.EllipsisPlacement;
import org.phoenixctms.ctsms.vo.ActivityTagVO;
import org.phoenixctms.ctsms.vo.JournalEntryOutVO;
import org.phoenixctms.ctsms.vo.UserOutVO;
import org.phoenixctms.ctsms.web.component.tagcloud.DefaultTagCloudItem;
import org.phoenixctms.ctsms.web.component.tagcloud.DefaultTagCloudModel;
import org.phoenixctms.ctsms.web.component.tagcloud.TagCloudItem;
import org.phoenixctms.ctsms.web.model.RecentEntityMenuBase;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.Messages;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.phoenixctms.ctsms.web.util.WebUtil;
import org.primefaces.model.menu.DefaultMenuItem;

public class PortalModuleItem {

	private static String getOpenEntityJsCall(String jsName, long id) {
		return jsName + "(" + Long.toString(id) + ")";
	}

	private String label;
	private String icon;
	private String description;
	private ArrayList<RecentEntityMenuBase> menus;
	private ArrayList<DefaultMenuItem> mainMenuItems;
	private ArrayList<DefaultMenuItem> menuItems;
	private String onClick;
	private DefaultTagCloudModel tagModel;
	private JournalModule module;

	public PortalModuleItem(String label, String icon, String description, ArrayList<RecentEntityMenuBase> menus,
			String onClick, JournalModule module) {
		this.label = label;
		this.icon = icon;
		this.description = description;
		this.onClick = onClick;
		tagModel = new DefaultTagCloudModel();
		this.menus = menus;
		this.module = module;
	}

	public String getDescription() {
		return description;
	}

	public String getIcon() {
		return icon;
	}

	/**
	 * Identifies the module in the list of collapsed tiles the browser keeps (portalTiles.js).
	 */
	public String getKey() {
		return module.name();
	}

	public String getLabel() {
		return label;
	}

	/**
	 * The search and new entity links.
	 */
	public List<DefaultMenuItem> getMainMenuItems() {
		initMenuItems();
		return mainMenuItems;
	}

	/**
	 * The other links of the module.
	 */
	public List<DefaultMenuItem> getMenuItems() {
		initMenuItems();
		return menuItems;
	}

	public String getOnClick() {
		return onClick;
	}

	public DefaultTagCloudModel getTagModel() {
		return tagModel;
	}

	private void initMenuItems() {
		if (menuItems == null) {
			mainMenuItems = new ArrayList<DefaultMenuItem>();
			menuItems = new ArrayList<DefaultMenuItem>();
			Iterator<DefaultMenuItem> it = RecentEntityMenuBase.getMenuItems(menus).iterator();
			while (it.hasNext()) {
				DefaultMenuItem menuItem = it.next();
				(RecentEntityMenuBase.isMainMenuItem(menuItem) ? mainMenuItems : menuItems).add(menuItem);
			}
		}
	}

	public void updateTagModel() {
		tagModel.clear();
		UserOutVO user = WebUtil.getUser();
		Collection<ActivityTagVO> activityTags = null;
		try {
			activityTags = WebUtil
					.getServiceLocator()
					.getJournalService()
					.getActivityTags(WebUtil.getAuthentication(), module, null, null, user == null ? null : user.getDepartment().getId(),
							Settings.getIntNullable(SettingCodes.MAX_TAG_CLOUD_ITEMS, Bundle.SETTINGS, DefaultSettings.MAX_TAG_CLOUD_ITEMS),
							Settings.getBoolean(SettingCodes.LIMIT_JOURNAL_ENTRY_TAG_CLOUD, Bundle.SETTINGS, DefaultSettings.LIMIT_JOURNAL_ENTRY_TAG_CLOUD));
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		if (activityTags != null) {
			Iterator<ActivityTagVO> activityTagsIt = activityTags.iterator();
			Long maxCount = null;
			int labelLength = Settings.getInt(SettingCodes.TAG_CLOUD_ITEM_LABEL_LENGTH, Bundle.SETTINGS, DefaultSettings.TAG_CLOUD_ITEM_LABEL_LENGTH);
			while (activityTagsIt.hasNext()) {
				ActivityTagVO activityTag = activityTagsIt.next();
				Long count = activityTag.getCount();
				if (count == null || count <= 0) {
					continue;
				}
				JournalEntryOutVO journalEntry = activityTag.getJournalEntry();
				String name;
				String onclick;
				switch (module) {
					case INVENTORY_JOURNAL:
						name = CommonUtil.inventoryOutVOToString(journalEntry.getInventory());
						onclick = getOpenEntityJsCall("openInventory", journalEntry.getInventory().getId());
						break;
					case STAFF_JOURNAL:
						name = CommonUtil.staffOutVOToString(journalEntry.getStaff());
						onclick = getOpenEntityJsCall("openStaff", journalEntry.getStaff().getId());
						break;
					case COURSE_JOURNAL:
						name = CommonUtil.courseOutVOToString(journalEntry.getCourse());
						onclick = getOpenEntityJsCall("openCourse", journalEntry.getCourse().getId());
						break;
					case TRIAL_JOURNAL:
						name = CommonUtil.trialOutVOToString(journalEntry.getTrial());
						onclick = getOpenEntityJsCall("openTrial", journalEntry.getTrial().getId());
						break;
					case PROBAND_JOURNAL:
						name = CommonUtil.probandOutVOToString(journalEntry.getProband());
						onclick = getOpenEntityJsCall("openProband", journalEntry.getProband().getId());
						break;
					case USER_JOURNAL:
						name = CommonUtil.userOutVOToString(journalEntry.getUser());
						onclick = getOpenEntityJsCall("openUser", journalEntry.getUser().getId());
						break;
					case INPUT_FIELD_JOURNAL:
						name = CommonUtil.inputFieldOutVOToString(journalEntry.getInputField());
						onclick = getOpenEntityJsCall("openInputField", journalEntry.getInputField().getId());
						break;
					case MASS_MAIL_JOURNAL:
						name = CommonUtil.massMailOutVOToString(journalEntry.getMassMail());
						onclick = getOpenEntityJsCall("openMassMail", journalEntry.getMassMail().getId());
						break;
					case DEPARTMENT_JOURNAL:
						name = CommonUtil.departmentOutVOToString(journalEntry.getDepartment());
						onclick = getOpenEntityJsCall("openDepartment", journalEntry.getDepartment().getId());
						break;
					default:
						continue;
				}
				DefaultTagCloudItem tagCloudItem = new DefaultTagCloudItem();
				tagCloudItem.setLabel(CommonUtil.clipString(name, labelLength, CommonUtil.DEFAULT_ELLIPSIS, EllipsisPlacement.MID));
				tagCloudItem.setTitle((name == null ? "" : name + "\n") + Messages.getMessage(MessageCodes.TAG_CLOUD_ITEM_COUNT, Long.toString(count)));
				tagCloudItem.setOnclick(onclick);
				tagCloudItem.setStrength(CommonUtil.safeLongToInt(count));
				tagModel.addTag(tagCloudItem);
				maxCount = (maxCount == null ? count : Math.max(maxCount, count));
			}
			if (maxCount != null && maxCount > 0) {
				Iterator<TagCloudItem> tagsIt = tagModel.getTags().iterator();
				Float scale = Settings.getFloat(SettingCodes.MAX_TAG_CLOUD_ITEM_STRENGTH, Bundle.SETTINGS, DefaultSettings.MAX_TAG_CLOUD_ITEM_STRENGTH)
						/ (CommonUtil.safeLongToInt(maxCount));
				while (tagsIt.hasNext()) {
					TagCloudItem tagCloudItem = tagsIt.next();
					tagCloudItem.setStrength(Math.round((tagCloudItem.getStrength()) * scale));
				}
			}
		}
	}
}
