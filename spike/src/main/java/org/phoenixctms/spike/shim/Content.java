package org.phoenixctms.spike.shim;

import java.io.InputStream;

import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

public class Content {

	public static DefaultStreamedContent of(InputStream stream, String type) {
		return of(stream, type, null);
	}

	public static DefaultStreamedContent of(InputStream stream, String type, String name) {
		return DefaultStreamedContent.builder().contentType(type).name(name).stream(() -> stream).build();
	}

	public static DefaultStreamedContent of() {
		return DefaultStreamedContent.DUMMY;
	}

	public static java.time.LocalDateTime toLocal(java.util.Date date) {
		return date != null ? java.time.LocalDateTime.ofInstant(date.toInstant(), java.time.ZoneId.systemDefault()) : null;
	}

	public static java.util.Date toDate(java.time.LocalDateTime date) {
		return date != null ? java.util.Date.from(date.atZone(java.time.ZoneId.systemDefault()).toInstant()) : null;
	}
}
