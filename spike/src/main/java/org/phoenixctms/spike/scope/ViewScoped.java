package org.phoenixctms.spike.scope;

import java.lang.annotation.*;

import jakarta.inject.Scope;

/** View scope like the one of the JSF managed beans: the instance is in the view map, no client proxy, nothing has to be serializable. */
@Scope
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD, ElementType.FIELD })
public @interface ViewScoped {
}
