package org.phoenixctms.ctsms.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.phoenixctms.ctsms.enumeration.Color;
import org.phoenixctms.ctsms.enumeration.InputFieldType;
import org.phoenixctms.ctsms.pdf.InquiriesPDFBlock.BlockType;
import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.util.CoreUtil;
import org.phoenixctms.ctsms.util.L10nUtil;
import org.phoenixctms.ctsms.util.L10nUtil.Locales;
import org.phoenixctms.ctsms.util.Settings;
import org.phoenixctms.ctsms.util.Settings.Bundle;
import org.phoenixctms.ctsms.vo.FileOutVO;
import org.phoenixctms.ctsms.vo.InputFieldImageVO;
import org.phoenixctms.ctsms.vo.InputFieldOutVO;
import org.phoenixctms.ctsms.vo.InquiriesPDFVO;
import org.phoenixctms.ctsms.vo.InquiryValueOutVO;
import org.phoenixctms.ctsms.vo.ProbandListEntryOutVO;
import org.phoenixctms.ctsms.vo.VisitOutVO;
import org.phoenixctms.ctsms.vo.ProbandOutVO;
import org.phoenixctms.ctsms.vo.TrialOutVO;

public class InquiriesPDFPainter extends PDFPainterBase implements PDFOutput {

	protected int blockIndex;
	protected ArrayList<InquiriesPDFBlock> blocks;
	protected InquiriesPDFBlockCursor cursor;
	protected HashMap<Long, HashMap<Long, PDFJpeg>> inputFieldSketchImages;
	protected HashMap<Long, PDFJpeg> inputFieldIllustrationImages;
	protected HashMap<Long, HashMap<Long, HashMap<Long, PDFJpeg>>> qrCodeImages; // by proband, trial and visit (null: inquiries without visit)
	protected InquiriesPDFVO pdfVO;
	protected Collection<ProbandOutVO> probandVOs;
	protected HashMap<Long, Collection<TrialOutVO>> trialVOMap;
	protected Collection<ProbandListEntryOutVO> listEntryVOs;
	protected HashMap<Long, HashMap<Long, Collection<InquiryValueOutVO>>> valueVOMap;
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
	protected final static PDRectangle DEFAULT_PAGE_SIZE = PDRectangle.A4;
	protected static final String INQUIRIES_PDF_FILENAME_PREFIX = "inquiries_";

	public InquiriesPDFPainter() {
		super();
		blocks = new ArrayList<InquiriesPDFBlock>();
		inputFieldSketchImages = new HashMap<Long, HashMap<Long, PDFJpeg>>();
		inputFieldIllustrationImages = new HashMap<Long, PDFJpeg>();
		qrCodeImages = new HashMap<Long, HashMap<Long, HashMap<Long, PDFJpeg>>>();
		pdfVO = new InquiriesPDFVO();
		cursor = new InquiriesPDFBlockCursor(this);
		setDrawPageNumbers(Settings.getBoolean(InquiriesPDFSettingCodes.SHOW_PAGE_NUMBERS, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SHOW_PAGE_NUMBERS));
	}

	protected void drawBlock(PDPageContentStream contentStream, InquiriesPDFBlock block) throws Exception {
		if (BlockType.NEW_PROBAND_TRIAL.equals(block.getType())) {
			cursor.setCategoryY(cursor.getBlockY());
		} else if (BlockType.NEW_CATEGORY.equals(block.getType())) {
			cursor.setCategoryY(cursor.getBlockY());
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
		if (cursor.getProbandTrialBlock() != null) {
			(new InquiriesPDFBlock(cursor.getProbandTrialBlock(), BlockType.PAGE_TITLE, true)).renderBlock(contentStream, cursor);
		}
	}

	@Override
	public void drawPageBreakNewPage(PDPageContentStream contentStream) throws Exception {
		InquiriesPDFBlock block = blocks.get(blockIndex);
		if (BlockType.INPUT_FIELD.equals(block.getType())
				|| BlockType.NEW_CATEGORY.equals(block.getType())) {
			drawBlock(contentStream, new InquiriesPDFBlock(cursor.getProbandTrialBlock(), true));
		}
		if (BlockType.INPUT_FIELD.equals(block.getType())) {
			drawBlock(contentStream, new InquiriesPDFBlock(cursor.getCategoryBlock(), true));
		}
	}

	@Override
	public void drawPageBreakOldPage(PDPageContentStream contentStream) throws Exception {
		InquiriesPDFBlock block = blocks.get(blockIndex - 1);
		if (BlockType.INPUT_FIELD.equals(block.getType())) {
			drawBlock(contentStream, new InquiriesPDFBlock(BlockType.END_OF_CATEGORY, true));
		}
	}

	@Override
	protected void drawPageNumber(PDFImprinter writer, PDPage page, int pageNumber, int totalPages) throws IOException {
		PDPageContentStream contentStream = writer.openContentStream(page);
		PDFUtil.renderTextLine(
				contentStream,
				fontA,
				PDFUtil.FontSize.TINY,
				Settings.getColor(InquiriesPDFSettingCodes.TEXT_COLOR, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.TEXT_COLOR),
				L10nUtil.getInquiriesPDFLabel(Locales.INQUIRIES_PDF, getDepartmentId(), EcrfPDFLabelCodes.PAGE_NUMBER, "", pageNumber, totalPages),
				Settings.getFloat(InquiriesPDFSettingCodes.PAGE_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.PAGE_LEFT_MARGIN)
						+ (pageWidth - Settings.getFloat(InquiriesPDFSettingCodes.PAGE_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.PAGE_LEFT_MARGIN) - Settings
								.getFloat(
										InquiriesPDFSettingCodes.PAGE_RIGHT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.PAGE_RIGHT_MARGIN))
								/ 2.0f,
				Settings.getFloat(InquiriesPDFSettingCodes.PAGE_LOWER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.PAGE_LOWER_MARGIN),
				PDFUtil.Alignment.BOTTOM_CENTER);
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
		if (Settings.getBoolean(InquiriesPDFSettingCodes.LANDSCAPE, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.LANDSCAPE)) {
			return PageOrientation.LANDSCAPE;
		} else {
			return PageOrientation.PORTRAIT;
		}
	}

	public InquiriesPDFVO getPdfVO() {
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

	protected PDFJpeg getSketchImage(InquiryValueOutVO value) {
		InputFieldOutVO field = value.getInquiry().getField();
		HashMap<Long, PDFJpeg> sketchImages = inputFieldSketchImages.get(field.getId());
		if (sketchImages != null) {
			return sketchImages.get(value.getId());
		}
		return null;
	}

	@Override
	public PDFTemplate getTemplate() throws Exception {
		return Settings.getPDFTemplate(InquiriesPDFSettingCodes.TEMPLATE_FILE_NAME, Bundle.INQUIRIES_PDF, getDepartmentId(), null);
	}

	@Override
	public boolean hasNextBlock() {
		return blockIndex < blocks.size();
	}

	@Override
	public void loadFonts(PDDocument doc) throws Exception {
		fontA = PDFUtil.loadFont(Settings.getPDFFontName(InquiriesPDFSettingCodes.FONT_A, Bundle.INQUIRIES_PDF, null), doc, DEFAULT_BASE_FONT);
		fontB = PDFUtil.loadFont(Settings.getPDFFontName(InquiriesPDFSettingCodes.FONT_B, Bundle.INQUIRIES_PDF, null), doc, DEFAULT_BASE_FONT);
		fontC = PDFUtil.loadFont(Settings.getPDFFontName(InquiriesPDFSettingCodes.FONT_C, Bundle.INQUIRIES_PDF, null), doc, DEFAULT_BASE_FONT);
		fontD = PDFUtil.loadFont(Settings.getPDFFontName(InquiriesPDFSettingCodes.FONT_D, Bundle.INQUIRIES_PDF, null), doc, DEFAULT_BASE_FONT);
	}

	@Override
	public void loadImages(PDDocument doc) throws Exception {
		int quality = Settings.getInt(InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_QUALITY, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SELECTION_ITEM_IMAGE_QUALITY);
		int dpi = Settings.getInt(InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_DPI, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SELECTION_ITEM_IMAGE_DPI);
		Color bgColor = Settings.getColor(InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_BG_COLOR, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SELECTION_ITEM_IMAGE_BG_COLOR);
		int selectionItemImageWidth = Settings.getInt(InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_WIDTH, Bundle.INQUIRIES_PDF,
				InquiriesPDFDefaultSettings.SELECTION_ITEM_IMAGE_WIDTH);
		int selectionItemImageHeight = Settings.getInt(InquiriesPDFSettingCodes.SELECTION_ITEM_IMAGE_HEIGHT, Bundle.INQUIRIES_PDF,
				InquiriesPDFDefaultSettings.SELECTION_ITEM_IMAGE_HEIGHT);
		checkboxCheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.CHECKBOX_CHECKED_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		checkboxCheckedPresetImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.CHECKBOX_CHECKED_PRESET_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		checkboxUncheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.CHECKBOX_UNCHECKED_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		radioOnImage = PDFJpeg.prepareScaledImage(doc, PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.RADIO_ON_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		radioOnPresetImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.RADIO_ON_PRESET_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		radioOffImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.RADIO_OFF_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		selectboxCheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.SELECTBOX_CHECKED_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		selectboxCheckedPresetImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.SELECTBOX_CHECKED_PRESET_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		selectboxUncheckedImage = PDFJpeg.prepareScaledImage(doc,
				PDFUtil.loadImage(Settings.getImageFilename(InquiriesPDFSettingCodes.SELECTBOX_UNCHECKED_IMAGE_FILE_NAME, Bundle.INQUIRIES_PDF, null)),
				selectionItemImageWidth, selectionItemImageHeight, quality, dpi, bgColor);
		if (valueVOMap != null && inputFieldImageVOMap != null) {
			Iterator<HashMap<Long, Collection<InquiryValueOutVO>>> probandMapIt = valueVOMap.values().iterator();
			while (probandMapIt.hasNext()) {
				Iterator<Collection<InquiryValueOutVO>> trialMapIt = probandMapIt.next().values().iterator();
				while (trialMapIt.hasNext()) {
					Iterator<InquiryValueOutVO> valuesIt = trialMapIt.next().iterator();
					while (valuesIt.hasNext()) {
						putSketchImage(valuesIt.next(), doc);
					}
				}
			}
		}
		if (listEntryVOs != null
				&& Settings.getBoolean(InquiriesPDFSettingCodes.SHOW_QRCODE, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SHOW_QRCODE)) {
			Iterator<ProbandListEntryOutVO> listEntryIt = listEntryVOs.iterator();
			while (listEntryIt.hasNext()) {
				putQRCodeImage(listEntryIt.next(), doc);
			}
		}
	}

	@Override
	public boolean nextBlockFitsOnPage() throws Exception {
		InquiriesPDFBlock block = blocks.get(blockIndex);
		if (blockIndex > 0 && BlockType.NEW_PROBAND_TRIAL.equals(block.getType())) {
			return false;
		} else {
			float height = block.getHeight(cursor);
			if (BlockType.NEW_CATEGORY.equals(block.getType())) {
				height += getKeepWithHeight(blocks.get(blockIndex + 1));
			} else if (BlockType.END_OF_CATEGORY.equals(block.getType())) {
				return true;
			}
			return (cursor.getBlockY() - height) > Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(),
					InquiriesPDFDefaultSettings.BLOCKS_LOWER_MARGIN);
		}
	}

	private float getSketchImageMaxHeight() {
		return getSketchImageMaxHeight(Settings.getFloatNullable(InquiriesPDFSettingCodes.SKETCH_IMAGE_MAX_HEIGHT, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_MAX_HEIGHT),
				DEFAULT_PAGE_SIZE, PageOrientation.LANDSCAPE.equals(getPageOrientation()),
				Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.BLOCKS_UPPER_MARGIN),
				Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.BLOCKS_LOWER_MARGIN));
	}

	/**
	 * The height available for a field block on an empty page, below the headers drawPageBreakNewPage repeats.
	 */
	private float getEmptyPageCapacity() throws Exception {
		float pageCapacity = pageHeight - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_UPPER_MARGIN)
				- Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LOWER_MARGIN);
		InquiriesPDFBlock[] headers = new InquiriesPDFBlock[] { cursor.getProbandTrialBlock(), cursor.getCategoryBlock() };
		for (int i = 0; i < headers.length; i++) {
			if (headers[i] != null) {
				pageCapacity -= new InquiriesPDFBlock(headers[i], true).getHeight(cursor);
			}
		}
		return pageCapacity;
	}

	/**
	 * The height of the field block a category heading is kept on the page with: of its first part (one unit) if it
	 * is split across pages, so the heading is not moved to a page of its own.
	 */
	private float getKeepWithHeight(InquiriesPDFBlock block) throws Exception {
		float height = block.getHeight(cursor);
		if (BlockType.INPUT_FIELD.equals(block.getType()) && block.getPartUnitCount(cursor) - block.getPartFrom() > 1 && height >= getEmptyPageCapacity()) {
			return block.getPart(block.getPartFrom(), block.getPartFrom() + 1).getHeight(cursor);
		}
		return height;
	}

	@Override
	public void splitNextBlock() throws Exception {
		final InquiriesPDFBlock block = blocks.get(blockIndex);
		if (!BlockType.INPUT_FIELD.equals(block.getType())) {
			return;
		}
		int count = block.getPartUnitCount(cursor);
		if (count - block.getPartFrom() < 2) {
			return;
		}
		float lowerMargin = Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LOWER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LOWER_MARGIN);
		Integer end = InputFieldPDFBlock.getSplitPartEnd(block.getPartFrom(), count, cursor.getBlockY() - lowerMargin, getEmptyPageCapacity(),
				(from, to) -> block.getPart(from, to).getHeight(cursor));
		if (end != null) {
			blocks.add(blockIndex, block.getPart(block.getPartFrom(), end));
			block.setPart(end, block.getPartTo());
		}
	}

	@Override
	public void populateBlocks() {
		blocks.clear();
		if (probandVOs != null && trialVOMap != null && valueVOMap != null) {
			Iterator<ProbandOutVO> probandIt = probandVOs.iterator();
			while (probandIt.hasNext()) {
				ProbandOutVO probandVO = probandIt.next();
				Collection<TrialOutVO> trialVOs = trialVOMap.get(probandVO == null ? null : probandVO.getId());
				if (trialVOs != null) {
					Iterator<TrialOutVO> trialIt = trialVOs.iterator();
					while (trialIt.hasNext()) {
						TrialOutVO trialVO = trialIt.next();
						HashMap<Long, Collection<InquiryValueOutVO>> inquiryValueVOMap = valueVOMap.get(probandVO == null ? null : probandVO.getId());
						Collection<InquiryValueOutVO> valueVOs = inquiryValueVOMap != null ? inquiryValueVOMap.get(trialVO.getId()) : null;
						if (valueVOs == null || valueVOs.size() == 0) {
							blocks.add(new InquiriesPDFBlock(probandVO, trialVO, null, getQRCodeImage(probandVO, trialVO, null), now, blank));
						} else {
							// the values come view by view (without visit, then visit by visit), each view starts
							// a new page with its own head and QR code:
							boolean first = true;
							Long previousVisitId = null;
							String previousCategory = null;
							Iterator<InquiryValueOutVO> valueIt = valueVOs.iterator();
							while (valueIt.hasNext()) {
								InquiryValueOutVO valueVO = valueIt.next();
								VisitOutVO visitVO = valueVO.getVisit();
								Long visitId = visitVO != null ? visitVO.getId() : null;
								String category = valueVO.getInquiry().getCategory();
								if (first || !(previousVisitId == null ? visitId == null : previousVisitId.equals(visitId))) {
									if (!first) {
										blocks.add(new InquiriesPDFBlock(BlockType.END_OF_CATEGORY, false));
									}
									blocks.add(new InquiriesPDFBlock(probandVO, trialVO, visitVO, getQRCodeImage(probandVO, trialVO, visitId), now, blank));
									blocks.add(new InquiriesPDFBlock(category));
									first = false;
								} else {
									if (previousCategory == null ? category == null : previousCategory.equals(category)) {
									} else {
										blocks.add(new InquiriesPDFBlock(BlockType.END_OF_CATEGORY, false));
										blocks.add(new InquiriesPDFBlock(category));
									}
								}
								blocks.add(new InquiriesPDFBlock(valueVO, getSketchImage(valueVO), getIllustrationImage(valueVO.getInquiry().getField()), blank));
								previousCategory = category;
								previousVisitId = visitId;
							}
							blocks.add(new InquiriesPDFBlock(BlockType.END_OF_CATEGORY, false));
						}
					}
				}
			}
		}
	}

	protected boolean putFileImage(InputFieldOutVO field, Long valueId, FileOutVO fileValue, PDDocument doc) throws Exception {
		if (!blank && fileValue != null && fileValueImageData != null && fileValueImageData.contains(fileValue.getId())
				&& Settings.getBoolean(InquiriesPDFSettingCodes.RENDER_FILE_IMAGES, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.RENDER_FILE_IMAGES)) {
			HashMap<Long, PDFJpeg> fileImages;
			if (inputFieldSketchImages.containsKey(field.getId())) {
				fileImages = inputFieldSketchImages.get(field.getId());
			} else {
				fileImages = new HashMap<Long, PDFJpeg>();
				inputFieldSketchImages.put(field.getId(), fileImages);
			}
			if (!fileImages.containsKey(valueId)) {
				int quality = Settings.getInt(InquiriesPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
				int dpi = Settings.getInt(InquiriesPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_DPI);
				Color bgColor = Settings.getColor(InquiriesPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
				// keep a margin to the field frame:
				PDFJpeg fileImage = PDFJpeg.prepareFileImage(doc, fileValueImageData.get(fileValue.getId()),
						cursor.getBlockIndentedWidth(false) - 2.0f * Settings.getFloat(InquiriesPDFSettingCodes.X_FRAME_INDENT, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.X_FRAME_INDENT),
						Settings.getFloat(InquiriesPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.FILE_IMAGE_MAX_HEIGHT), quality, dpi, bgColor);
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
			int quality = Settings.getInt(InquiriesPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
			int dpi = Settings.getInt(InquiriesPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_DPI);
			Color bgColor = Settings.getColor(InquiriesPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
			// keep a margin to the field frame:
			illustration = PDFJpeg.prepareFileImage(doc, inputFieldImage.getDatas(),
					cursor.getBlockIndentedWidth(false) - 2.0f * Settings.getFloat(InquiriesPDFSettingCodes.X_FRAME_INDENT, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.X_FRAME_INDENT),
					Settings.getFloat(InquiriesPDFSettingCodes.FILE_IMAGE_MAX_HEIGHT, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.FILE_IMAGE_MAX_HEIGHT), quality, dpi, bgColor);
		}
		inputFieldIllustrationImages.put(field.getId(), illustration);
	}

	protected PDFJpeg getIllustrationImage(InputFieldOutVO field) {
		return inputFieldIllustrationImages.get(field.getId());
	}

	protected boolean putSketchImage(InquiryValueOutVO value, PDDocument doc) throws Exception {
		InputFieldOutVO field = value.getInquiry().getField();
		putIllustrationImage(field, doc);
		if (InputFieldType.FILE.equals(field.getFieldType().getType())) {
			return putFileImage(field, value.getId(), value.getFileValue(), doc);
		}
		if (!InputFieldType.SKETCH.equals(field.getFieldType().getType())) {
			// the image of another field type is an illustration (putIllustrationImage)
			return false;
		}
		if (!Settings.getBoolean(InquiriesPDFSettingCodes.RENDER_SKETCH_IMAGES, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.RENDER_SKETCH_IMAGES)) {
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
				int quality = Settings.getInt(InquiriesPDFSettingCodes.SKETCH_IMAGE_QUALITY, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_QUALITY);
				int dpi = Settings.getInt(InquiriesPDFSettingCodes.SKETCH_IMAGE_DPI, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_DPI);
				Color bgColor = Settings.getColor(InquiriesPDFSettingCodes.SKETCH_IMAGE_BG_COLOR, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SKETCH_IMAGE_BG_COLOR);
				sketchImages.put(value.getId(),
						PDFJpeg.prepareSketchImage(
								doc,
								field,
								inputFieldImage,
								value.getInkValues(),
								Settings.getBoolean(InquiriesPDFSettingCodes.SHOW_SKETCH_REGIONS, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.SHOW_SKETCH_REGIONS),
								!blank,
								cursor.getBlockIndentedWidth(false),
								getSketchImageMaxHeight(),
								quality, dpi, bgColor));
				return true;
			}
		}
		return false;
	}

	protected PDFJpeg getQRCodeImage(ProbandOutVO probandVO, TrialOutVO trialVO, Long visitId) {
		HashMap<Long, HashMap<Long, PDFJpeg>> probandQrCodeImages = qrCodeImages.get(probandVO.getId());
		if (probandQrCodeImages != null) {
			HashMap<Long, PDFJpeg> listEntryQrCodeImages = probandQrCodeImages.get(trialVO.getId());
			if (listEntryQrCodeImages != null) {
				return listEntryQrCodeImages.get(visitId);
			}
		}
		return null;
	}

	/**
	 * The visits of the proband's inquiry values of the trial (null: inquiries without visit).
	 */
	private LinkedHashSet<Long> getVisitIds(ProbandListEntryOutVO listEntry) {
		LinkedHashSet<Long> result = new LinkedHashSet<Long>();
		HashMap<Long, Collection<InquiryValueOutVO>> inquiryValueVOMap = valueVOMap != null ? valueVOMap.get(listEntry.getProband().getId()) : null;
		Collection<InquiryValueOutVO> valueVOs = inquiryValueVOMap != null ? inquiryValueVOMap.get(listEntry.getTrial().getId()) : null;
		if (valueVOs != null) {
			Iterator<InquiryValueOutVO> it = valueVOs.iterator();
			while (it.hasNext()) {
				VisitOutVO visitVO = it.next().getVisit();
				result.add(visitVO != null ? visitVO.getId() : null);
			}
		}
		if (result.size() == 0) {
			result.add(null);
		}
		return result;
	}

	protected boolean putQRCodeImage(ProbandListEntryOutVO listEntry, PDDocument doc) throws Exception {
		if (listEntry != null && !CommonUtil.isEmptyString(listEntry.getInquirySignupUrl())) {
			HashMap<Long, HashMap<Long, PDFJpeg>> probandQrCodeImages;
			if (qrCodeImages.containsKey(listEntry.getProband().getId())) {
				probandQrCodeImages = qrCodeImages.get(listEntry.getProband().getId());
			} else {
				probandQrCodeImages = new HashMap<Long, HashMap<Long, PDFJpeg>>();
				qrCodeImages.put(listEntry.getProband().getId(), probandQrCodeImages);
			}
			HashMap<Long, PDFJpeg> listEntryQrCodeImages = new HashMap<Long, PDFJpeg>();
			probandQrCodeImages.put(listEntry.getTrial().getId(), listEntryQrCodeImages);
			int quality = Settings.getInt(InquiriesPDFSettingCodes.QRCODE_IMAGE_QUALITY, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_IMAGE_QUALITY);
			int dpi = Settings.getInt(InquiriesPDFSettingCodes.QRCODE_IMAGE_DPI, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_IMAGE_DPI);
			Color bgColor = Settings.getColor(InquiriesPDFSettingCodes.QRCODE_IMAGE_BG_COLOR, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_IMAGE_BG_COLOR);
			Color fgColor = Settings.getColor(InquiriesPDFSettingCodes.QRCODE_COLOR, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_COLOR);
			Iterator<Long> visitIdsIt = getVisitIds(listEntry).iterator();
			while (visitIdsIt.hasNext()) {
				Long visitId = visitIdsIt.next();
				listEntryQrCodeImages.put(visitId,
						PDFJpeg.prepareQRCodeImage(
								doc,
								CommonUtil.getInquirySignupUrl(listEntry.getInquirySignupUrl(), visitId),
								Settings.getInt(InquiriesPDFSettingCodes.QRCODE_IMAGE_WIDTH, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_IMAGE_WIDTH),
								Settings.getInt(InquiriesPDFSettingCodes.QRCODE_IMAGE_HEIGHT, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_IMAGE_HEIGHT),
								Settings.getInt(InquiriesPDFSettingCodes.QRCODE_IMAGE_MARGIN, Bundle.INQUIRIES_PDF, InquiriesPDFDefaultSettings.QRCODE_IMAGE_MARGIN),
								quality, dpi, bgColor, fgColor));
			}
			return true;
		}
		return false;
	}

	@Override
	public void reset() {
		super.reset();
		blockIndex = 0;
		pageWidth = DEFAULT_PAGE_SIZE.getWidth();
		pageHeight = DEFAULT_PAGE_SIZE.getHeight();
		cursor.setBlockY(pageHeight - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_UPPER_MARGIN));
		cursor.setBlockX(Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.setBlockWidth(pageWidth - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_RIGHT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_RIGHT_MARGIN)
				- Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.clearBlocks();
		cursor.setProband(null);
		cursor.setTrial(null);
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
		inputFieldSketchImages.clear();
		inputFieldIllustrationImages.clear();
		qrCodeImages.clear();
		updateInquiriesPDFVO();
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

	public void setInputFieldImageVOMap(HashMap<Long, InputFieldImageVO> inputFieldImageVOMap) {
		this.inputFieldImageVOMap = inputFieldImageVOMap;
	}

	public void setFileValueImageData(FileValueImageDataProvider fileValueImageData) {
		this.fileValueImageData = fileValueImageData;
	}

	@Override
	public void setPageHeight(float pageHeight) {
		this.pageHeight = pageHeight;
		cursor.setBlockY(pageHeight - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_UPPER_MARGIN));
		cursor.setCategoryY(cursor.getBlockY());
	}

	@Override
	public void setPageWidth(float pageWidth) {
		this.pageWidth = pageWidth;
		cursor.setBlockWidth(pageWidth - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_RIGHT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_RIGHT_MARGIN)
				- Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
	}

	public void setProbandVOs(Collection<ProbandOutVO> probandVOs) {
		this.probandVOs = probandVOs;
	}

	public void setTrialVOMap(HashMap<Long, Collection<TrialOutVO>> trialVOMap) {
		this.trialVOMap = trialVOMap;
	}

	public void setListEntryVOs(Collection<ProbandListEntryOutVO> listEntryVOs) {
		this.listEntryVOs = listEntryVOs;
	}

	public void setValueVOMap(HashMap<Long, HashMap<Long, Collection<InquiryValueOutVO>>> valueVOMap) {
		this.valueVOMap = valueVOMap;
	}

	@Override
	public void startNewPage() {
		super.startNewPage(!hasNextBlock() || BlockType.NEW_PROBAND_TRIAL.equals(blocks.get(blockIndex).getType()));
		cursor.setBlockY(pageHeight - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_UPPER_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_UPPER_MARGIN));
		cursor.setBlockX(Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.setBlockWidth(pageWidth - Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_RIGHT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_RIGHT_MARGIN)
				- Settings.getFloat(InquiriesPDFSettingCodes.BLOCKS_LEFT_MARGIN, Bundle.INQUIRIES_PDF, getDepartmentId(), InquiriesPDFDefaultSettings.BLOCKS_LEFT_MARGIN));
		cursor.setCategoryY(cursor.getBlockY());
	}

	@Override
	public void updateCursor() {
		InquiriesPDFBlock block = blocks.get(blockIndex);
		if (BlockType.NEW_PROBAND_TRIAL.equals(block.getType())) {
			cursor.setProband(block.getProband());
			cursor.setTrial(block.getTrial());
		}
		setDepartmentId(getDepartmentId(cursor.getTrial()));
	}

	protected void updateInquiriesPDFVO() {
		pdfVO.setContentTimestamp(now);
		pdfVO.setContentType(CoreUtil.getPDFMimeType());
		pdfVO.getProbands().clear();
		pdfVO.getTrials().clear();
		if (probandVOs != null && trialVOMap != null) {
			Iterator<ProbandOutVO> probandIt = probandVOs.iterator();
			while (probandIt.hasNext()) {
				ProbandOutVO probandVO = probandIt.next();
				Collection<TrialOutVO> trialVOs = trialVOMap.get(probandVO == null ? null : probandVO.getId());
				if (trialVOs != null) {
					Iterator<TrialOutVO> trialIt = trialVOs.iterator();
					while (trialIt.hasNext()) {
						TrialOutVO trialVO = trialIt.next();
						pdfVO.getProbands().add(probandVO);
						pdfVO.getTrials().add(trialVO);
					}
				}
			}
		}
		StringBuilder fileName = new StringBuilder(INQUIRIES_PDF_FILENAME_PREFIX);
		if (probandVOs != null && probandVOs.size() == 1) {
			ProbandOutVO probandVO = probandVOs.iterator().next();
			if (probandVO != null) {
				fileName.append(probandVO.getId());
				fileName.append("_");
			}
			Collection<TrialOutVO> trialVOs;
			if (trialVOMap != null && (trialVOs = trialVOMap.get(probandVO == null ? null : probandVO.getId())) != null && trialVOs.size() == 1) {
				fileName.append(trialVOs.iterator().next().getId());
				fileName.append("_");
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
