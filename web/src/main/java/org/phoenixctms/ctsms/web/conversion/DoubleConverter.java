package org.phoenixctms.ctsms.web.conversion;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.FacesConverter;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.web.util.WebUtil;

@FacesConverter(value = DoubleConverter.CONVERTER_ID)
public class DoubleConverter extends jakarta.faces.convert.DoubleConverter {

	public static final String CONVERTER_ID = "ctsms.Double";
	// pads the decimal with zeros to this number of decimals
	public static final String PRECISION_ATTRIBUTE = "floatPrecision";
	private boolean isConfigured;
	private String decimalSeparator;

	public DoubleConverter() {
		super();
		isConfigured = false;
		decimalSeparator = null;
	}

	private void configure() {
		if (!isConfigured) {
			decimalSeparator = WebUtil.getDecimalSeparator();
			isConfigured = true;
		}
	}

	@Override
	public Object getAsObject(FacesContext context, UIComponent component,
			String value) {
		configure();
		return super.getAsObject(context, component, CommonUtil.parseDecimal(value, decimalSeparator));
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component,
			Object value) {
		configure();
		Object precision = component != null ? component.getAttributes().get(PRECISION_ATTRIBUTE) : null;
		if (value instanceof Double && precision instanceof Integer) {
			return CommonUtil.formatDouble((Double) value, (Integer) precision, decimalSeparator);
		}
		return CommonUtil.formatDecimal(super.getAsString(context, component, value), decimalSeparator);
	}
}
