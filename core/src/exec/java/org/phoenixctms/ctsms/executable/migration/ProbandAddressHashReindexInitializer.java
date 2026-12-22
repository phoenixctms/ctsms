package org.phoenixctms.ctsms.executable.migration;

import java.util.Arrays;
import java.util.List;

import org.phoenixctms.ctsms.domain.ProbandAddress;
import org.phoenixctms.ctsms.domain.ProbandAddressDao;
import org.phoenixctms.ctsms.security.SearchHashColumn;
import org.springframework.beans.factory.annotation.Autowired;

public class ProbandAddressHashReindexInitializer extends EncryptedStringHashReindexInitializer<ProbandAddress, ProbandAddressDao> {

	@Autowired
	private ProbandAddressDao probandAddressDao;

	@Override
	protected ProbandAddressDao getDao() {
		return probandAddressDao;
	}

	@Override
	protected void persist(ProbandAddressDao dao, ProbandAddress entity) throws Exception {
		dao.update(entity);
	}

	@Override
	protected List<StringHashField<ProbandAddress>> getStringHashFields() {
		return Arrays.asList(
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_COUNTRY_NAME, ProbandAddress::getCountryNameIv, ProbandAddress::getEncryptedCountryName,
						ProbandAddress::getCountryNameHash, ProbandAddress::setCountryNameHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_PROVINCE, ProbandAddress::getProvinceIv, ProbandAddress::getEncryptedProvince, ProbandAddress::getProvinceHash,
						ProbandAddress::setProvinceHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_ZIP_CODE, ProbandAddress::getZipCodeIv, ProbandAddress::getEncryptedZipCode, ProbandAddress::getZipCodeHash,
						ProbandAddress::setZipCodeHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_CITY_NAME, ProbandAddress::getCityNameIv, ProbandAddress::getEncryptedCityName, ProbandAddress::getCityNameHash,
						ProbandAddress::setCityNameHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_STREET_NAME, ProbandAddress::getStreetNameIv, ProbandAddress::getEncryptedStreetName, ProbandAddress::getStreetNameHash,
						ProbandAddress::setStreetNameHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_HOUSE_NUMBER, ProbandAddress::getHouseNumberIv, ProbandAddress::getEncryptedHouseNumber, ProbandAddress::getHouseNumberHash,
						ProbandAddress::setHouseNumberHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_ENTRANCE, ProbandAddress::getEntranceIv, ProbandAddress::getEncryptedEntrance, ProbandAddress::getEntranceHash,
						ProbandAddress::setEntranceHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_DOOR_NUMBER, ProbandAddress::getDoorNumberIv, ProbandAddress::getEncryptedDoorNumber, ProbandAddress::getDoorNumberHash,
						ProbandAddress::setDoorNumberHash),
				encryptedStringField(SearchHashColumn.PROBAND_ADDRESS_CARE_OF, ProbandAddress::getCareOfIv, ProbandAddress::getEncryptedCareOf, ProbandAddress::getCareOfHash,
						ProbandAddress::setCareOfHash));
	}
}
