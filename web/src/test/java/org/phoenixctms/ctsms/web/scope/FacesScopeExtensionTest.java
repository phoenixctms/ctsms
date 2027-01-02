package org.phoenixctms.ctsms.web.scope;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.enterprise.context.spi.Context;
import jakarta.enterprise.context.spi.CreationalContext;
import jakarta.enterprise.inject.spi.AfterBeanDiscovery;
import jakarta.enterprise.inject.spi.Bean;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.ExternalContextWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.FacesContextWrapper;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Parallel first requests of a session, and of the application, get the same instance of a bean.
 */
public class FacesScopeExtensionTest {

	private final static int REQUESTS = 16;
	private final static int ROUNDS = 20;
	private final static String BEAN_NAME = "testBean";

	private static class Request extends FacesContextWrapper {

		private final ExternalContext externalContext;

		private Request(HttpSession session, Map<String, Object> sessionMap, Map<String, Object> applicationMap) {
			super(null);
			externalContext = new ExternalContextWrapper(null) {

				@Override
				public Object getSession(boolean create) {
					return session;
				}

				@Override
				public Map<String, Object> getSessionMap() {
					return sessionMap;
				}

				@Override
				public Map<String, Object> getApplicationMap() {
					return applicationMap;
				}
			};
		}

		@Override
		public ExternalContext getExternalContext() {
			return externalContext;
		}

		private static void setCurrent(FacesContext context) {
			setCurrentInstance(context);
		}
	}

	@SuppressWarnings("unchecked")
	private static <T> T stub(Class<T> type, InvocationHandler handler) {
		return (T) Proxy.newProxyInstance(FacesScopeExtensionTest.class.getClassLoader(), new Class<?>[] { type }, handler);
	}

	private static Map<Class<? extends Annotation>, Context> getContexts() {
		Map<Class<? extends Annotation>, Context> contexts = new HashMap<Class<? extends Annotation>, Context>();
		new FacesScopeExtension().addContexts(stub(AfterBeanDiscovery.class, (proxy, method, args) -> {
			Context context = (Context) args[0];
			contexts.put(context.getScope(), context);
			return null;
		}));
		return contexts;
	}

	private static HttpSession createSession(boolean withLock) {
		Map<String, Object> attributes = new ConcurrentHashMap<String, Object>();
		HttpSession session = stub(HttpSession.class, (proxy, method, args) -> {
			switch (method.getName()) {
				case "getAttribute":
					return attributes.get(args[0]);
				case "setAttribute":
					attributes.put((String) args[0], args[1]);
					return null;
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
		if (withLock) {
			new SessionLockListener().sessionCreated(new HttpSessionEvent(session));
		}
		return session;
	}

	private static Bean<Object> createBean(AtomicInteger created) {
		return stub(Bean.class, (proxy, method, args) -> {
			switch (method.getName()) {
				case "getName":
					return BEAN_NAME;
				case "create":
					created.incrementAndGet();
					Thread.sleep(5); // the constructor of a bean takes a while
					return new Object();
				default:
					throw new UnsupportedOperationException(method.getName());
			}
		});
	}

	private static void testParallelRequests(Class<? extends Annotation> scope, boolean withLock) throws Exception {
		Context context = getContexts().get(scope);
		CreationalContext<Object> creationalContext = stub(CreationalContext.class, (proxy, method, args) -> null);
		ExecutorService threads = Executors.newFixedThreadPool(REQUESTS);
		try {
			for (int round = 0; round < ROUNDS; round++) {
				HttpSession session = createSession(withLock);
				Map<String, Object> sessionMap = new ConcurrentHashMap<String, Object>();
				Map<String, Object> applicationMap = new ConcurrentHashMap<String, Object>();
				AtomicInteger created = new AtomicInteger();
				Bean<Object> bean = createBean(created);
				CyclicBarrier start = new CyclicBarrier(REQUESTS);
				List<Future<Object>> results = new ArrayList<Future<Object>>();
				for (int i = 0; i < REQUESTS; i++) {
					results.add(threads.submit(() -> {
						Request.setCurrent(new Request(session, sessionMap, applicationMap));
						try {
							start.await();
							return context.get(bean, creationalContext);
						} finally {
							Request.setCurrent(null);
						}
					}));
				}
				Set<Object> instances = new HashSet<Object>();
				for (Future<Object> result : results) {
					instances.add(result.get());
				}
				Assert.assertEquals(created.get(), 1, "created instances");
				Assert.assertEquals(instances.size(), 1, "instances the requests got");
			}
		} finally {
			threads.shutdown();
		}
	}

	@Test
	public void sessionScope() throws Exception {
		testParallelRequests(SessionScoped.class, true);
	}

	@Test
	public void sessionScopeOfRestoredSession() throws Exception {
		testParallelRequests(SessionScoped.class, false);
	}

	@Test
	public void applicationScope() throws Exception {
		testParallelRequests(ApplicationScoped.class, true);
	}
}
