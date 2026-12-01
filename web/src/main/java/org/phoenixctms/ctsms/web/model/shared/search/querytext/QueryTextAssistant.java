package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;

public interface QueryTextAssistant {

	// streamed, so data keeps flowing while the model thinks: networks drop connections that stay idle for a minute or so
	TokenStream generate(@UserMessage String request);
}
