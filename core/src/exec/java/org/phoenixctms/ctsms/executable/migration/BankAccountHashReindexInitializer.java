package org.phoenixctms.ctsms.executable.migration;

import java.util.Arrays;
import java.util.List;

import org.phoenixctms.ctsms.domain.BankAccount;
import org.phoenixctms.ctsms.domain.BankAccountDao;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.springframework.beans.factory.annotation.Autowired;

public class BankAccountHashReindexInitializer extends EncryptedStringHashReindexInitializer<BankAccount, BankAccountDao> {

	@Autowired
	private BankAccountDao bankAccountDao;

	@Override
	protected BankAccountDao getDao() {
		return bankAccountDao;
	}

	@Override
	protected void persist(BankAccountDao dao, BankAccount entity) throws Exception {
		dao.update(entity);
	}

	@Override
	protected List<StringHashField<BankAccount>> getStringHashFields() {
		return Arrays.asList(
				encryptedStringField(SearchHashColumn.BANK_ACCOUNT_ACCOUNT_HOLDER_NAME, BankAccount::getAccountHolderNameIv, BankAccount::getEncryptedAccountHolderName,
						BankAccount::getAccountHolderNameHash, BankAccount::setAccountHolderNameHash),
				encryptedStringField(SearchHashColumn.BANK_ACCOUNT_ACCOUNT_NUMBER, BankAccount::getAccountNumberIv, BankAccount::getEncryptedAccountNumber, BankAccount::getAccountNumberHash,
						BankAccount::setAccountNumberHash),
				encryptedStringField(SearchHashColumn.BANK_ACCOUNT_BANK_CODE_NUMBER, BankAccount::getBankCodeNumberIv, BankAccount::getEncryptedBankCodeNumber,
						BankAccount::getBankCodeNumberHash, BankAccount::setBankCodeNumberHash),
				encryptedStringField(SearchHashColumn.BANK_ACCOUNT_BANK_NAME, BankAccount::getBankNameIv, BankAccount::getEncryptedBankName, BankAccount::getBankNameHash,
						BankAccount::setBankNameHash),
				encryptedStringField(SearchHashColumn.BANK_ACCOUNT_BIC, BankAccount::getBicIv, BankAccount::getEncryptedBic, BankAccount::getBicHash, BankAccount::setBicHash),
				encryptedStringField(SearchHashColumn.BANK_ACCOUNT_IBAN, BankAccount::getIbanIv, BankAccount::getEncryptedIban, BankAccount::getIbanHash, BankAccount::setIbanHash));
	}
}
