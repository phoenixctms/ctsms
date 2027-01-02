package org.phoenixctms.ctsms.web;

public class ExceptionHandlerFactory extends jakarta.faces.context.ExceptionHandlerFactory {

	private jakarta.faces.context.ExceptionHandlerFactory parent;

	public ExceptionHandlerFactory(jakarta.faces.context.ExceptionHandlerFactory parent) {
		super();
		this.parent = parent;
	}

	@Override
	public jakarta.faces.context.ExceptionHandler getExceptionHandler() {
		jakarta.faces.context.ExceptionHandler result = parent.getExceptionHandler();
		result = new ExceptionHandler(result);
		return result;
	}
}
