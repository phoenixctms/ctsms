package org.phoenixctms.ctsms.web.jersey.compare;

import java.util.Comparator;

import org.glassfish.jersey.server.model.ResourceMethod;
import org.phoenixctms.ctsms.compare.AlphanumComparatorBase;

public class ResourceMethodComparator implements Comparator<ResourceMethod> {

	@Override
	public int compare(ResourceMethod a, ResourceMethod b) {
		return AlphanumComparatorBase.cmp(a.getHttpMethod(), b.getHttpMethod());
	}
}
