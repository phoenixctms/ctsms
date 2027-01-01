package org.phoenixctms.ctsms.security.otp;

import java.nio.ByteBuffer;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base32;
import org.phoenixctms.ctsms.security.CryptoUtil_keyDerivationTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The code of an authenticator app as users type it.
 */
public class TotpAuthenticatorTest {

	private static final String SECRET = "JBSWY3DPEHPK3PXPJBSWY3DPEHPK3PXP";
	private static final long STEP_MILLIS = 30000l;

	private static String code() throws Exception {
		Mac mac = Mac.getInstance("HmacSHA1");
		mac.init(new SecretKeySpec(new Base32().decode(SECRET), "HmacSHA1"));
		byte[] hash = mac.doFinal(ByteBuffer.allocate(8).putLong(System.currentTimeMillis() / STEP_MILLIS).array());
		int value = ByteBuffer.wrap(hash, hash[hash.length - 1] & 0xF, 4).getInt() & 0x7FFFFFFF;
		return String.format(Locale.ROOT, "%06d", value % 1000000);
	}

	private static boolean verify(String otp) throws Exception {
		return new TotpAuthenticator().verifyOtp(null, SECRET, otp, null);
	}

	@BeforeMethod
	public void setBundles() throws Exception {
		CryptoUtil_keyDerivationTest.setBundles();
	}

	@Test
	public void codeIsAccepted() throws Exception {
		Assert.assertTrue(verify(code()));
	}

	@Test
	public void codeWithSpacesIsAccepted() throws Exception {
		String code = code();
		Assert.assertTrue(verify(" " + code.substring(0, 3) + " " + code.substring(3) + " "));
	}

	@Test
	public void textIsAWrongCode() throws Exception {
		for (String otp : new String[] { null, "", " ", "abcdef", "12345a", "-12345", "+12345", "99999999999999999999" }) {
			Assert.assertFalse(verify(otp), otp);
		}
	}

	@Test
	public void onlyDigitsAreJournaled() {
		Assert.assertTrue(OTPAuthenticator.isCode("123456"));
		Assert.assertTrue(OTPAuthenticator.isCode("123 456"));
		Assert.assertFalse(OTPAuthenticator.isCode("My.Password.1"));
		Assert.assertFalse(OTPAuthenticator.isCode("1234a"));
		Assert.assertFalse(OTPAuthenticator.isCode(null));
	}
}
