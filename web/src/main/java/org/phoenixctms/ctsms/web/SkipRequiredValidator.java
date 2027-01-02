package org.phoenixctms.ctsms.web;

import jakarta.faces.component.EditableValueHolder;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.RequiredValidator;

@FacesValidator(value = SkipRequiredValidator.VALIDATOR_ID)
public class SkipRequiredValidator extends RequiredValidator {

	public static final String VALIDATOR_ID = "ctsms.SkipRequired";

	private static boolean isRequired(UIComponent component) {
		if (component instanceof EditableValueHolder) {
			return ((EditableValueHolder) component).isRequired();
		}
		return false;
	}

	@Override
	public void validate(final FacesContext context, final UIComponent component, final Object value) {
		if (isRequired(component) && !ValidatorUtil.skipValidation(context)) {
			super.validate(context, component, value);
		}
	}
}