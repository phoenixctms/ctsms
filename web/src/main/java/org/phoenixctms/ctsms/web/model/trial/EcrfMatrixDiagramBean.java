package org.phoenixctms.ctsms.web.model.trial;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.vo.ECRFMatrixCellVO;
import org.phoenixctms.ctsms.vo.ECRFStatusTypeVO;
import org.phoenixctms.ctsms.web.util.MessageCodes;
import org.phoenixctms.ctsms.web.util.WebUtil;

/**
 * The eCRF status of each proband, eCRF and visit.
 */
public class EcrfMatrixDiagramBean extends TrialDiagramBeanBase {

	@Override
	protected LinkedHashMap<String, Object> getData() throws AuthenticationException, AuthorisationException, ServiceException {
		Collection<ECRFMatrixCellVO> cellVOs = WebUtil.getServiceLocator().getTrialService().getEcrfMatrix(WebUtil.getAuthentication(), getTrialId(), getDepartmentId());
		if (cellVOs.isEmpty()) {
			return null;
		}
		ArrayList<LinkedHashMap<String, Object>> statuses = new ArrayList<LinkedHashMap<String, Object>>();
		HashMap<Long, Integer> statusIndexes = new HashMap<Long, Integer>();
		Iterator<ECRFStatusTypeVO> statusIt = WebUtil.getServiceLocator().getSelectionSetService().getAllEcrfStatusTypes(WebUtil.getAuthentication()).iterator();
		while (statusIt.hasNext()) {
			ECRFStatusTypeVO statusType = statusIt.next();
			LinkedHashMap<String, Object> status = new LinkedHashMap<String, Object>();
			status.put("label", statusType.getName());
			status.put("color", "#".concat(statusType.getColor().getValue()));
			statusIndexes.put(statusType.getId(), statuses.size());
			statuses.add(status);
		}
		ArrayList<long[]> rows = new ArrayList<long[]>(); // position, proband id
		HashMap<Long, Integer> rowIndexes = new HashMap<Long, Integer>();
		ArrayList<String[]> columns = new ArrayList<String[]>(); // eCRF, visit
		HashMap<String, Integer> columnIndexes = new HashMap<String, Integer>();
		ArrayList<int[]> cells = new ArrayList<int[]>(cellVOs.size()); // row, column, status, forms
		Iterator<ECRFMatrixCellVO> it = cellVOs.iterator();
		while (it.hasNext()) {
			ECRFMatrixCellVO cell = it.next();
			Integer row = rowIndexes.get(cell.getListEntryId());
			if (row == null) {
				row = rows.size();
				rowIndexes.put(cell.getListEntryId(), row);
				rows.add(new long[] { cell.getPosition(), cell.getProbandId() });
			}
			String columnKey = new StringBuilder().append(cell.getEcrfId()).append(':').append(cell.getVisitId()).toString();
			Integer column = columnIndexes.get(columnKey);
			if (column == null) {
				column = columns.size();
				columnIndexes.put(columnKey, column);
				columns.add(new String[] { cell.getEcrfName(), cell.getVisitToken() });
			}
			Integer status = cell.getStatusId() != null ? statusIndexes.get(cell.getStatusId()) : null;
			cells.add(new int[] { row, column, status != null ? status : -1, (int) cell.getFormCount() });
		}
		LinkedHashMap<String, Object> data = new LinkedHashMap<String, Object>();
		data.put("statuses", statuses);
		data.put("rows", rows);
		data.put("columns", columns);
		data.put("cells", cells);
		addText(data, "notStarted", MessageCodes.ECRF_MATRIX_DIAGRAM_NOT_STARTED);
		addText(data, "notApplicable", MessageCodes.ECRF_MATRIX_DIAGRAM_NOT_APPLICABLE);
		addText(data, "proband", MessageCodes.ECRF_MATRIX_DIAGRAM_PROBAND);
		addText(data, "forms", MessageCodes.ECRF_MATRIX_DIAGRAM_FORMS);
		return data;
	}
}
