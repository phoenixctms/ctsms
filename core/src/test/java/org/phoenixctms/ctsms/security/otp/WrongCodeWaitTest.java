package org.phoenixctms.ctsms.security.otp;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

import org.phoenixctms.ctsms.security.CryptoUtil_keyDerivationTest;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The time after a wrong one-time code in which no further one is checked (2 seconds by default).
 */
public class WrongCodeWaitTest {

	private static final Long USER = 1l;
	private static final Long OTHER_USER = 2l;
	private final AtomicLong now = new AtomicLong();

	private static boolean check(Long userId, boolean right) {
		if (!WrongCodeWait.begin(userId)) {
			return false;
		}
		try {
			if (!right) {
				WrongCodeWait.wrong(userId);
			}
			return true;
		} finally {
			WrongCodeWait.end(userId);
		}
	}

	@BeforeMethod
	public void setUp() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
		now.set(1000l);
		WrongCodeWait.setClock(now::get);
	}

	@AfterMethod
	public void tearDown() {
		WrongCodeWait.setClock(null);
	}

	@Test
	public void afterAWrongCodeNoneIsCheckedForTwoSeconds() {
		Assert.assertTrue(check(USER, false));
		Assert.assertFalse(check(USER, true));
		Assert.assertTrue(check(OTHER_USER, true));
		now.addAndGet(1999l);
		Assert.assertFalse(check(USER, true));
		now.addAndGet(1l); // the refused ones did not make it longer
		Assert.assertTrue(check(USER, true));
	}

	@Test
	public void afterARightCodeTheNextIsChecked() {
		Assert.assertTrue(check(USER, true));
		Assert.assertTrue(check(USER, true));
		Assert.assertEquals(WrongCodeWait.size(), 0);
	}

	@Test
	public void oneAtATime() {
		Assert.assertTrue(WrongCodeWait.begin(USER));
		now.addAndGet(60000l);
		Assert.assertFalse(WrongCodeWait.begin(USER));
		Assert.assertTrue(check(OTHER_USER, true));
		WrongCodeWait.end(USER);
		Assert.assertTrue(check(USER, true));
	}

	@Test
	public void entriesAreRemoved() {
		for (long id = 1l; id <= 100l; id++) {
			Assert.assertTrue(check(id, false));
		}
		Assert.assertEquals(WrongCodeWait.size(), 100);
		now.addAndGet(2000l);
		Assert.assertTrue(check(USER, true));
		Assert.assertEquals(WrongCodeWait.size(), 0);
	}

	@Test
	public void ofParallelWrongCodesOneIsChecked() throws Exception {
		int count = 40;
		ExecutorService executor = Executors.newFixedThreadPool(count);
		try {
			CountDownLatch start = new CountDownLatch(1);
			List<Future<Boolean>> results = new ArrayList<Future<Boolean>>();
			for (int i = 0; i < count; i++) {
				results.add(executor.submit((Callable<Boolean>) () -> {
					start.await();
					return check(USER, false);
				}));
			}
			start.countDown();
			int checked = 0;
			for (Future<Boolean> result : results) {
				checked += result.get() ? 1 : 0;
			}
			Assert.assertEquals(checked, 1);
		} finally {
			executor.shutdownNow();
		}
	}
}
