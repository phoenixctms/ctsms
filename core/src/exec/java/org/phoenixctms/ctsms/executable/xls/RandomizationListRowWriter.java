package org.phoenixctms.ctsms.executable.xls;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

import org.phoenixctms.ctsms.enumeration.RandomizationMode;
import org.phoenixctms.ctsms.fileprocessors.xls.RowWriter;
import org.phoenixctms.ctsms.service.trial.TrialService;
import org.phoenixctms.ctsms.util.randomization.Randomization;
import org.phoenixctms.ctsms.vo.InputFieldSelectionSetValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagOutVO;
import org.phoenixctms.ctsms.vo.StratificationRandomizationListOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Writes the randomization list(s) of a trial in the layout the randomization list import reads: the list items
 * (proband group tokens or selection set values) in the first column, and for stratified randomization one column per
 * stratification field holding the selection set value of the stratum. Lists of randomization codes are not exported,
 * as their code values are blinded.
 */
public class RandomizationListRowWriter extends RowWriter {

	private final static String SHEET_NAME = "randomizationlist";
	private final static int ITEM_COLUMN_INDEX = 0;
	private final static String GROUP_ITEM_COLUMN_NAME = "proband group";
	private final static String SELECTION_SET_VALUE_ITEM_COLUMN_NAME = "value";
	private RandomizationMode randomizationMode;
	private ArrayList<ProbandListEntryTagOutVO> stratificationTags;
	@Autowired
	protected TrialService trialService;

	public RandomizationListRowWriter() {
		super();
		stratificationTags = new ArrayList<ProbandListEntryTagOutVO>();
	}

	@Override
	public String getSheetName() {
		return SHEET_NAME;
	}

	@Override
	public void init() {
		super.init();
		randomizationMode = null;
		stratificationTags.clear();
		context.getSpreadSheet(this);
	}

	@Override
	public void printHeaderRow() throws Exception {
		TrialOutVO trial = trialService.getTrial(context.getAuth(), context.getEntityId(this));
		randomizationMode = trial.getRandomization() != null ? trial.getRandomization().getMode() : null;
		String modeName = trial.getRandomization() != null ? trial.getRandomization().getName() : "none";
		if (!Randomization.isListRandomization(randomizationMode)) {
			throw new IllegalArgumentException("randomization mode of the trial (" + modeName + ") uses no randomization list");
		}
		if (Randomization.isRandomizationListCodes(randomizationMode)) {
			throw new IllegalArgumentException("randomization mode of the trial (" + modeName
					+ ") uses randomization codes: exporting them would break the blind");
		}
		if (Randomization.isStratifiedRandomization(randomizationMode)) {
			stratificationTags.addAll(trialService.getProbandListEntryTagList(context.getAuth(), context.getEntityId(this), null, true));
		}
		String[] values = new String[1 + stratificationTags.size()];
		values[ITEM_COLUMN_INDEX] = Randomization.isGroupRandomization(randomizationMode) ? GROUP_ITEM_COLUMN_NAME : SELECTION_SET_VALUE_ITEM_COLUMN_NAME;
		for (int i = 0; i < stratificationTags.size(); i++) {
			values[ITEM_COLUMN_INDEX + 1 + i] = stratificationTags.get(i).getField().getNameL10nKey();
		}
		printRow(values);
	}

	@Override
	public void printRows() throws Throwable {
		if (Randomization.isStratifiedRandomization(randomizationMode)) {
			Iterator<StratificationRandomizationListOutVO> it = trialService.getStratificationRandomizationListList(context.getAuth(), context.getEntityId(this), null)
					.iterator();
			while (it.hasNext()) {
				StratificationRandomizationListOutVO randomizationList = it.next();
				printRows(randomizationList.getRandomizationList(), randomizationList.getSelectionSetValues());
			}
		} else {
			printRows(trialService.getTrialRandomizationList(context.getAuth(), context.getEntityId(this)).getRandomizationList(), null);
		}
	}

	private void printRows(String randomizationList, Collection<InputFieldSelectionSetValueOutVO> selectionSetValues) throws Exception {
		HashMap<Long, String> stratumValues = new HashMap<Long, String>();
		if (selectionSetValues != null) {
			Iterator<InputFieldSelectionSetValueOutVO> it = selectionSetValues.iterator();
			while (it.hasNext()) {
				InputFieldSelectionSetValueOutVO selectionSetValue = it.next();
				stratumValues.put(selectionSetValue.getField().getId(), selectionSetValue.getValue());
			}
		}
		Iterator<String> itemsIt = Randomization.splitRandomizationList(randomizationList).iterator();
		while (itemsIt.hasNext()) {
			String[] values = new String[1 + stratificationTags.size()];
			values[ITEM_COLUMN_INDEX] = itemsIt.next();
			for (int i = 0; i < stratificationTags.size(); i++) {
				values[ITEM_COLUMN_INDEX + 1 + i] = stratumValues.get(stratificationTags.get(i).getField().getId());
			}
			printRow(values);
		}
	}
}
