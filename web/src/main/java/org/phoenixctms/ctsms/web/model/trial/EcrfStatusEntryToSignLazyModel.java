package org.phoenixctms.ctsms.web.model.trial;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.PSFVO;
import org.phoenixctms.ctsms.web.model.LazyDataModelBase;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The eCRFs the user may sign: verified eCRFs of the trials the user's identity is a team member with the sign flag in.
 */
public class EcrfStatusEntryToSignLazyModel extends LazyDataModelBase<ECRFStatusEntryVO> {

	// the rows of the page shown last, in table order:
	private LinkedHashMap<Long, ECRFStatusEntryVO> pageRows;
	// every row shown so far, as loaded last (its version is the one the user saw):
	private HashMap<Long, ECRFStatusEntryVO> shownRows;

	public EcrfStatusEntryToSignLazyModel() {
		super();
		pageRows = new LinkedHashMap<Long, ECRFStatusEntryVO>();
		shownRows = new HashMap<Long, ECRFStatusEntryVO>();
	}

	@Override
	protected Collection<ECRFStatusEntryVO> getLazyResult(PSFVO psf) {
		pageRows.clear();
		try {
			Collection<ECRFStatusEntryVO> result = WebUtil.getServiceLocator().getTrialService().getEcrfStatusEntriesToSign(WebUtil.getAuthentication(), null, null, psf);
			Iterator<ECRFStatusEntryVO> it = result.iterator();
			while (it.hasNext()) {
				ECRFStatusEntryVO ecrfStatusEntry = it.next();
				pageRows.put(ecrfStatusEntry.getId(), ecrfStatusEntry);
				shownRows.put(ecrfStatusEntry.getId(), ecrfStatusEntry);
			}
			return result;
		} catch (ServiceException | AuthorisationException | IllegalArgumentException e) {
		} catch (AuthenticationException e) {
			WebUtil.publishException(e);
		}
		return new ArrayList<ECRFStatusEntryVO>();
	}

	public Collection<ECRFStatusEntryVO> getPageRows() {
		return pageRows.values();
	}

	@Override
	protected ECRFStatusEntryVO getRowElement(Long id) {
		// no row selection in this table:
		return shownRows.get(id);
	}

	public ECRFStatusEntryVO getShownRow(Long id) {
		return shownRows.get(id);
	}
}
