package net.iubris.ksm.common.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author massimiliano.leone@iubris.net
 *
 *         20 ago 2025
 *
 */
public class SessionIdGenerator {

	private static final DateTimeFormatter SESSION_ID_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

	public static String generate() {
		return LocalDateTime.now().format(SESSION_ID_FORMAT);
	}
}
