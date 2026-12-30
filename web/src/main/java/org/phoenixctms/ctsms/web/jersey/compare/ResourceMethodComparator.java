package org.phoenixctms.ctsms.web.jersey.compare;

import java.util.Comparator;

import org.glassfish.jersey.server.model.ResourceMethod;
import org.phoenixctms.ctsms.compare.AlphanumComparatorBase;

public class ResourceMethodComparator implements Comparator<ResourceMethod> {

	@Override
	public int compare(ResourceMethod a, ResourceMethod b) {
		int result = AlphanumComparatorBase.cmp(a.getHttpMethod(), b.getHttpMethod());
		if (result == 0) {
			result = a.getConsumedTypes().toString().compareTo(b.getConsumedTypes().toString());
		}
		if (result == 0) {
			result = a.getInvocable().getHandlingMethod().getName().compareTo(b.getInvocable().getHandlingMethod().getName());
		}
		return result;
	}
}
