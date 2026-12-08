package org.phoenixctms.ctsms.security.reencrypt;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.crypto.SecretKey;

import org.phoenixctms.ctsms.enumeration.FileModule;
import org.phoenixctms.ctsms.security.CipherStream;
import org.phoenixctms.ctsms.security.CryptoUtil;
import org.phoenixctms.ctsms.security.VerifyMD5InputStream;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public abstract class FileReEncrypter<T> extends ReEncrypter<T> {

	private static void deleteExternalFile(java.io.File externalFile) {
		try {
			if (externalFile.isFile()) {
				externalFile.delete();
			}
		} catch (Exception e) {
		}
	}

	@Override
	protected void reEncrypt(T item, SecretKey oldDepartmentKey, SecretKey newDepartmentKey) throws Exception {
		String oldFileName = getExternalFileName(item);
		InputStream plainTextStream = new VerifyMD5InputStream(
				CryptoUtil.createDecryptionStream(getIv(item), oldDepartmentKey, CoreUtil.createFileServiceFileInputStream(oldFileName)), getMd5(item));
		String newFileName = CoreUtil.createExternalFileName(CoreUtil.getExternalFileDirectoryPrefix(getModule(item)), oldFileName);
		final java.io.File oldExternalFile = new java.io.File(CoreUtil.getFileServiceExternalFilename(oldFileName));
		final java.io.File externalFile = new java.io.File(CoreUtil.getFileServiceExternalFilename(newFileName));
		CipherStream cipherStream = CryptoUtil.createEncryptionStream(newDepartmentKey, new FileOutputStream(externalFile));
		int nRead;
		long totalRead = 0;
		byte[] block = new byte[CommonUtil.INPUTSTREAM_BUFFER_BLOCKSIZE];
		boolean written = false;
		try {
			while ((nRead = plainTextStream.read(block, 0, block.length)) != -1) {
				cipherStream.write(block, 0, nRead);
				totalRead += nRead;
			}
			// close() writes the final cipher block: a failure there must fail the re-encryption, before the old copy is given up.
			cipherStream.close();
			written = true;
		} finally {
			try {
				plainTextStream.close();
			} catch (IOException e) {
			}
			if (!written) {
				try {
					cipherStream.close();
				} catch (IOException e) {
				}
				deleteExternalFile(externalFile);
			}
		}
		setExternalFileName(item, newFileName);
		setIv(item, cipherStream.getIv());
		// the old copy (encrypted with the old key) goes once the new file name is committed; on a rollback, the new copy goes instead.
		// without a transaction, the old copy is kept, as it cannot be known whether the new file name is ever stored.
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {

				@Override
				public void afterCompletion(int status) {
					if (status == TransactionSynchronization.STATUS_COMMITTED) {
						deleteExternalFile(oldExternalFile);
					} else if (status == TransactionSynchronization.STATUS_ROLLED_BACK) {
						deleteExternalFile(externalFile);
					}
				}
			});
		}
	}

	protected abstract FileModule getModule(T item);

	protected abstract String getMd5(T item);

	protected abstract String getExternalFileName(T item);

	protected abstract void setExternalFileName(T item, String externalFileName);

	protected abstract byte[] getIv(T item);

	protected abstract void setIv(T item, byte[] iv);
}
