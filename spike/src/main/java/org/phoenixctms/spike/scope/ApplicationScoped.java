package org.phoenixctms.spike.scope;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/** SPIKE: the bean is kept under its bean name as application attribute, like the JSF managed beans. */
@Retention(RetentionPolicy.RUNTIME)
public @interface ApplicationScoped {
}
