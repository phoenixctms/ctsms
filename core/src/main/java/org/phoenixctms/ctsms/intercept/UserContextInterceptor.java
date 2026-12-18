package org.phoenixctms.ctsms.intercept;

import java.lang.reflect.Method;

import org.phoenixctms.ctsms.util.CoreUtil;
import org.springframework.aop.AfterReturningAdvice;
import org.springframework.aop.MethodBeforeAdvice;

/**
 * Starts and ends each call of a service without the authentication interceptor (ToolsService: logon, lookups, public
 * files) with an empty user context. The context is kept per thread, and the server threads serve the requests of all
 * users one after another: without this, a call that sets no user (e.g. a request without login) would find the user,
 * password and cached value objects of the previous request on its thread. The error logger clears the context after a
 * call that throws.
 */
public class UserContextInterceptor implements MethodBeforeAdvice, AfterReturningAdvice {

	public UserContextInterceptor() {
	}

	@Override
	public void afterReturning(Object returnValue, Method method, Object[] args, Object target) throws Throwable {
		CoreUtil.clearUserContext();
	}

	@Override
	public void before(Method method, Object[] args, Object target) throws Throwable {
		CoreUtil.clearUserContext();
	}
}
