/*
 * Copyright 2009-2011 Prime Technology.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.phoenixctms.ctsms.web.component.tagcloud;

import java.io.IOException;

import jakarta.faces.application.ResourceDependencies;
import jakarta.faces.application.ResourceDependency;
import jakarta.faces.context.FacesContext;
import jakarta.faces.context.ResponseWriter;
import jakarta.faces.render.FacesRenderer;

import org.primefaces.renderkit.CoreRenderer;

@ResourceDependencies({
		@ResourceDependency(library = "primefaces", name = "components.css"),
		@ResourceDependency(library = "css", name = "tagCloud.min.css"),
		@ResourceDependency(library = "primefaces", name = "jquery/jquery.js"),
		@ResourceDependency(library = "primefaces", name = "core.js"),
		@ResourceDependency(library = "primefaces", name = "components.js"),
		@ResourceDependency(library = "js", name = "tagCloud.min.js")
})
@FacesRenderer(componentFamily = "jakarta.faces.Output", rendererType = "ctsms.TagCloud")
public class TagCloudRenderer extends CoreRenderer<TagCloud> {

	@Override
	public void encodeEnd(FacesContext context, TagCloud tagCloud) throws IOException {
		encodeMarkup(context, tagCloud);
		encodeScript(context, tagCloud);
	}

	protected void encodeMarkup(FacesContext context, TagCloud tagCloud) throws IOException {
		ResponseWriter writer = context.getResponseWriter();
		TagCloudModel model = tagCloud.getModel();
		String styleClass = tagCloud.getStyleClass();
		String style = tagCloud.getStyle();
		styleClass = styleClass == null ? TagCloud.STYLE_CLASS : TagCloud.STYLE_CLASS + " " + styleClass;
		writer.startElement("div", tagCloud);
		writer.writeAttribute("id", tagCloud.getClientId(context), "id");
		writer.writeAttribute("class", styleClass, "styleClass");
		if (style != null) {
			writer.writeAttribute("style", style, "style");
		}
		if (model.getTags().isEmpty()) {
			String emptyMessage = tagCloud.getEmptyMessage();
			if (emptyMessage != null && emptyMessage.length() > 0) {
				writer.startElement("div", null);
				writer.writeAttribute("class", "ctsms-tagcloud-empty", null);
				writer.writeText(emptyMessage, null);
				writer.endElement("div");
			}
		} else {
			writer.startElement("ul", null);
			for (TagCloudItem item : model.getTags()) {
				writer.startElement("li", null);
				writer.writeAttribute("class", "ctsms-tagcloud-strength-" + item.getStrength(), null);
				writer.writeAttribute("data-strength", Integer.toString(item.getStrength()), null);
				writer.startElement("a", null);
				writer.writeAttribute("href", "#", null);
				String title = item.getTitle();
				if (title != null && title.length() > 0) {
					writer.writeAttribute("title", title, null);
				}
				String onclick = item.getOnclick();
				writer.writeAttribute("onclick", (onclick != null && onclick.length() > 0 ? onclick + ";" : "") + "return false;", null);
				writer.writeText(item.getLabel(), null);
				writer.endElement("a");
				writer.endElement("li");
			}
			writer.endElement("ul");
		}
		writer.endElement("div");
	}

	protected void encodeScript(FacesContext context, TagCloud tagCloud) throws IOException {
		getComponentScriptBuilder(context).init("TagCloud", tagCloud).finish();
	}
}