package org.phoenixctms.ctsms.executable.xls;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.phoenixctms.ctsms.Search;
import org.phoenixctms.ctsms.SearchParameter;
import org.phoenixctms.ctsms.domain.AspDao;
import org.phoenixctms.ctsms.domain.AspSubstanceDao;
import org.phoenixctms.ctsms.enumeration.TextBundle;
import org.phoenixctms.ctsms.exception.AuthenticationException;
import org.phoenixctms.ctsms.exception.AuthorisationException;
import org.phoenixctms.ctsms.exception.ServiceException;
import org.phoenixctms.ctsms.fileprocessors.xls.RowProcessor;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsImporterBase;
import org.phoenixctms.ctsms.fileprocessors.xls.XlsImporterContext;
import org.phoenixctms.ctsms.pdf.PDFGlyphCheck;
import org.phoenixctms.ctsms.service.shared.FileService;
import org.phoenixctms.ctsms.service.shared.InputFieldService;
import org.phoenixctms.ctsms.util.ChunkedRemoveAll;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.ExecUtil;
import org.phoenixctms.ctsms.util.JobOutput;
import org.phoenixctms.ctsms.vo.AuthenticationVO;
import org.phoenixctms.ctsms.vo.FileStreamOutVO;
import org.springframework.beans.factory.annotation.Autowired;

public class XlsImporter extends XlsImporterBase {

	private static Search getRevisionSearch(String revision) {
		return new Search(new SearchParameter[] {
				new SearchParameter("revision", revision, SearchParameter.EQUAL_COMPARATOR) });
	}

	@Autowired
	protected SelectionSetValueRowProcessor selectionSetValueRowProcessor;
	@Autowired
	protected InputFieldUnitRowProcessor inputFieldUnitRowProcessor;
	@Autowired
	protected InputFieldRowProcessor inputFieldRowProcessor;
	@Autowired
	protected EcrfFieldRowProcessor ecrfFieldRowProcessor;
	@Autowired
	protected EcrfRowProcessor ecrfRowProcessor;
	@Autowired
	protected InquiryRowProcessor inquiryRowProcessor;
	@Autowired
	protected ProbandListEntryTagRowProcessor probandListEntryTagRowProcessor;
	@Autowired
	protected AspRowProcessor aspRowProcessor;
	@Autowired
	protected RandomizationListCodeRowProcessor randomizationListCodeRowProcessor;
	@Autowired
	protected AspDao aspDao;
	@Autowired
	protected AspSubstanceDao aspSubstanceDao;
	@Autowired
	private FileService fileService;

	public XlsImporter() {
	}

	@Autowired
	private InputFieldService inputFieldService;

	/**
	 * Merges the localization texts of the optional l10n_* sheets (files without them import as before).
	 */
	protected void loadL10nTexts(XlsImporterContext context) throws Throwable {
		for (TextBundle bundle : CommonUtil.getInputFieldL10nBundles()) {
			L10nTextRowProcessor processor = new L10nTextRowProcessor(bundle, inputFieldService);
			setContext(processor, context, false);
			readRows(context, context.getEncoding(), processor);
		}
	}

	/**
	 * Lists the characters of the imported texts that the fonts of the eCRF, inquiry and proband list attribute PDFs cannot
	 * print (they print as a placeholder there). The import itself is not affected.
	 */
	protected void checkPdfGlyphs(XlsImporterContext context) {
		Collection<PDFGlyphCheck.MissingGlyph> missing = PDFGlyphCheck.check(context.getPdfTexts());
		if (missing.size() > 0) {
			jobOutput.println("WARNING: " + missing.size() + " character(s) of the imported texts cannot be printed in PDFs with the configured fonts:");
			Iterator<String> it = PDFGlyphCheck.toStrings(missing).iterator();
			while (it.hasNext()) {
				jobOutput.println(it.next());
			}
		}
	}

	private XlsImporterContext createContext(RowProcessor processor, String fileName, String encoding, boolean mandatory) {
		XlsImporterContext context = new XlsImporterContext(this, fileName, encoding);
		setContext(processor, context, mandatory);
		return context;
	}

	public EcrfFieldRowProcessor getEcrfFieldRowProcessor() {
		return ecrfFieldRowProcessor;
	}

	public InputFieldUnitRowProcessor getInputFieldUnitRowProcessor() {
		return inputFieldUnitRowProcessor;
	}

	public SelectionSetValueRowProcessor getSelectionSetValueRowProcessor() {
		return selectionSetValueRowProcessor;
	}

	public long loadAsps(String fileName, String encoding, boolean removeAllBeforeInsert, String revision) throws Throwable {
		XlsImporterContext context = createContext(aspRowProcessor, fileName, encoding, true);
		if (CommonUtil.isEmptyString(revision)) {
			revision = ExecUtil.removeExtension((new File(fileName)).getName());
			jobOutput.println("no asp revision specified, using " + revision);
		} else {
			jobOutput.println("using asp revision " + revision);
		}
		aspRowProcessor.setRevision(revision);
		long medicationCount = aspDao.getMedicationCount(revision);
		if (medicationCount > 0) {
			throw new IllegalArgumentException("asps of revision " + revision + " are used by " + medicationCount + " medications");
		}
		medicationCount = aspSubstanceDao.getMedicationCount(revision);
		if (medicationCount > 0) {
			throw new IllegalArgumentException("asp substances of revision " + revision + " are used by medications " + medicationCount + " times");
		}
		if (removeAllBeforeInsert) {
			removeAspRecords(revision);
			jobOutput.println("asp revision " + revision + " cleared");
		}
		return readRows(context, encoding, aspRowProcessor);
	}

	public long loadRandomizationLists(String fileName, String encoding, AuthenticationVO auth, Long trialId, boolean purge) throws Throwable {
		XlsImporterContext context = createContext(randomizationListCodeRowProcessor, fileName, encoding, true);
		context.setAuth(auth);
		context.setEntityId(trialId);
		randomizationListCodeRowProcessor.setPurge(purge);
		return readRows(context, encoding, randomizationListCodeRowProcessor);
	}

	protected long loadEcrfFields(XlsImporterContext context) throws Throwable {
		setContext(ecrfFieldRowProcessor, context, true);
		return readRows(context, context.getEncoding(), ecrfFieldRowProcessor);
	}

	public long loadEcrfs(String fileName, String encoding, AuthenticationVO auth, Long trialId) throws Throwable {
		XlsImporterContext context = createContext(ecrfRowProcessor, fileName, encoding, true);
		context.setAuth(auth);
		context.setEntityId(trialId);
		long rowCount = readRows(context, encoding, ecrfRowProcessor);
		loadL10nTexts(context);
		checkPdfGlyphs(context);
		return rowCount;
	}

	public long loadInquiries(String fileName, String encoding, AuthenticationVO auth, Long trialId) throws Throwable {
		XlsImporterContext context = createContext(inquiryRowProcessor, fileName, encoding, true);
		context.setAuth(auth);
		context.setEntityId(trialId);
		long rowCount = readRows(context, encoding, inquiryRowProcessor);
		inquiryRowProcessor.addUpdateInquiries();
		loadL10nTexts(context);
		checkPdfGlyphs(context);
		return rowCount;
	}

	public long loadProbandListEntryTags(String fileName, String encoding, AuthenticationVO auth, Long trialId) throws Throwable {
		XlsImporterContext context = createContext(probandListEntryTagRowProcessor, fileName, encoding, true);
		context.setAuth(auth);
		context.setEntityId(trialId);
		long rowCount = readRows(context, encoding, probandListEntryTagRowProcessor);
		probandListEntryTagRowProcessor.addUpdateProbandListEntryTags();
		loadL10nTexts(context);
		checkPdfGlyphs(context);
		return rowCount;
	}

	public long loadInputFields(String fileName, String encoding, AuthenticationVO auth) throws Throwable {
		XlsImporterContext context = createContext(inputFieldRowProcessor, fileName, encoding, true);
		context.setAuth(auth);
		long rowCount = readRows(context, encoding, inputFieldRowProcessor);
		loadL10nTexts(context);
		checkPdfGlyphs(context);
		return rowCount;
	}

	protected long loadInputFields(XlsImporterContext context) throws Throwable {
		setContext(inputFieldRowProcessor, context, false);
		return readRows(context, context.getEncoding(), inputFieldRowProcessor);
	}

	protected long loadSelectionSetValues(XlsImporterContext context) throws Throwable {
		setContext(selectionSetValueRowProcessor, context, context.isMandatory(inputFieldRowProcessor));
		return readRows(context, context.getEncoding(), selectionSetValueRowProcessor);
	}

	protected long loadInputFieldUnits(XlsImporterContext context) throws Throwable {
		setContext(inputFieldUnitRowProcessor, context, false); // workbooks of earlier versions do not have this sheet
		return readRows(context, context.getEncoding(), inputFieldUnitRowProcessor);
	}

	protected InputStream getInputStream(String fileName, AuthenticationVO auth) throws AuthenticationException,
			AuthorisationException, ServiceException, FileNotFoundException {
		if (CommonUtil.isEmptyString(fileName)) {
			jobOutput.println("reading from job");
			return new ByteArrayInputStream(((JobOutput) jobOutput).getJobFile().getDatas());
		} else {
			try {
				long fileId = Long.parseLong(fileName);
				FileStreamOutVO file = fileService.getFileStream(auth, fileId);
				jobOutput.println("reading from file ID " + fileName + " (" + file.getFileName() + ")");
				return file.getStream();
			} catch (NumberFormatException e) {
				jobOutput.println("reading from file " + fileName);
				return new FileInputStream(fileName);
			}
		}
	}

	private void removeAspRecords(String revision) throws Exception {
		ChunkedRemoveAll<AspDao> aspRemover = new ChunkedRemoveAll<AspDao>(
				aspDao, getRevisionSearch(revision)) {

			@Override
			protected Collection<Object> convertPage(Collection<Object> page) {
				return new HashSet(page);
			}

			@Override
			protected Method getRemoveMethod(Class dao) throws NoSuchMethodException, SecurityException {
				return dao.getMethod("removeTxn", Long.class);
			}

			@Override
			protected Method getRemovePageMethod(Class dao) throws NoSuchMethodException, SecurityException {
				return dao.getMethod("removeAllTxn", Set.class);
			}

			@Override
			protected boolean removePageDone(int pageSize, Object removePageResult) {
				jobOutput.println(pageSize + " asp records removed");
				return true;
			}
		};
		aspRemover.remove();
	}

	private void setContext(RowProcessor processor, XlsImporterContext context, boolean mandatory) {
		context.setMandatory(processor, mandatory);
		processor.setContext(context);
		processor.setJobOutput(jobOutput);
	}
}
