package org.phoenixctms.ctsms.web.model.shared.search.querytext;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.phoenixctms.ctsms.util.CommonUtil;
import org.phoenixctms.ctsms.web.util.DefaultSettings;
import org.phoenixctms.ctsms.web.util.SettingCodes;
import org.phoenixctms.ctsms.web.util.Settings;
import org.phoenixctms.ctsms.web.util.Settings.Bundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingHandle;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel.OpenAiStreamingChatModelBuilder;
import dev.langchain4j.model.output.FinishReason;
import dev.langchain4j.model.output.TokenUsage;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.tool.AiServiceTool;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecution;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import dev.langchain4j.service.tool.ToolService;

/**
 * Runs the query agent against the OpenAI-compatible chat endpoint configured by query_text_llm_url.
 */
public final class QueryTextAgent {

	// local servers ignore the key, but the OpenAI client wants one
	private static final String NO_API_KEY = "none";
	private static final Logger logger = LoggerFactory.getLogger(QueryTextAgent.class);
	private static final int STEP_TEXT_LENGTH = 300;
	private static final String START_ATTRIBUTE = "start";
	private static final String THREAD_NAME = "query-text-agent";
	private static final long WATCHDOG_INTERVAL_MILLIS = 10000L;
	// how often the model is asked to go on after an answer without a query
	private static final int MAX_CONTINUE_REQUESTS = 2;
	// how often the worker checks whether the model or a tool is still at work
	private static final long STREAM_CHECK_INTERVAL_MILLIS = 1000L;
	// the view polls every 2 s, but a poll can wait behind a long search in the ajax queue
	private static final long UNPOLLED_CANCEL_MILLIS = 120000L;
	// the tool rounds of one run with their results, well above max tool calls times the calls per round
	private static final int MAX_MEMORY_MESSAGES = 500;

	/**
	 * Reports each model round to the run and the log: its duration, tokens, reasoning size, tool calls and the tool results it was sent with.
	 */
	private static final class RoundListener implements ChatModelListener {

		private static String abbreviate(String text) {
			if (text == null) {
				return "";
			}
			String flat = text.replaceAll("\\s+", " ").trim();
			return flat.length() > STEP_TEXT_LENGTH ? flat.substring(0, STEP_TEXT_LENGTH) + "..." : flat;
		}

		private static String abbreviateStart(String text) {
			String flat = text.replaceAll("\\s+", " ").trim();
			return flat.length() > STEP_TEXT_LENGTH ? "..." + flat.substring(flat.length() - STEP_TEXT_LENGTH) : flat;
		}

		private static long elapsedMillis(Map<Object, Object> attributes) {
			Object start = attributes.get(START_ATTRIBUTE);
			return start instanceof Long ? System.currentTimeMillis() - (Long) start : -1L;
		}

		private static String elapsed(Map<Object, Object> attributes) {
			long millis = elapsedMillis(attributes);
			return millis >= 0L ? String.format("%.1fs", millis / 1000.0) : "?";
		}

		private static String duration(Map<Object, Object> attributes) {
			long millis = elapsedMillis(attributes);
			return millis >= 0L ? QueryTextStep.formatDuration(millis) : "?";
		}

		private final QueryTextRun run;
		private final String model;
		private final int maxTokens;
		private int round;
		private boolean modelChecked;

		private RoundListener(QueryTextRun run, String model, int maxTokens) {
			this.run = run;
			this.model = model;
			this.maxTokens = maxTokens;
		}

		// the technical line for the log, which also serves as the tooltip of the step in the panel: at info only its first
		// line (round, duration, tokens), the following lines with the tool arguments and answers only at debug, as they hold
		// the search terms and values (possibly personal data, e.g. a date of birth)
		private static void log(String line) {
			int end = line.indexOf('\n');
			logger.info("query agent {}", end >= 0 ? line.substring(0, end) : line);
			if (end >= 0 && logger.isDebugEnabled()) {
				logger.debug("query agent{}", line.substring(end));
			}
		}

		@Override
		public void onRequest(ChatModelRequestContext context) {
			context.attributes().put(START_ATTRIBUTE, System.currentTimeMillis());
			List<ChatMessage> messages = context.chatRequest().messages();
			// the tool results of the previous round are the trailing messages; the panel already lists them as the tools ran
			int first = messages.size();
			while (first > 0 && messages.get(first - 1) instanceof ToolExecutionResultMessage) {
				first--;
			}
			for (int i = first; i < messages.size(); i++) {
				ToolExecutionResultMessage result = (ToolExecutionResultMessage) messages.get(i);
				// the tool results hold looked up values:
				logger.debug("query agent    {} -> {}", result.toolName(), abbreviate(result.text()));
			}
			run.startRound(round + 1);
		}

		@Override
		public void onResponse(ChatModelResponseContext context) {
			run.endRound();
			run.countRound();
			ChatResponse response = context.chatResponse();
			AiMessage message = response.aiMessage();
			if (!modelChecked) {
				modelChecked = true;
				// e.g. the model server loaded another model than the one configured
				if (!CommonUtil.isEmptyString(response.modelName()) && !response.modelName().equalsIgnoreCase(model)) {
					run.addStep(QueryTextStep.Kind.MODEL, false, null, "search_query_text_step_model_used", response.modelName());
				}
			}
			// each round overwrites it, so it ends with the finish reason of the round that gave the answer
			run.setTruncated(response.finishReason() == FinishReason.LENGTH);
			StringBuilder line = new StringBuilder();
			line.append('#').append(++round).append(' ').append(elapsed(context.attributes()));
			line.append(", thinking ").append(message.thinking() == null ? 0 : message.thinking().length()).append(" chars");
			TokenUsage usage = response.tokenUsage();
			if (usage != null) {
				line.append(", tokens ").append(usage.inputTokenCount()).append('/').append(usage.outputTokenCount());
			}
			Integer roundNumber = Integer.valueOf(round);
			String duration = duration(context.attributes());
			QueryTextStep thoughts = null;
			QueryTextStep step;
			if (message.hasToolExecutionRequests()) {
				Iterator<ToolExecutionRequest> it = message.toolExecutionRequests().iterator();
				while (it.hasNext()) {
					ToolExecutionRequest request = it.next();
					line.append("\n   ").append(request.name()).append(' ').append(abbreviate(request.arguments()));
				}
				step = new QueryTextStep(QueryTextStep.Kind.ROUND, false, line.toString(), "search_query_text_step_round", roundNumber, duration);
			} else {
				line.append(", finish ").append(response.finishReason());
				if (response.finishReason() == FinishReason.LENGTH) {
					Integer outputTokens = usage != null && usage.outputTokenCount() != null ? usage.outputTokenCount() : null;
					if (maxTokens > 0) {
						step = new QueryTextStep(QueryTextStep.Kind.ROUND, true, null, "search_query_text_step_round_length", roundNumber, duration,
								outputTokens != null ? outputTokens : Integer.valueOf(maxTokens), Integer.valueOf(maxTokens));
					} else {
						// no limit configured, the server's own limit cut the round off
						step = new QueryTextStep(QueryTextStep.Kind.ROUND, true, null, "search_query_text_step_round_length_no_limit", roundNumber, duration,
								outputTokens != null ? outputTokens.toString() : "?");
					}
					if (!CommonUtil.isEmptyString(message.thinking())) {
						// shows where the model went around in circles when it ran out of tokens
						String end = abbreviateStart(message.thinking());
						line.append("\n   thinking end: ").append(end);
						thoughts = new QueryTextStep(QueryTextStep.Kind.THOUGHTS, false, null, "search_query_text_step_thoughts", end);
					}
				} else {
					// a reasoning model can end with its thinking only
					step = new QueryTextStep(QueryTextStep.Kind.ROUND, false, null,
							CommonUtil.isEmptyString(message.text()) ? "search_query_text_step_round_no_answer" : "search_query_text_step_round_answer", roundNumber, duration);
				}
				if (!CommonUtil.isEmptyString(message.text())) {
					line.append("\n   answer: ").append(abbreviate(message.text()));
				}
			}
			log(line.toString());
			run.addStep(step.withDetail(line.toString()));
			if (thoughts != null) {
				run.addStep(thoughts);
			}
		}

		@Override
		public void onError(ChatModelErrorContext context) {
			run.endRound();
			Integer roundNumber = Integer.valueOf(round + 1);
			if (run.getStatus() == QueryTextRun.Status.CANCELLED) {
				// the cancel interrupted the request; the run already says so
				log("#" + roundNumber + " " + elapsed(context.attributes()) + ", stopped");
				run.addStep(QueryTextStep.Kind.ROUND, false, null, "search_query_text_step_round_stopped", roundNumber, duration(context.attributes()));
				return;
			}
			String error = describeError(context.error());
			log("#" + roundNumber + " " + elapsed(context.attributes()) + ", failed: " + error);
			run.addStep(QueryTextStep.Kind.ROUND, true, error, "search_query_text_step_round_failed", roundNumber, duration(context.attributes()),
					context.error() != null && !CommonUtil.isEmptyString(context.error().getMessage()) ? context.error().getMessage() : error);
		}
	}

	/**
	 * The error with its causes, e.g. the http timeout behind a langchain4j exception.
	 */
	private static String describeError(Throwable error) {
		StringBuilder text = new StringBuilder();
		Throwable cause = error;
		while (cause != null) {
			if (text.length() > 0) {
				text.append(", caused by ");
			}
			text.append(cause.getClass().getName());
			if (!CommonUtil.isEmptyString(cause.getMessage())) {
				text.append(": ").append(cause.getMessage());
			}
			cause = cause.getCause() != cause ? cause.getCause() : null;
		}
		return text.toString();
	}

	private QueryTextAgent() {
	}

	// the generate and stop buttons are not rendered unless both the endpoint and the model are set
	public static boolean isConfigured() {
		return !isBlank(getUrl()) && !isBlank(getModel());
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().length() == 0;
	}

	// an answer with neither a query nor a note, e.g. empty, or only a title; a note alone says why nothing could be resolved
	private static boolean isMissingQuery(QueryTextAnswer answer) {
		return isBlank(answer.getQuery()) && isBlank(answer.getNote());
	}

	/**
	 * Whether the answer has a query, and it is another one than the last query that parseQuery accepted. Placeholders are expanded and
	 * white space does not count, as the accepted text is the expanded query and the model may break the lines differently.
	 */
	private static boolean isUnchecked(QueryTextAnswer answer, QueryTextTools tools) {
		String checked = tools.getLastValidText();
		if (checked == null || isBlank(answer.getQuery())) {
			return false;
		}
		return !withoutWhiteSpace(tools.expandFacets(answer.getQuery())).equals(withoutWhiteSpace(checked));
	}

	private static String withoutWhiteSpace(String text) {
		return text == null ? "" : text.replaceAll("\\s+", "");
	}

	private static String getModel() {
		return Settings.getString(SettingCodes.QUERY_TEXT_LLM_MODEL, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_MODEL);
	}

	private static String getUrl() {
		return Settings.getString(SettingCodes.QUERY_TEXT_LLM_URL, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_URL);
	}

	/**
	 * How long the model may stream nothing and no tool may run before the run is given up. For a streamed answer, the http timeout only covers the wait
	 * for the response headers.
	 */
	private static long getTimeoutMillis() {
		int timeout = Settings.getInt(SettingCodes.QUERY_TEXT_LLM_TIMEOUT_MS, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_TIMEOUT_MS);
		return timeout > 0 ? timeout : DefaultSettings.QUERY_TEXT_LLM_TIMEOUT_MS;
	}

	private static int getMaxTokens() {
		return Settings.getInt(SettingCodes.QUERY_TEXT_LLM_MAX_TOKENS, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_MAX_TOKENS);
	}

	private static StreamingChatModel createChatModel(QueryTextRun run) {
		String apiKey = Settings.getString(SettingCodes.QUERY_TEXT_LLM_API_KEY, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_API_KEY);
		int maxTokens = getMaxTokens();
		OpenAiStreamingChatModelBuilder builder = OpenAiStreamingChatModel.builder()
				.baseUrl(getUrl().trim())
				.apiKey(CommonUtil.isEmptyString(apiKey) ? NO_API_KEY : apiKey.trim())
				.modelName(getModel().trim())
				.timeout(Duration.ofMillis(getTimeoutMillis()))
				.temperature(Settings.getDouble(SettingCodes.QUERY_TEXT_LLM_TEMPERATURE, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_TEMPERATURE))
				// only read for the step log, it is not sent back to the model
				.returnThinking(true)
				.listeners(Collections.singletonList(new RoundListener(run, getModel().trim(), maxTokens)));
		// a model that keeps thinking stops with finish reason LENGTH, instead of running into the timeout
		if (maxTokens > 0) {
			builder.maxTokens(maxTokens);
		}
		return builder.build();
	}

	/**
	 * The first line of the run: the model, the server's host (never the key or the full URL), and the limits of a step.
	 */
	private static void addModelStep(QueryTextRun run) {
		String host;
		try {
			host = URI.create(getUrl().trim()).getHost();
		} catch (IllegalArgumentException e) {
			host = null;
		}
		String timeout = QueryTextStep.formatDuration(getTimeoutMillis());
		int maxTokens = getMaxTokens();
		if (maxTokens > 0) {
			run.addStep(QueryTextStep.Kind.MODEL, false, null, "search_query_text_step_model", getModel().trim(), host == null ? "?" : host, Integer.valueOf(maxTokens),
					timeout);
		} else {
			run.addStep(QueryTextStep.Kind.MODEL, false, null, "search_query_text_step_model_no_limit", getModel().trim(), host == null ? "?" : host, timeout);
		}
	}

	/**
	 * A finished tool call as one line of the panel: the summary the tool gave, with the call and its result as the tooltip.
	 */
	private static void addToolStep(QueryTextRun run, QueryTextTools tools, ToolExecution execution) {
		run.countToolCall();
		String name = execution.request() != null ? execution.request().name() : "?";
		String detail = name + " " + RoundListener.abbreviate(execution.request() != null ? execution.request().arguments() : null) + "\n-> "
				+ RoundListener.abbreviate(execution.result());
		QueryTextStep step = tools.takeStep();
		if (step == null || execution.hasFailed()) {
			step = new QueryTextStep(QueryTextStep.Kind.TOOL, true, null, "search_query_text_step_tool_error", QueryTextStep.toolAction(name),
					RoundListener.abbreviate(execution.result()));
		}
		run.addStep(step.withDetail(detail));
	}

	/**
	 * Streams the model rounds and tool calls of one request into the live line of the run and waits for the final answer. Gives up when the model streams
	 * nothing and no tool runs for the timeout, and stops the stream when the run is cancelled, so the model server stops generating as well.
	 */
	private static String complete(TokenStream stream, QueryTextRun run, QueryTextTools tools) throws Exception {
		CompletableFuture<ChatResponse> done = new CompletableFuture<ChatResponse>();
		StreamStop handle = new StreamStop();
		stream.onPartialThinkingWithContext((thinking, context) -> {
			handle.set(context.streamingHandle());
			run.addRoundText(QueryTextRun.LiveKind.THINKING, null, thinking.text());
		}).onPartialResponseWithContext((response, context) -> {
			handle.set(context.streamingHandle());
			run.addRoundText(QueryTextRun.LiveKind.WRITING, null, response.text());
		}).onPartialToolCallWithContext((toolCall, context) -> {
			handle.set(context.streamingHandle());
			run.addRoundText(QueryTextRun.LiveKind.TOOL_CALL, toolCall.name(), toolCall.partialArguments());
		}).beforeToolExecution(execution -> run.toolRunning(true))
				.onToolExecuted(execution -> {
					run.toolRunning(false);
					addToolStep(run, tools, execution);
				})
				.onCompleteResponse(done::complete)
				.onError(done::completeExceptionally)
				.start();
		long timeout = getTimeoutMillis();
		try {
			while (true) {
				try {
					ChatResponse response = done.get(STREAM_CHECK_INTERVAL_MILLIS, TimeUnit.MILLISECONDS);
					return response.aiMessage() != null ? response.aiMessage().text() : null;
				} catch (TimeoutException e) {
					if (run.getInactiveMillis() > timeout) {
						handle.stop();
						run.endRound();
						String message = "no data from the model for " + (timeout / 1000L) + " s";
						logger.info("query agent {}, stopped", message);
						run.addStep(QueryTextStep.Kind.INFO, true, message, "search_query_text_step_timeout", QueryTextStep.formatDuration(timeout));
						throw new TimeoutException(message);
					}
				}
			}
		} catch (InterruptedException e) {
			// the run was cancelled
			handle.stop();
			throw e;
		} catch (ExecutionException e) {
			Throwable cause = e.getCause();
			throw cause instanceof Exception ? (Exception) cause : e;
		}
	}

	/**
	 * The handle to stop the stream, which only comes with the streamed pieces. A stop before the first piece, or between rounds, also cancels the handle
	 * of a piece that arrives later, so the model server stops generating either way.
	 */
	private static final class StreamStop {

		private StreamingHandle handle;
		private boolean stopped;

		synchronized void set(StreamingHandle streamingHandle) {
			handle = streamingHandle;
			if (stopped) {
				cancel();
			}
		}

		synchronized void stop() {
			stopped = true;
			cancel();
		}

		private void cancel() {
			if (handle != null && !handle.isCancelled()) {
				handle.cancel();
			}
		}
	}

	/**
	 * The tools of the search module, built by langchain4j as for the whole tools object.
	 */
	private static List<AiServiceTool> availableTools(QueryTextTools tools) {
		List<AiServiceTool> available = new ArrayList<AiServiceTool>();
		Iterator<AiServiceTool> it = ToolService.findTools(tools).iterator();
		while (it.hasNext()) {
			AiServiceTool tool = it.next();
			if (tools.isAvailable(tool.name())) {
				available.add(tool);
			}
		}
		return available;
	}

	/**
	 * Starts the agent in a background thread. The outcome lands in the run, which the view polls.
	 */
	public static void start(String instructions, String request, String continueRequest, String recheckRequest, QueryTextTools tools, QueryTextRun run) {
		int maxToolCalls = Settings.getInt(SettingCodes.QUERY_TEXT_LLM_MAX_TOOL_CALLS, Bundle.SETTINGS, DefaultSettings.QUERY_TEXT_LLM_MAX_TOOL_CALLS);
		if (maxToolCalls <= 0) {
			maxToolCalls = DefaultSettings.QUERY_TEXT_LLM_MAX_TOOL_CALLS;
		}
		QueryTextAssistant assistant = AiServices.builder(QueryTextAssistant.class)
				.streamingChatModel(createChatModel(run))
				// one assistant per run: the memory keeps the tool results for a follow-up request
				.chatMemory(MessageWindowChatMemory.withMaxMessages(MAX_MEMORY_MESSAGES))
				.tools(availableTools(tools))
				.systemMessageProvider(memoryId -> instructions)
				.maxSequentialToolsInvocations(maxToolCalls)
				// bad tool arguments go back to the model, the tools report their own errors as results
				.toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
				.toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
				// a tool that this search does not have, or a misspelled one, must not end the run
				.hallucinatedToolNameStrategy(toolCall -> ToolExecutionResultMessage.from(toolCall, tools.unknownToolError(toolCall.name())))
				.build();
		addModelStep(run);
		tools.setReportSteps(true);
		Thread thread = new Thread(() -> {
			try {
				QueryTextAnswer answer = QueryTextAnswer.parse(complete(assistant.generate(request), run, tools), tools::isCriterion);
				// reasoning models sometimes end with their thinking and no answer. Ask to go on with the lookups done so far, also after a
				// successful parseQuery: the last query that parsed may be a probe, such as a single criterion, and not the query the model meant
				for (int i = 0; i < MAX_CONTINUE_REQUESTS && isMissingQuery(answer) && !run.isTruncated() && run.isRunning() && !isBlank(continueRequest); i++) {
					logger.info("query agent    answer without a query, asking the model to continue");
					run.addStep(QueryTextStep.Kind.INFO, false, null, "search_query_text_step_continue");
					run.setContinued(true);
					try {
						answer = QueryTextAnswer.parse(complete(assistant.generate(continueRequest), run, tools), tools::isCriterion);
					} catch (Exception e) {
						if (!run.isRunning() || tools.getLastValidText() == null) {
							throw e;
						}
						// the steps show the failed request, the last query that parsed is still worth showing
						logger.warn("query agent failed to continue, keeping the last checked query", e);
						break;
					}
				}
				// the editor gets the last query that parseQuery accepted. A model sometimes changes the query after that check and answers with
				// the changed one, which may be better or worse. Ask once to check the query it means, so the editor and the answer agree
				if (isUnchecked(answer, tools) && !run.isTruncated() && run.isRunning() && !isBlank(recheckRequest)) {
					logger.info("query agent    answer with another query than the last accepted one, asking the model to check it");
					run.addStep(QueryTextStep.Kind.INFO, false, null, "search_query_text_step_recheck");
					try {
						QueryTextAnswer rechecked = QueryTextAnswer.parse(complete(assistant.generate(recheckRequest), run, tools), tools::isCriterion);
						// a reply without a query keeps the answer: a note alone would drop the accepted query from the editor
						if (!isBlank(rechecked.getQuery())) {
							answer = rechecked;
						}
					} catch (Exception e) {
						if (!run.isRunning()) {
							throw e;
						}
						// the steps show the failed request, the last accepted query is still there
						logger.warn("query agent failed to check the answer, keeping the last checked query", e);
					}
				}
				run.setAnswerUnchecked(isUnchecked(answer, tools));
				if (tools.getLastValidText() == null && !isMissingQuery(answer) && run.isRunning()) {
					// no query passed the checks so far: the steps show what is wrong with the one of the answer
					tools.parseQuery(answer.getQuery());
				}
				// an answer that was not validated may still name the facet groups by their placeholders
				answer = answer.withQuery(tools.expandFacets(answer.getQuery()));
				// the panel shows them in a box of their own
				logger.info("query agent done");
				logger.debug("query agent    title: {}, description: {}, note: {}", answer.getTitle(), answer.getDescription(), answer.getNote());
				run.done(answer, tools.getLastValidText(), tools.getLastValidCriterions());
			} catch (Exception e) {
				if (run.getStatus() == QueryTextRun.Status.CANCELLED) {
					// cancelling interrupts the model request, which is no failure
					logger.info("query agent cancelled");
				} else {
					logger.warn("query agent failed", e);
					run.failed(e.getMessage() != null ? e.getMessage() : e.getClass().getName());
				}
			}
		}, THREAD_NAME);
		thread.setDaemon(true);
		run.setThread(thread);
		thread.start();
		startWatchdog(run);
	}

	/**
	 * Cancels the run once the view stops polling it, e.g. after the page was closed or left for another one,
	 * so the model does not go on working for nobody. The grace period covers polls waiting behind a long request in the ajax queue.
	 */
	private static void startWatchdog(QueryTextRun run) {
		Thread watchdog = new Thread(() -> {
			try {
				while (run.isRunning()) {
					Thread.sleep(WATCHDOG_INTERVAL_MILLIS);
					if (run.isRunning() && run.getUnpolledMillis() > UNPOLLED_CANCEL_MILLIS) {
						logger.info("query agent run not polled for {} ms, cancelling", run.getUnpolledMillis());
						run.cancel();
					}
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}, THREAD_NAME + " watchdog");
		watchdog.setDaemon(true);
		watchdog.start();
	}
}
