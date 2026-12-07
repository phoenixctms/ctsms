package org.phoenixctms.ctsms.web.jersey.wrapper;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import org.phoenixctms.ctsms.enumeration.PermissionProfileGroup;
import org.phoenixctms.ctsms.vo.UserPermissionProfileInVO;

/**
 * Request body of PUT user/{id}/permissionprofiles: the permission profiles of a user and the profile groups it inherits from
 * its parent, as the permission profiles tab.
 */
public class SetPermissionProfilesWrapper implements Serializable {

	private Set<UserPermissionProfileInVO> profiles = new HashSet<UserPermissionProfileInVO>();
	private Set<PermissionProfileGroup> inheritedPermissionProfileGroups = new HashSet<PermissionProfileGroup>();

	public Set<PermissionProfileGroup> getInheritedPermissionProfileGroups() {
		return inheritedPermissionProfileGroups;
	}

	public Set<UserPermissionProfileInVO> getProfiles() {
		return profiles;
	}

	public void setInheritedPermissionProfileGroups(Set<PermissionProfileGroup> inheritedPermissionProfileGroups) {
		this.inheritedPermissionProfileGroups = inheritedPermissionProfileGroups;
	}

	public void setProfiles(Set<UserPermissionProfileInVO> profiles) {
		this.profiles = profiles;
	}
}
