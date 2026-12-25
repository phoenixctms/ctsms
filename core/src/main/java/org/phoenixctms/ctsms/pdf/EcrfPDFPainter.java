package org.phoenixctms.ctsms.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TreeSet;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.pdf.EcrfPDFBlock.BlockType;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.ECRFFieldValueOutVO;
import org.phoenixctms.ctsms.vo.ECRFOutVO;
import org.phoenixctms.ctsms.vo.ECRFPDFVO;
import org.phoenixctms.ctsms.vo.ECRFStatusEntryVO;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.InputFieldImageVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryTagValueOutVO;
import org.phoenixctms.ctsms.vo.SignatureVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;

public class EcrfPDFPainter extends PDFPainterBase implements PDFOutput {

	protected int blockIndex;
	protected ArrayList<EcrfPDFBlock> blocks;
	protected EcrfPDFBlockCursor cursor;
	protected HashMap<Long, HashMap<Long, PDFJpeg>> inputFieldSketchImages;
	protected HashMap<Long, PDFJpeg> inputFieldIllustrationImages;
	protected ECRFPDFVO pdfVO;
	protected Collection<ProbandListEntryOutVO> listEntryVOs;
	protected TreeSet<VisitOutVO> visitVOs;
	protected TreeSet<ECRFOutVO> ecrfVOs;
	protected HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> valueVOMap;
	protected HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>> logVOMap;
	protected HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesVOMap;
	protected HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>> statusEntryVOMap;
	protected HashMap<Long, SignatureVO> signatureVOMap;
	protected HashMap<Long, InputFieldImageVO> inputFieldImageVOMap;
	protected FileValueImageDataProvider fileValueImageData;
	protected boolean blank;
	protected float pageWidth;
	protected float pageHeight;
	protected PDFont fontA;
	protected PDFont fontB;
	protected PDFont fontC;
	protected PDFont fontD;
	protected PDFJpeg checkboxCheckedImage;
	protected PDFJpeg checkboxUncheckedImage;
	protected PDFJpeg radioOnImage;
	protected PDFJpeg radioOffImage;
	protected PDFJpeg selectboxCheckedImage;
	protected PDFJpeg selectboxUncheckedImage;
	protected PDFJpeg checkboxCheckedPresetImage;
	protected PDFJpeg radioOnPresetImage;
	protected PDFJpeg selectboxCheckedPresetImage;
	protected PDFJpeg signatureValidImage;
	protected PDFJpeg signatureInvalidImage;
	protected PDFJpeg signatureAvailableImage;
	protected final static PDRectangle DEFAULT_PAGE_SIZE = PDRectangle.A4;
	protected static final String ECRF_PDF_FILENAME_PREFIX = "ecrf_";

	public EcrfPDFPainter() {
		super();
		blocks = new ArrayList<EcrfPDFBlock>();
		inputFieldSketchImages = new HashMap<Long, HashMap<Long, PDFJpeg>>();
		inputFieldIllustrationImages = new HashMap<Long, PDFJpeg>();
		pdfVO = new ECRFPDFVO();
		cursor = new EcrfPDFBlockCursor(this);
		setDrawPageNumbers(Settings.getBoolean(EcrfPDFSettingCodes.SHOW_PAGE_NUMBERS, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SHOW_PAGE_NUMBERS));
	}

	protected void drawBlock(PDPageContentStream contentStream, EcrfPDFBlock block) throws Exception {
		if (BlockType.NEW_ECRF.equals(block.getType())) {
			cursor.setSectionY(cursor.getBlockY());
			cursor.setIndexY(cursor.getBlockY());
		} else if (BlockType.NEW_SECTION.equals(block.getType())) {
			cursor.setSectionY(cursor.getBlockY());
			cursor.setIndexY(cursor.getBlockY());
		} else if (BlockType.NEW_INDEX.equals(block.getType())) {
			cursor.setIndexY(cursor.getBlockY());
		}
		cursor.setBlocks(block);
		cursor.setBlockY(cursor.getBlockY() - block.renderBlock(contentStream, cursor));
	}

	@Override
	public void drawNextBlock(PDPageContentStream contentStream) throws Exception {
		drawBlock(contentStream, blocks.get(blockIndex));
		blockIndex++;
	}

	@Override
	public void drawPage(PDPageContentStream contentStream) throws Exception {
		if (cursor.getEcrfBlock() != null) {
			(new EcrfPDFBlock(cursor.getEcrfBlock(), BlockType.PAGE_TITLE, true)).renderBlock(contentStream, cursor);
		}
	}

	@Override
	public void drawPageBreakNewPage(PDPageContentStream contentStream) throws Exception {
		EcrfPDFBlock block = blocks.get(blockIndex);
		if (BlockType.INPUT_FIELD.equals(block.getType())
				|| BlockType.AUDIT_TRAIL_VALUE.equals(block.getType())
				|| BlockType.FIELD_STATUS_ENTRY.equals(block.getType())
				|| BlockType.NEW_SECTION.equals(block.getType())
				|| BlockType.NEW_INDEX.equals(block.getType())) {
			// paint ecrf header again
			drawBlock(contentStream, new EcrfPDFBlock(cursor.getEcrfBlock(), true));
		}
		if (BlockType.INPUT_FIELD.equals(block.getType())
				|| BlockType.AUDIT_TRAIL_VALUE.equals(block.getType())
				|| BlockType.FIELD_STATUS_ENTRY.equals(block.getType())) {
			// start section+index again
			drawBlock(contentStream, new EcrfPDFBlock(cursor.getSectionBlock(), true));
			drawBlock(contentStream, new EcrfPDFBlock(cursor.getIndexBlock(), true));
		}
	}

	@Override
	public void drawPageBreakOldPage(PDPageContentStream contentStream) throws Exception {
		EcrfPDFBlock block = blocks.get(blockIndex - 1);
		if (BlockType.INPUT_FIELD.equals(block.getType())
				|| BlockType.AUDIT_TRAIL_VALUE.equals(block.getType())
				|| BlockType.FIELD_STATUS_ENTRY.equals(block.getType())) {
			drawBlock(contentStream, new EcrfPDFBlock(BlockType.END_OF_INDEX, true));
			drawBlock(contentStream, new EcrfPDFBlock(BlockType.END_OF_SECTION, true));
		}
	}

	@Override
	protected void drawPageNumber(PDFImprinter writer, PDPage page, int pageNumber, int totalPages) throws IOException {
		PDPageContentStream contentStream = writer.openContentStream(page);
		PDFUtil.renderTextLine(
				contentStream,
				fontA,
				PDFUtil.FontSize.TINY,
				Settings.getColor(EcrfPDFSettingCodes.TEXT_COLOR, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.TEXT_COLOR),
				L10nUtil.getEcrfPDFLabel(Locales.ECRF_PDF, getDepartmentId(), EcrfPDFLabelCodes.PAGE_NUMBER, "", pageNumber, totalPages),
				Settings.getFloat(EcrfPDFSettingCodes.PAGE_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.PAGE_LEFT_MARGIN)
						+ (pageWidth - Settings.getFloat(EcrfPDFSettingCodes.PAGE_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.PAGE_LEFT_MARGIN) - Settings.getFloat(
								EcrfPDFSettingCodes.PAGE_RIGHT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.PAGE_RIGHT_MARGIN)) / 2.0f,
				Settings.getFloat(EcrfPDFSettingCodes.PAGE_LOWER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.PAGE_LOWER_MARGIN), PDFUtil.Alignment.BOTTOM_CENTER);
		writer.closeContentStream();
	}

	public PDFJpeg getCheckboxCheckedImage() {
		return checkboxCheckedImage;
	}

	public PDFJpeg getCheckboxCheckedPresetImage() {
		return checkboxCheckedPresetImage;
	}

	public PDFJpeg getCheckboxUncheckedImage() {
		return checkboxUncheckedImage;
	}

	@Override
	public PDRectangle getDefaultPageSize() {
		return DEFAULT_PAGE_SIZE;
	}

	protected ECRFStatusEntryVO getEcrfStatusEntry(Long listEntryId, Long ecrfId, Long visitId, Long repeatIndex) {
		HashMap<Long, ECRFStatusEntryVO> repeatMap = getEcrfStatusEntryRepeatMap(listEntryId, ecrfId, visitId);
		if (repeatMap != null) {
			return repeatMap.get(repeatIndex);
		}
		return null;
	}

	private HashMap<Long, ECRFStatusEntryVO> getEcrfStatusEntryRepeatMap(Long listEntryId, Long ecrfId, Long visitId) {
		if (statusEntryVOMap != null) {
			HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>> ecrfStatusEntryVisitsVOMap = statusEntryVOMap.get(listEntryId);
			if (ecrfStatusEntryVisitsVOMap != null) {
				HashMap<Long, HashMap<Long, ECRFStatusEntryVO>> visitMap = ecrfStatusEntryVisitsVOMap.get(ecrfId);
				if (visitMap != null) {
					return visitMap.get(visitId);
				}
			}
		}
		return null;
	}

	/**
	 * The entries of the eCRF to print, in the order they were added: null for an eCRF that is not repeatable, else the repeat indexes.
	 */
	protected Collection<Long> getEcrfRepeatIndexes(Long listEntryId, Long ecrfId, Long visitId) {
		HashMap<Long, ECRFStatusEntryVO> repeatMap = getEcrfStatusEntryRepeatMap(listEntryId, ecrfId, visitId);
		if (repeatMap != null) {
			return new ArrayList<Long>(repeatMap.keySet());
		}
		return new ArrayList<Long>();
	}

	protected Collection<ECRFFieldValueOutVO> getEcrfValues(Long listEntryId, Long ecrfId, Long visitId, Long repeatIndex) {
		if (valueVOMap != null) {
			HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>> ecrfValueVisitsVOMap = valueVOMap.get(listEntryId);
			if (ecrfValueVisitsVOMap != null) {
				HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>> visitMap = ecrfValueVisitsVOMap.get(ecrfId);
				if (visitMap != null) {
					HashMap<Long, Collection<ECRFFieldValueOutVO>> repeatMap = visitMap.get(visitId);
					if (repeatMap != null) {
						return repeatMap.get(repeatIndex);
					}
				}
			}
		}
		return null;
	}

	public PDFont getFontA() {
		return fontA;
	}

	public PDFont getFontB() {
		return fontB;
	}

	public PDFont getFontC() {
		return fontC;
	}

	public PDFont getFontD() {
		return fontD;
	}

	@Override
	public PageOrientation getPageOrientation() {
		if (Settings.getBoolean(EcrfPDFSettingCodes.LANDSCAPE, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.LANDSCAPE)) {
			return PageOrientation.LANDSCAPE;
		} else {
			return PageOrientation.PORTRAIT;
		}
	}

	public ECRFPDFVO getPdfVO() {
		return pdfVO;
	}

	public PDFJpeg getRadioOffImage() {
		return radioOffImage;
	}

	public PDFJpeg getRadioOnImage() {
		return radioOnImage;
	}

	public PDFJpeg getRadioOnPresetImage() {
		return radioOnPresetImage;
	}

	public PDFJpeg getSelectboxCheckedImage() {
		return selectboxCheckedImage;
	}

	public PDFJpeg getSelectboxCheckedPresetImage() {
		return selectboxCheckedPresetImage;
	}

	public PDFJpeg getSelectboxUncheckedImage() {
		return selectboxUncheckedImage;
	}

	public PDFJpeg getSignatureAvailableImage() {
		return signatureAvailableImage;
	}

	public PDFJpeg getSignatureInvalidImage() {
		return signatureInvalidImage;
	}

	public PDFJpeg getSignatureValidImage() {
		return signatureValidImage;
	}

	protected PDFJpeg getSketchImage(ECRFFieldValueOutVO value) {
		InputFieldOutVO field = value.getEcrfField().getField();
		HashMap<Long, PDFJpeg> sketchImages = inputFieldSketchImages.get(field.getId());
		if (sketchImages != null) {
			return sketchImages.get(value.getId());
		}
		return null;
	}

	protected PDFJpeg getSketchImage(ProbandListEntryTagValueOutVO value) {
		InputFieldOutVO field = value.getTag().getField();
		HashMap<Long, PDFJpeg> sketchImages = inputFieldSketchImages.get(field.getId());
		if (sketchImages != null) {
			return sketchImages.get(value.getId());
		}
		return null;
	}

	@Override
	public PDFTemplate getTemplate() throws Exception {
		return Settings.getPDFTemplate(EcrfPDFSettingCodes.TEMPLATE_FILE_NAME, Bundle.ECRF_PDF, getDepartmentId(), null);
	}

	protected Collection getValueLog(ECRFFieldValueOutVO value) {
		if (logVOMap != null) {
			HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>> ecrfLogVisitsVOMap = logVOMap.get(value.getListEntry().getId());
			if (ecrfLogVisitsVOMap != null) {
				HashMap<Long, HashMap<Long, HashMap<Long, Collection>>> ecrfLogRepeatsVOMap = ecrfLogVisitsVOMap.get(value.getVisit() != null ? value.getVisit().getId() : null);
				if (ecrfLogRepeatsVOMap != null) {
					HashMap<Long, HashMap<Long, Collection>> ecrfLogVOMap = ecrfLogRepeatsVOMap.get(value.getRepeatIndex());
					if (ecrfLogVOMap != null) {
						HashMap<Long, Collection> fieldLogVOMap = ecrfLogVOMap.get(value.getEcrfField().getId());
						return fieldLogVOMap.get(value.getIndex());
					}
				}
			}
		}
		return null;
	}

	public boolean hasNextBlock() {
		return blockIndex < blocks.size();
	}

	@Override
	public void loadFonts(PDDocument doc) throws Exception {
		fontA = PDFUtil.loadFont(Settings.getPDFFontName(EcrfPDFSettingCodes.FONT_A, Bundle.ECRF_PDF, null), doc, DEFAULT_BASE_FONT);
		fontB = PDFUtil.loadFont(Settings.getPDFFontName(EcrfPDFSettingCodes.FONT_B, Bundle.ECRF_PDF, null), doc, DEFAULT_BASE_FONT);
		fontC = PDFUtil.loadFont(Settings.getPDFFontName(EcrfPDFSettingCodes.FONT_C, Bundle.ECRF_PDF, null), doc, DEFAULT_BASE_FONT);
		fontD = PDFUtil.loadFont(Settings.getPDFFontName(EcrfPDFSettingCodes.FONT_D, Bundle.ECRF_PDF, null), doc, DEFAULT_BASE_FONT);
	}

	@Override
	public void loadImages(PDDocument doc) throws Exception {
		int quality = Settings.getInt(EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_QUALITY, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SELECTION_ITEM_IMAGE_QUALITY);
		int dpi = Settings.getInt(EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_DPI, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SELECTION_ITEM_IMAGE_DPI);
		Color bgColor = Settings.getColor(EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_BG_COLOR, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SELECTION_ITEM_IMAGE_BG_COLOR);
		int selectionItemImageWidth = Settings.getInt(EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_WIDTH, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SELECTION_ITEM_IMAGE_WIDTH);
		int selectionItemImageHeight = Settings.getInt(EcrfPDFSettingCodes.SELECTION_ITEM_IMAGE_HEIGHT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SELECTION_ITEM_IMAGE_HEIGHT);
		checkboxCheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.CHECKBOX_CHECKED_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		checkboxCheckedPresetImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.CHECKBOX_CHECKED_PRESET_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		checkboxUncheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.CHECKBOX_UNCHECKED_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		radioOnImage = PDFJpeg.prepareScaledImage(doc, PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.RADIO_ON_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		radioOnPresetImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.RADIO_ON_PRESET_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		radioOffImage = PDFJpeg.prepareScaledImage(doc, PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.RADIO_OFF_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		selectboxCheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.SELECTBOX_CHECKED_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		selectboxCheckedPresetImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.SELECTBOX_CHECKED_PRESET_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		selectboxUncheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.SELECTBOX_UNCHECKED_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		quality = Settings.getInt(EcrfPDFSettingCodes.SIGNATURE_IMAGE_QUALITY, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SIGNATURE_IMAGE_QUALITY);
		dpi = Settings.getInt(EcrfPDFSettingCodes.SIGNATURE_IMAGE_DPI, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SIGNATURE_IMAGE_DPI);
		bgColor = Settings.getColor(EcrfPDFSettingCodes.SIGNATURE_IMAGE_BG_COLOR, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SIGNATURE_IMAGE_BG_COLOR);
		int signatureImageWidth = Settings.getInt(EcrfPDFSettingCodes.SIGNATURE_IMAGE_WIDTH, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SIGNATURE_IMAGE_WIDTH);
		int signatureImageHeight = Settings.getInt(EcrfPDFSettingCodes.SIGNATURE_IMAGE_HEIGHT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SIGNATURE_IMAGE_HEIGHT);
		signatureValidImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.SIGNATURE_VALID_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				signatureImageWidth, signatureImageHeight, quality, dpi, bgColor);
		signatureInvalidImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.SIGNATURE_INVALID_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				signatureImageWidth, signatureImageHeight, quality, dpi, bgColor);
		signatureAvailableImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(EcrfPDFSettingCodes.SIGNATURE_AVAILABLE_IMAGE_FILE_NAME, Bundle.ECRF_PDF, null)),
				signatureImageWidth, signatureImageHeight, quality, dpi, bgColor);
		if (inputFieldImageVOMap != null) {
			if (valueVOMap != null) {
				Iterator<HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> listEntryEcrfVisitValuesIt = valueVOMap.values().iterator();
				while (listEntryEcrfVisitValuesIt.hasNext()) {
					Iterator<HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>> ecrfVisitValuesIt = listEntryEcrfVisitValuesIt.next().values().iterator();
					while (ecrfVisitValuesIt.hasNext()) {
						Iterator<HashMap<Long, Collection<ECRFFieldValueOutVO>>> visitValuesIt = ecrfVisitValuesIt.next().values().iterator();
						while (visitValuesIt.hasNext()) {
							Iterator<Collection<ECRFFieldValueOutVO>> repeatValuesIt = visitValuesIt.next().values().iterator();
							while (repeatValuesIt.hasNext()) {
								Iterator<ECRFFieldValueOutVO> valuesIt = repeatValuesIt.next().iterator();
								while (valuesIt.hasNext()) {
									putSketchImage(valuesIt.next(), doc);
								}
							}
						}
					}
				}
			}
			if (listEntryTagValuesVOMap != null) {
				Iterator<Collection<ProbandListEntryTagValueOutVO>> listEntryValuesIt = listEntryTagValuesVOMap.values().iterator();
				while (listEntryValuesIt.hasNext()) {
					Iterator<ProbandListEntryTagValueOutVO> valuesIt = listEntryValuesIt.next().iterator();
					while (valuesIt.hasNext()) {
						putSketchImage(valuesIt.next(), doc);
					}
				}
			}
		}
	}

	@Override
	public boolean nextBlockFitsOnPage() throws Exception {
		EcrfPDFBlock block = blocks.get(blockIndex);
		if (blockIndex > 0 && BlockType.NEW_ECRF.equals(block.getType())) {
			return false;
		} else {
			float height = 0.0f;
			if (BlockType.NEW_SECTION.equals(block.getType())) {
				if (cursor.getBlockY() > Settings.getFloat(EcrfPDFSettingCodes.SECTION_PAGE_BREAK_LOWER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(),
						EcrfPDFDefaultSettings.SECTION_PAGE_BREAK_LOWER_MARGIN)) {
					height += blocks.get(blockIndex + 1).getHeight(cursor);
					height += getKeepWithHeight(blocks.get(blockIndex + 2));
				} else {
					return false;
				}
			} else if (BlockType.NEW_INDEX.equals(block.getType())) {
				height += getKeepWithHeight(blocks.get(blockIndex + 1));
			} else if (BlockType.END_OF_INDEX.equals(block.getType())) {
				return true;
			} else if (BlockType.END_OF_SECTION.equals(block.getType())) {
				return true;
			}
			height += block.getHeight(cursor);
			return (cursor.getBlockY() - height) > Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(),
					EcrfPDFDefaultSettings.BLOCKS_LOWER_MARGIN);
		}
	}

	private float getSketchImageMaxHeight() {
		return getSketchImageMaxHeight(Settings.getFloatNullable(EcrfPDFSettingCodes.SKETCH_IMAGE_MAX_HEIGHT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_MAX_HEIGHT),
				DEFAULT_PAGE_SIZE, PageOrientation.LANDSCAPE.equals(getPageOrientation()),
				Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.BLOCKS_UPPER_MARGIN),
				Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.BLOCKS_LOWER_MARGIN));
	}

	/**
	 * Fields and their audit trail and status entries can be split across pages.
	 */
	private static boolean isSplittable(EcrfPDFBlock block) {
		return BlockType.INPUT_FIELD.equals(block.getType()) || BlockType.LIST_ENTRY_TAG_VALUE.equals(block.getType())
				|| BlockType.AUDIT_TRAIL_VALUE.equals(block.getType()) || BlockType.FIELD_STATUS_ENTRY.equals(block.getType());
	}

	/**
	 * The height available for a field block on an empty page, below the headers drawPageBreakNewPage repeats.
	 */
	private float getEmptyPageCapacity(EcrfPDFBlock block) throws Exception {
		float pageCapacity = pageHeight - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_UPPER_MARGIN)
				- Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LOWER_MARGIN);
		if (!BlockType.LIST_ENTRY_TAG_VALUE.equals(block.getType())) {
			EcrfPDFBlock[] headers = new EcrfPDFBlock[] { cursor.getEcrfBlock(), cursor.getSectionBlock(), cursor.getIndexBlock() };
			for (int i = 0; i < headers.length; i++) {
				if (headers[i] != null) {
					pageCapacity -= new EcrfPDFBlock(headers[i], true).getHeight(cursor);
				}
			}
		}
		return pageCapacity;
	}

	/**
	 * The height of the field block a section or index heading is kept on the page with: of its first part (one unit)
	 * if it is split across pages, so the heading is not moved to a page of its own.
	 */
	private float getKeepWithHeight(EcrfPDFBlock block) throws Exception {
		float height = block.getHeight(cursor);
		if (isSplittable(block) && block.getPartUnitCount(cursor) - block.getPartFrom() > 1 && height >= getEmptyPageCapacity(block)) {
			return block.getPart(block.getPartFrom(), block.getPartFrom() + 1).getHeight(cursor);
		}
		return height;
	}

	@Override
	public void splitNextBlock() throws Exception {
		final EcrfPDFBlock block = blocks.get(blockIndex);
		if (!isSplittable(block)) {
			return;
		}
		int count = block.getPartUnitCount(cursor);
		if (count - block.getPartFrom() < 2) {
			return;
		}
		float lowerMargin = Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LOWER_MARGIN);
		Integer end = InputFieldPDFBlock.getSplitPartEnd(block.getPartFrom(), count, cursor.getBlockY() - lowerMargin, getEmptyPageCapacity(block),
				(from, to) -> block.getPart(from, to).getHeight(cursor));
		if (end != null) {
			blocks.add(blockIndex, block.getPart(block.getPartFrom(), end));
			block.setPart(end, block.getPartTo());
		}
	}

	@Override
	public void populateBlocks() {
		blocks.clear();
		if (listEntryVOs != null && visitVOs != null && ecrfVOs != null && statusEntryVOMap != null && valueVOMap != null) {
			Iterator<ProbandListEntryOutVO> listEntryIt = listEntryVOs.iterator();
			while (listEntryIt.hasNext()) {
				ProbandListEntryOutVO listEntryVO = listEntryIt.next();
				Iterator<ECRFOutVO> ecrfIt = ecrfVOs.iterator();
				while (ecrfIt.hasNext()) {
					ECRFOutVO ecrfVO = ecrfIt.next();
					Iterator<VisitOutVO> visitIt = visitVOs.iterator();
					while (visitIt.hasNext()) {
						VisitOutVO visitVO = visitIt.next();
						Iterator<Long> repeatIndexIt = getEcrfRepeatIndexes(listEntryVO == null ? null : listEntryVO.getId(), ecrfVO != null ? ecrfVO.getId() : null,
								visitVO != null ? visitVO.getId() : null).iterator();
						while (repeatIndexIt.hasNext()) {
							Long repeatIndex = repeatIndexIt.next();
							ECRFStatusEntryVO statusEntryVO = getEcrfStatusEntry(listEntryVO == null ? null : listEntryVO.getId(), ecrfVO != null ? ecrfVO.getId() : null,
									visitVO != null ? visitVO.getId() : null, repeatIndex);
							SignatureVO signatureVO = ((signatureVOMap != null && statusEntryVO != null) ? signatureVOMap.get(statusEntryVO.getId()) : null);
							blocks.add(new EcrfPDFBlock(listEntryVO, ecrfVO, visitVO, repeatIndex, statusEntryVO, signatureVO, now, blank));
							if (listEntryTagValuesVOMap != null) {
								Collection<ProbandListEntryTagValueOutVO> tagValueVOs = listEntryTagValuesVOMap.get(listEntryVO == null ? null : listEntryVO.getId());
								if (tagValueVOs != null) {
									Iterator<ProbandListEntryTagValueOutVO> tagValueVOsIt = tagValueVOs.iterator();
									while (tagValueVOsIt.hasNext()) {
										ProbandListEntryTagValueOutVO tagValueVO = tagValueVOsIt.next();
										blocks.add(new EcrfPDFBlock(tagValueVO, getSketchImage(tagValueVO), getIllustrationImage(tagValueVO.getTag().getField()), blank, tagValueVOsIt.hasNext()));
									}
								}
							}
							Collection<ECRFFieldValueOutVO> valueVOs = getEcrfValues(listEntryVO == null ? null : listEntryVO.getId(), ecrfVO != null ? ecrfVO.getId() : null,
									visitVO != null ? visitVO.getId() : null, repeatIndex);
							if (valueVOs != null && valueVOs.size() > 0) {
								boolean first = true;
								String previousSection = null;
								Long previousIndex = null;
								Iterator<ECRFFieldValueOutVO> valueIt = valueVOs.iterator();
								while (valueIt.hasNext()) {
									ECRFFieldValueOutVO valueVO = valueIt.next();
									String section = valueVO.getEcrfField().getSection();
									Long index = valueVO.getIndex();
									if (first) {
										// first section
										blocks.add(new EcrfPDFBlock(section));
										blocks.add(new EcrfPDFBlock(section, index));
										first = false;
									} else {
										if (previousSection == null ? section == null : previousSection.equals(section)) {
											if (previousIndex == null ? index == null : previousIndex.equals(index)) {
												// same section, same index
											} else {
												// same section, new index
												blocks.add(new EcrfPDFBlock(BlockType.END_OF_INDEX, false));
												blocks.add(new EcrfPDFBlock(section, index));
											}
										} else {
											// new section
											blocks.add(new EcrfPDFBlock(BlockType.END_OF_INDEX, false));
											blocks.add(new EcrfPDFBlock(BlockType.END_OF_SECTION, false));
											blocks.add(new EcrfPDFBlock(section));
											blocks.add(new EcrfPDFBlock(section, index));
										}
									}
									Collection valueLog = getValueLog(valueVO);
									boolean hasLog = (valueLog != null && valueLog.size() > 0);
									blocks.add(new EcrfPDFBlock(valueVO, getSketchImage(valueVO), getIllustrationImage(valueVO.getEcrfField().getField()), blank, hasLog));
									if (valueLog != null && valueLog.size() > 0) {
										Iterator valueLogIt = valueLog.iterator();
										while (valueLogIt.hasNext()) {
											blocks.add(new EcrfPDFBlock(valueLogIt.next(), valueLogIt.hasNext()));
										}
									}
									previousSection = section;
									previousIndex = index;
								}
								blocks.add(new EcrfPDFBlock(BlockType.END_OF_INDEX, false));
								blocks.add(new EcrfPDFBlock(BlockType.END_OF_SECTION, false));
							}
						}
					}
				}
			}
		}
	}

	protected boolean putFileImage(InputFieldOutVO field, Long valueId, FileOutVO fileValue, PDDocument doc) throws Exception {
		if (!blank && fileValue != null && fileValueImageData != null && fileValueImageData.contains(fileValue.getId())
				&& Settings.getBoolean(EcrfPDFSettingCodes.RENDER_FILE_IMAGES, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.RENDER_FILE_IMAGES)) {
			HashMap<Long, PDFJpeg> fileImages;
			if (inputFieldSketchImages.containsKey(field.getId())) {
				fileImages = inputFieldSketchImages.get(field.getId());
			} else {
				fileImages = new HashMap<Long, PDFJpeg>();
				inputFieldSketchImages.put(field.getId(), fileImages);
			}
			if (!fileImages.containsKey(valueId)) {
				int quality = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
				int dpi = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_DPI);
				Color bgColor = Settings.getColor(EcrfPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
				// keep a margin to the field frame:
				PDFJpeg fileImage = PDFJpeg.prepareFileImage(doc, fileValueImageData.get(fileValue.getId()),
						cursor.getBlockIndentedWidth(false) - 2.0f * Settings.getFloat(EcrfPDFSettingCodes.X_FRAME_INDENT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.X_FRAME_INDENT),
						Settings.getFloat(EcrfPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.FILE_IMAGE_MAX_HEIGHT), quality, dpi, bgColor);
				if (fileImage != null) {
					fileImages.put(valueId, fileImage);
					return true;
				}
			}
		}
		return false;
	}

	// the image of a field type other than sketch (prepared once per field, also for blank forms):
	protected void putIllustrationImage(InputFieldOutVO field, PDDocument doc) throws Exception {
		if (InputFieldType.SKETCH.equals(field.getFieldType().getType()) || inputFieldIllustrationImages.containsKey(field.getId())) {
			return;
		}
		InputFieldImageVO inputFieldImage = inputFieldImageVOMap.get(field.getId());
		PDFJpeg illustration = null;
		if (inputFieldImage != null && inputFieldImage.getHasImage()) {
			int quality = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
			int dpi = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_DPI);
			Color bgColor = Settings.getColor(EcrfPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
			// keep a margin to the field frame:
			illustration = PDFJpeg.prepareFileImage(doc, inputFieldImage.getDatas(),
					cursor.getBlockIndentedWidth(false) - 2.0f * Settings.getFloat(EcrfPDFSettingCodes.X_FRAME_INDENT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.X_FRAME_INDENT),
					Settings.getFloat(EcrfPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.FILE_IMAGE_MAX_HEIGHT), quality, dpi, bgColor);
		}
		inputFieldIllustrationImages.put(field.getId(), illustration);
	}

	protected PDFJpeg getIllustrationImage(InputFieldOutVO field) {
		return inputFieldIllustrationImages.get(field.getId());
	}

	protected boolean putSketchImage(ECRFFieldValueOutVO value, PDDocument doc) throws Exception {
		InputFieldOutVO field = value.getEcrfField().getField();
		putIllustrationImage(field, doc);
		if (InputFieldType.FILE.equals(field.getFieldType().getType())) {
			return putFileImage(field, value.getId(), value.getFileValue(), doc);
		}
		if (!InputFieldType.SKETCH.equals(field.getFieldType().getType())) {
			// the image of another field type is an illustration (putIllustrationImage)
			return false;
		}
		if (!Settings.getBoolean(EcrfPDFSettingCodes.RENDER_SKETCH_IMAGES, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.RENDER_SKETCH_IMAGES)) {
			return false;
		}
		InputFieldImageVO inputFieldImage = inputFieldImageVOMap.get(field.getId());
		if (inputFieldImage != null) {
			HashMap<Long, PDFJpeg> sketchImages;
			if (inputFieldSketchImages.containsKey(field.getId())) {
				sketchImages = inputFieldSketchImages.get(field.getId());
			} else {
				sketchImages = new HashMap<Long, PDFJpeg>();
				inputFieldSketchImages.put(field.getId(), sketchImages);
			}
			if (!sketchImages.containsKey(value.getId())) {
				int quality = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
				int dpi = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_DPI);
				Color bgColor = Settings.getColor(EcrfPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
				sketchImages.put(value.getId(),
						PDFJpeg.prepareSketchImage(
								doc,
								field,
								inputFieldImage,
								value.getInkValues(),
								Settings.getBoolean(EcrfPDFSettingCodes.SHOW_SKETCH_REGIONS, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SHOW_SKETCH_REGIONS),
								!blank,
								cursor.getBlockIndentedWidth(false),
								getSketchImageMaxHeight(),
								quality, dpi, bgColor));
				return true;
			}
		}
		return false;
	}

	protected boolean putSketchImage(ProbandListEntryTagValueOutVO value, PDDocument doc) throws Exception {
		InputFieldOutVO field = value.getTag().getField();
		putIllustrationImage(field, doc);
		if (InputFieldType.FILE.equals(field.getFieldType().getType())) {
			return putFileImage(field, value.getId(), value.getFileValue(), doc);
		}
		if (!InputFieldType.SKETCH.equals(field.getFieldType().getType())) {
			// the image of another field type is an illustration (putIllustrationImage)
			return false;
		}
		if (!Settings.getBoolean(EcrfPDFSettingCodes.RENDER_SKETCH_IMAGES, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.RENDER_SKETCH_IMAGES)) {
			return false;
		}
		InputFieldImageVO inputFieldImage = inputFieldImageVOMap.get(field.getId());
		if (inputFieldImage != null) {
			HashMap<Long, PDFJpeg> sketchImages;
			if (inputFieldSketchImages.containsKey(field.getId())) {
				sketchImages = inputFieldSketchImages.get(field.getId());
			} else {
				sketchImages = new HashMap<Long, PDFJpeg>();
				inputFieldSketchImages.put(field.getId(), sketchImages);
			}
			if (!sketchImages.containsKey(value.getId())) {
				int quality = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
				int dpi = Settings.getInt(EcrfPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_DPI);
				Color bgColor = Settings.getColor(EcrfPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
				sketchImages.put(value.getId(),
						PDFJpeg.prepareSketchImage(
								doc,
								field,
								inputFieldImage,
								value.getInkValues(),
								Settings.getBoolean(EcrfPDFSettingCodes.SHOW_SKETCH_REGIONS, Bundle.ECRF_PDF, EcrfPDFDefaultSettings.SHOW_SKETCH_REGIONS),
								!blank,
								cursor.getBlockIndentedWidth(false),
								getSketchImageMaxHeight(),
								quality, dpi, bgColor));
				return true;
			}
		}
		return false;
	}

	@Override
	public void reset() {
		super.reset();
		blockIndex = 0;
		pageWidth = DEFAULT_PAGE_SIZE.getWidth();
		pageHeight = DEFAULT_PAGE_SIZE.getHeight();
		cursor.setBlockY(pageHeight - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_UPPER_MARGIN));
		cursor.setBlockX(Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.setBlockWidth(pageWidth - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_RIGHT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_RIGHT_MARGIN)
				- Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.clearBlocks();
		cursor.setListEntry(null);
		fontA = null;
		fontB = null;
		fontC = null;
		fontD = null;
		checkboxCheckedImage = null;
		checkboxCheckedPresetImage = null;
		checkboxUncheckedImage = null;
		radioOnImage = null;
		radioOnPresetImage = null;
		radioOffImage = null;
		selectboxCheckedImage = null;
		selectboxCheckedPresetImage = null;
		selectboxUncheckedImage = null;
		signatureValidImage = null;
		signatureInvalidImage = null;
		signatureAvailableImage = null;
		inputFieldSketchImages.clear();
		inputFieldIllustrationImages.clear();
		updateECRFPDFVO();
	}

	@Override
	public boolean save(ByteArrayOutputStream pdfStream) throws Exception {
		byte[] documentData = pdfStream.toByteArray();
		pdfVO.setMd5(CommonUtil.getHex(MessageDigest.getInstance("MD5").digest(documentData)));
		pdfVO.setSize(documentData.length);
		pdfVO.setDocumentDatas(documentData);
		return true;
	}

	public void setBlank(boolean blank) {
		this.blank = blank;
	}

	public void setVisitVOs(TreeSet<VisitOutVO> visitVOs) {
		this.visitVOs = visitVOs;
	}

	public void setEcrfVOs(TreeSet<ECRFOutVO> ecrfVOs) {
		this.ecrfVOs = ecrfVOs;
	}

	public void setInputFieldImageVOMap(HashMap<Long, InputFieldImageVO> inputFieldImageVOMap) {
		this.inputFieldImageVOMap = inputFieldImageVOMap;
	}

	public void setFileValueImageData(FileValueImageDataProvider fileValueImageData) {
		this.fileValueImageData = fileValueImageData;
	}

	public void setListEntryTagValuesVOMap(HashMap<Long, Collection<ProbandListEntryTagValueOutVO>> listEntryTagValuesVOMap) {
		this.listEntryTagValuesVOMap = listEntryTagValuesVOMap;
	}

	public void setListEntryVOs(Collection<ProbandListEntryOutVO> listEntryVOs) {
		this.listEntryVOs = listEntryVOs;
	}

	public void setLogVOMap(HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection>>>>> logVOMap) {
		this.logVOMap = logVOMap;
	}

	@Override
	public void setPageHeight(float pageHeight) {
		this.pageHeight = pageHeight;
		cursor.setBlockY(pageHeight - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_UPPER_MARGIN));
		cursor.setSectionY(cursor.getBlockY());
		cursor.setIndexY(cursor.getBlockY());
	}

	@Override
	public void setPageWidth(float pageWidth) {
		this.pageWidth = pageWidth;
		cursor.setBlockWidth(pageWidth - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_RIGHT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_RIGHT_MARGIN)
				- Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
	}

	public void setSignatureVOMap(HashMap<Long, SignatureVO> signatureVOMap) {
		this.signatureVOMap = signatureVOMap;
	}

	public void setStatusEntryVOMap(HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, ECRFStatusEntryVO>>>> statusEntryVOMap) {
		this.statusEntryVOMap = statusEntryVOMap;
	}

	public void setValueVOMap(HashMap<Long, HashMap<Long, HashMap<Long, HashMap<Long, Collection<ECRFFieldValueOutVO>>>>> valueVOMap) {
		this.valueVOMap = valueVOMap;
	}

	@Override
	public void startNewPage() {
		super.startNewPage(!hasNextBlock() || BlockType.NEW_ECRF.equals(blocks.get(blockIndex).getType()));
		cursor.setBlockY(pageHeight - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_UPPER_MARGIN));
		cursor.setBlockX(Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.setBlockWidth(pageWidth - Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_RIGHT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_RIGHT_MARGIN)
				- Settings.getFloat(EcrfPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.ECRF_PDF, getDepartmentId(), EcrfPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.setSectionY(cursor.getBlockY());
		cursor.setIndexY(cursor.getBlockY());
	}

	@Override
	public void updateCursor() {
		EcrfPDFBlock block = blocks.get(blockIndex);
		if (BlockType.NEW_ECRF.equals(block.getType())) {
			cursor.setListEntry(block.getListEntry());
		}
		setDepartmentId(getDepartmentId(cursor.getListEntry() != null ? cursor.getListEntry().getTrial() : null));
	}

	protected void updateECRFPDFVO() {
		pdfVO.setContentTimestamp(now);
		pdfVO.setContentType(CoreUtil.getPDFMimeType());
		pdfVO.getStatusEntries().clear();
		if (listEntryVOs != null && ecrfVOs != null && visitVOs != null && statusEntryVOMap != null) {
			Iterator<ProbandListEntryOutVO> listEntryIt = listEntryVOs.iterator();
			while (listEntryIt.hasNext()) {
				ProbandListEntryOutVO listEntryVO = listEntryIt.next();
				Iterator<ECRFOutVO> ecrfIt = ecrfVOs.iterator();
				while (ecrfIt.hasNext()) {
					ECRFOutVO ecrfVO = ecrfIt.next();
					Iterator<VisitOutVO> visitIt = visitVOs.iterator();
					while (visitIt.hasNext()) {
						VisitOutVO visitVO = visitIt.next();
						Iterator<Long> repeatIndexIt = getEcrfRepeatIndexes(listEntryVO == null ? null : listEntryVO.getId(), ecrfVO != null ? ecrfVO.getId() : null,
								visitVO != null ? visitVO.getId() : null).iterator();
						while (repeatIndexIt.hasNext()) {
							Long repeatIndex = repeatIndexIt.next();
							ECRFStatusEntryVO statusEntryVO = getEcrfStatusEntry(listEntryVO == null ? null : listEntryVO.getId(), ecrfVO != null ? ecrfVO.getId() : null,
									visitVO != null ? visitVO.getId() : null, repeatIndex);
							if (statusEntryVO == null) {
								statusEntryVO = new ECRFStatusEntryVO();
								statusEntryVO.setEcrf(ecrfVO);
								statusEntryVO.setListEntry(listEntryVO);
								statusEntryVO.setVisit(visitVO);
								statusEntryVO.setRepeatIndex(repeatIndex);
								//no status
								pdfVO.getStatusEntries().add(statusEntryVO);
							} else {
								pdfVO.getStatusEntries().add(statusEntryVO);
							}
						}
					}
				}
			}
		}
		StringBuilder fileName = new StringBuilder(ECRF_PDF_FILENAME_PREFIX);
		if (listEntryVOs != null && listEntryVOs.size() == 1) {
			ProbandListEntryOutVO listEntryVO = listEntryVOs.iterator().next();
			fileName.append(listEntryVO.getId());
			fileName.append("_");
			if (ecrfVOs != null && ecrfVOs.size() == 1) {
				fileName.append(ecrfVOs.iterator().next().getId());
				fileName.append("_");
				if (visitVOs != null && visitVOs.size() == 1) {
					VisitOutVO visitVO = visitVOs.iterator().next();
					if (visitVO != null) {
						fileName.append(visitVO.getId());
						fileName.append("_");
					}
				}
				// a single form of a repeatable eCRF: its repeat index
				if (!blank && pdfVO.getStatusEntries().size() == 1) {
					Long repeatIndex = pdfVO.getStatusEntries().iterator().next().getRepeatIndex();
					if (repeatIndex != null) {
						fileName.append("r");
						fileName.append(repeatIndex);
						fileName.append("_");
					}
				}
			}
			if (blank) {
				fileName.append("blank");
				fileName.append("_");
			}
		}
		fileName.append(CommonUtil.formatDate(now, CommonUtil.DIGITS_ONLY_DATETIME_PATTERN));
		fileName.append(".");
		fileName.append(CoreUtil.PDF_FILENAME_EXTENSION);
		pdfVO.setFileName(fileName.toString());
	}
}
