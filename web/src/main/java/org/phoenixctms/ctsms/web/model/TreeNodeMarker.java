package org.phoenixctms.ctsms.web.model;

import java.util.concurrent.atomic.AtomicLong;

public class TreeNodeMarker {

	private final static AtomicLong MARKER_IDS = new AtomicLong();
	// an entity can be in several branches of a tree, so the marker tells which one was clicked
	private Long markerId;
	private Long id;
	private String label;

	public TreeNodeMarker(Long id, String label) {
		this.markerId = MARKER_IDS.incrementAndGet();
		this.id = id;
		this.label = label;
	}

	public Long getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public Long getMarkerId() {
		return markerId;
	}
}
