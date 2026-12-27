package org.phoenixctms.ctsms.util;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.engine.SessionImplementor;
import org.hibernate.event.AbstractCollectionEvent;
import org.hibernate.event.PostCollectionRecreateEvent;
import org.hibernate.event.PostCollectionRecreateEventListener;
import org.hibernate.event.PostCollectionRemoveEvent;
import org.hibernate.event.PostCollectionRemoveEventListener;
import org.hibernate.event.PostCollectionUpdateEvent;
import org.hibernate.event.PostCollectionUpdateEventListener;
import org.hibernate.event.PostDeleteEvent;
import org.hibernate.event.PostDeleteEventListener;
import org.hibernate.event.PostInsertEvent;
import org.hibernate.event.PostInsertEventListener;
import org.hibernate.event.PostUpdateEvent;
import org.hibernate.event.PostUpdateEventListener;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.orm.hibernate3.SessionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Throw-away probe of the upgrade unknowns U2 (writes without a transaction) and U8 (detached entities). Never merge. */
public class UpgradeProbe implements PostInsertEventListener, PostUpdateEventListener, PostDeleteEventListener,
		PostCollectionRecreateEventListener, PostCollectionUpdateEventListener, PostCollectionRemoveEventListener {

	private final static String DIR = System.getProperty("upgrade.probe.dir", "/ctsms/upgrade-probe");
	private final static ConcurrentHashMap<String, AtomicInteger> COUNTS = new ConcurrentHashMap<String, AtomicInteger>();
	private final static ConcurrentHashMap<String, AtomicInteger> TOTALS = new ConcurrentHashMap<String, AtomicInteger>();
	static {
		Runtime.getRuntime().addShutdownHook(new Thread() {

			@Override
			public void run() {
				dump();
			}
		});
		Thread dumper = new Thread("upgrade-probe") {

			@Override
			public void run() {
				while (true) {
					try {
						sleep(20000L);
					} catch (InterruptedException e) {
						return;
					}
					dump();
				}
			}
		};
		dumper.setDaemon(true);
		dumper.start();
	}

	private static synchronized void dump() {
		String pid = ManagementFactory.getRuntimeMXBean().getName().replaceAll("@.*", "");
		try (PrintWriter w = new PrintWriter(new FileWriter(DIR + "/probe-" + pid + ".txt"))) {
			w.println("CMD\t" + System.getProperty("sun.java.command"));
			for (java.util.Map.Entry<String, AtomicInteger> e : TOTALS.entrySet()) {
				w.println("TOTAL\t" + e.getValue().get() + "\t" + e.getKey());
			}
			for (java.util.Map.Entry<String, AtomicInteger> e : COUNTS.entrySet()) {
				w.println("HIT\t" + e.getValue().get() + "\t" + e.getKey());
			}
		} catch (Exception e) {
			System.err.println("UpgradeProbe: " + e);
		}
	}

	private static void count(ConcurrentHashMap<String, AtomicInteger> map, String key) {
		AtomicInteger n = map.get(key);
		if (n == null) {
			AtomicInteger old = map.putIfAbsent(key, n = new AtomicInteger());
			if (old != null) {
				n = old;
			}
		}
		n.incrementAndGet();
	}

	private static void hit(String kind, String entity) {
		StringBuilder sb = new StringBuilder(kind).append('\t').append(entity).append('\t');
		int frames = 0;
		for (StackTraceElement f : new Throwable().getStackTrace()) {
			String c = f.getClassName();
			if (c.startsWith("org.phoenixctms.") && !c.endsWith("UpgradeProbe") && !c.endsWith("DaoBase") && !c.contains("DaoBase$") && !c.contains("$Proxy")
					&& !c.endsWith("ServiceBase") && f.getLineNumber() >= 0) {
				if (frames++ > 0) {
					sb.append(" < ");
				}
				sb.append(c.substring(c.lastIndexOf('.') + 1)).append('.').append(f.getMethodName()).append(':').append(f.getLineNumber());
				if (frames == 7) {
					break;
				}
			}
		}
		count(COUNTS, sb.toString());
	}

	private static boolean springTx() {
		return TransactionSynchronizationManager.isActualTransactionActive();
	}

	private static String name(Object entity) {
		if (entity instanceof HibernateProxy) {
			return ((HibernateProxy) entity).getHibernateLazyInitializer().getEntityName().replaceAll(".*\\.", "");
		}
		return entity.getClass().getSimpleName();
	}

	/** DAO base, before the call: is there a transaction, is the entity in the session. */
	public static void dao(String op, SessionFactory sf, Object entity, Object id) {
		try {
			SessionHolder holder = (SessionHolder) TransactionSynchronizationManager.getResource(sf);
			Session session = holder == null ? null : holder.getSession();
			boolean hibernateTx = session != null && ((SessionImplementor) session).isTransactionInProgress();
			String entityName = name(entity);
			count(TOTALS, "dao." + op + (hibernateTx ? "" : ".noTx"));
			if (!springTx()) {
				hit((hibernateTx ? "U2-OWNTX " : (session == null ? "U2-NOSESSION " : "U2-NOTX ")) + op, entityName);
			}
			boolean contains = session != null && session.contains(entity);
			if ("create".equals(op)) {
				if (contains) {
					hit("U8-CREATE-MANAGED", entityName);
				} else if (id != null) {
					hit("U8-CREATE-WITH-ID", entityName);
				}
			} else if (!contains) {
				hit("U8-DETACHED " + op + (id == null ? " (id null)" : "") + (entity instanceof HibernateProxy ? " (proxy)" : ""), entityName);
			}
		} catch (Throwable t) {
			hit("PROBE-ERROR " + t, String.valueOf(op));
		}
	}

	/** The SQL side: what is really written, also by dirty checking in a flush. */
	private static void sql(String op, SessionImplementor session, String entityName) {
		boolean tx = session.isTransactionInProgress();
		count(TOTALS, "sql." + op + (tx ? "" : ".noTx"));
		if (!tx) {
			hit("SQL-NOTX " + op, entityName.replaceAll(".*\\.(?=[A-Z])", ""));
		} else if (!springTx()) {
			hit("SQL-OWNTX " + op, entityName.replaceAll(".*\\.(?=[A-Z])", ""));
		}
	}

	public void onPostInsert(PostInsertEvent event) {
		sql("insert", event.getSession(), event.getPersister().getEntityName());
	}

	public void onPostUpdate(PostUpdateEvent event) {
		sql("update", event.getSession(), event.getPersister().getEntityName());
	}

	public void onPostDelete(PostDeleteEvent event) {
		sql("delete", event.getSession(), event.getPersister().getEntityName());
	}

	private static void collection(String op, AbstractCollectionEvent event) {
		// no collection or no role after a remove
		String role = event.getCollection() == null ? null : event.getCollection().getRole();
		sql(op, event.getSession(), role != null ? role : String.valueOf(event.getAffectedOwnerEntityName()) + ".?");
	}

	public void onPostRecreateCollection(PostCollectionRecreateEvent event) {
		collection("collection-recreate", event);
	}

	public void onPostUpdateCollection(PostCollectionUpdateEvent event) {
		collection("collection-update", event);
	}

	public void onPostRemoveCollection(PostCollectionRemoveEvent event) {
		collection("collection-remove", event);
	}

	private UpgradeProbe() {
	}

	public static UpgradeProbe create() {
		return new UpgradeProbe();
	}
}
