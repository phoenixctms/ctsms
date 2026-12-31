package org.phoenixctms.ctsms.web.jersey.compare;

import java.util.Comparator;

import org.glassfish.jersey.server.model.Resource;
import org.phoenixctms.ctsms.compare.AlphanumComparatorBase;

public class ResourcePathComparator implements Comparator<Resource> {

	@Override
	public int compare(Resource a, Resource b) {
		return AlphanumComparatorBase.cmp(a.getPath(), b.getPath());
	}
}
