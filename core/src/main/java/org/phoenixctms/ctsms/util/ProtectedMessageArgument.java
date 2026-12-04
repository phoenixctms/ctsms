package org.phoenixctms.ctsms.util;

/**
 * An argument of an exception message that can be personal data, such as a proband's zip code or a value typed into a
 * search: the user sees it in the message, the error log gets it masked (see L10nUtil.initServiceException).
 */
public final class ProtectedMessageArgument {

	private static boolean contains(Object[] args) {
		if (args != null) {
			for (int i = 0; i < args.length; i++) {
				if (args[i] instanceof ProtectedMessageArgument) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * @return the arguments with the protected ones masked, or null if there is none
	 */
	static Object[] mask(Object[] args) {
		if (!contains(args)) {
			return null;
		}
		Object[] result = new Object[args.length];
		for (int i = 0; i < args.length; i++) {
			result[i] = args[i] instanceof ProtectedMessageArgument ? CoreUtil.OBFUSCATED_STRING : args[i];
		}
		return result;
	}

	static Object[] unwrap(Object[] args) {
		if (!contains(args)) {
			return args;
		}
		Object[] result = new Object[args.length];
		for (int i = 0; i < args.length; i++) {
			result[i] = args[i] instanceof ProtectedMessageArgument ? ((ProtectedMessageArgument) args[i]).value : args[i];
		}
		return result;
	}

	private final Object value;

	public ProtectedMessageArgument(Object value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return CoreUtil.OBFUSCATED_STRING;
	}
}
