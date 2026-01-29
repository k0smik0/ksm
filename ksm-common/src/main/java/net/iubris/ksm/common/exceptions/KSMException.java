package net.iubris.ksm.common.exceptions;

/**
 * @author massimiliano.leone@iubris.net
 *
 *         - 1 gen 2026
 *
 */
public class KSMException extends Exception {

	private static final long serialVersionUID = -5218778600605140335L;

	public KSMException() {}

	public KSMException(final String message, final Throwable cause) {
		super(message, cause);
	}

	public KSMException(final String message) {
		super(message);
	}

	public KSMException(final Throwable cause) {
		super(cause);
	}

}
