package org.phoenixctms.spike.scope;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.function.Supplier;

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

/** SPIKE: view, session and application scope as JSF managed beans had them: the instance itself (no client proxy, nothing has to
 * be serializable) under its bean name in the view map, the session or the servlet context. */
public class ViewScopeExtension implements Extension {

	void scope(@Observes BeforeBeanDiscovery event) {
		event.addScope(ViewScoped.class, false, false); // pseudo scopes: no client proxy, not passivating
		event.addScope(SessionScoped.class, false, false);
		event.addScope(ApplicationScoped.class, false, false);
	}

	void context(@Observes AfterBeanDiscovery event) {
		event.addContext(new MapContext(ViewScoped.class, () -> {
			FacesContext context = FacesContext.getCurrentInstance();
			return context != null && context.getViewRoot() != null ? context.getViewRoot().getViewMap() : null;
		}));
		event.addContext(new MapContext(SessionScoped.class, () -> FacesContext.getCurrentInstance() != null ? FacesContext.getCurrentInstance().getExternalContext().getSessionMap() : null));
		event.addContext(new MapContext(ApplicationScoped.class, () -> FacesContext.getCurrentInstance() != null ? FacesContext.getCurrentInstance().getExternalContext().getApplicationMap() : null));
	}

	private static class MapContext implements AlterableContext {

		private final Class<? extends Annotation> scope;
		private final Supplier<Map<String, Object>> beans;

		private MapContext(Class<? extends Annotation> scope, Supplier<Map<String, Object>> beans) {
			this.scope = scope;
			this.beans = beans;
		}

		private Map<String, Object> map() {
			Map<String, Object> map = beans.get();
			if (map == null) {
				throw new ContextNotActiveException(scope.getName());
			}
			return map;
		}

		@Override
		public Class<? extends Annotation> getScope() {
			return scope;
		}

		@SuppressWarnings("unchecked")
		@Override
		public <T> T get(Contextual<T> bean, CreationalContext<T> creationalContext) {
			Map<String, Object> map = map();
			String name = ((Bean<?>) bean).getName();
			T instance = (T) map.get(name);
			if (instance == null && creationalContext != null) {
				instance = bean.create(creationalContext);
				map.put(name, instance);
			}
			return instance;
		}

		@Override
		public <T> T get(Contextual<T> bean) {
			return get(bean, null);
		}

		@Override
		public boolean isActive() {
			return beans.get() != null;
		}

		@Override
		public void destroy(Contextual<?> bean) {
			map().remove(((Bean<?>) bean).getName());
		}
	}
}
