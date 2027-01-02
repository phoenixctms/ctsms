package org.phoenixctms.ctsms.web.scope;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.function.Function;

import jakarta.enterprise.context.ContextNotActiveException;
import jakarta.enterprise.context.spi.AlterableContext;
import jakarta.enterprise.context.spi.Contextual;
import jakarta.enterprise.context.spi.CreationalContext;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.spi.AfterBeanDiscovery;
import jakarta.enterprise.inject.spi.Bean;
import jakarta.enterprise.inject.spi.BeforeBeanDiscovery;
import jakarta.enterprise.inject.spi.Extension;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpSession;

/**
 * CDI scopes that work like the scopes of the former JSF managed beans: the instance itself is kept in the view, session, application or
 * request map, under its bean name.
 * <p>
 * The standard scopes differ in two ways our beans do not support: view and session scoped beans have to be serializable, and what EL
 * gets is a client proxy, on which final methods run without reaching the bean. And filters, listeners and {@code WebUtil} look up
 * {@code sessionScopeBean} and {@code applicationScopeBean} as attributes. The scopes here are not "normal" scopes in the sense of CDI
 * (no proxy), and not passivating. As they are registered here instead of being marked with {@code @Scope}, they do not make a class a
 * bean by themselves, which is why beans.xml says {@code bean-discovery-mode="all"}.
 * <p>
 * Requests of a session run in parallel. Beans of the session and the application are created under a lock of their scope, so all
 * requests get the same instance. An instance becomes visible to the others when it is complete.
 */
public class FacesScopeExtension implements Extension {

	private static class MapContext implements AlterableContext {

		private final Class<? extends Annotation> scope;
		private final Function<FacesContext, Map<String, Object>> mapOfScope;
		private final Function<FacesContext, Object> lockOfScope;

		private MapContext(Class<? extends Annotation> scope, Function<FacesContext, Map<String, Object>> mapOfScope, Function<FacesContext, Object> lockOfScope) {
			this.scope = scope;
			this.mapOfScope = mapOfScope;
			this.lockOfScope = lockOfScope;
		}

		@Override
		public void destroy(Contextual<?> contextual) {
			getMap().remove(((Bean<?>) contextual).getName());
		}

		@Override
		public <T> T get(Contextual<T> contextual) {
			return get(contextual, null);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <T> T get(Contextual<T> contextual, CreationalContext<T> creationalContext) {
			T instance = (T) getMap().get(((Bean<T>) contextual).getName());
			if (instance == null && creationalContext != null) {
				synchronized (lockOfScope.apply(FacesContext.getCurrentInstance())) {
					instance = getOrCreate(contextual, creationalContext);
				}
			}
			return instance;
		}

		@SuppressWarnings("unchecked")
		private <T> T getOrCreate(Contextual<T> contextual, CreationalContext<T> creationalContext) {
			Map<String, Object> map = getMap();
			String name = ((Bean<T>) contextual).getName();
			T instance = (T) map.get(name);
			if (instance == null) {
				instance = contextual.create(creationalContext);
				map.put(name, instance);
			}
			return instance;
		}

		private Map<String, Object> getMap() {
			Map<String, Object> map = getMapOrNull();
			if (map == null) {
				throw new ContextNotActiveException(scope.getName());
			}
			return map;
		}

		private Map<String, Object> getMapOrNull() {
			FacesContext context = FacesContext.getCurrentInstance();
			return context != null ? mapOfScope.apply(context) : null;
		}

		@Override
		public Class<? extends Annotation> getScope() {
			return scope;
		}

		@Override
		public boolean isActive() {
			return getMapOrNull() != null;
		}
	}

	void addContexts(@Observes AfterBeanDiscovery event) {
		// a request has its view and its request map for itself
		event.addContext(new MapContext(ViewScoped.class, context -> context.getViewRoot() != null ? context.getViewRoot().getViewMap() : null, context -> context));
		event.addContext(new MapContext(SessionScoped.class, context -> context.getExternalContext().getSessionMap(), FacesScopeExtension::getSessionLock));
		event.addContext(new MapContext(ApplicationScoped.class, context -> context.getExternalContext().getApplicationMap(), context -> this));
		event.addContext(new MapContext(RequestScoped.class, context -> context.getExternalContext().getRequestMap(), context -> context));
	}

	private static Object getSessionLock(FacesContext context) {
		HttpSession session = (HttpSession) context.getExternalContext().getSession(true);
		Object lock = session.getAttribute(SessionLockListener.ATTRIBUTE);
		// Tomcat restores sessions after a restart, those of a version without the listener have no lock
		return lock != null ? lock : session;
	}

	void addScopes(@Observes BeforeBeanDiscovery event) {
		// not normal (no client proxy), not passivating (nothing has to be serializable)
		event.addScope(ViewScoped.class, false, false);
		event.addScope(SessionScoped.class, false, false);
		event.addScope(ApplicationScoped.class, false, false);
		event.addScope(RequestScoped.class, false, false);
	}
}
