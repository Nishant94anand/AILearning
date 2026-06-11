package com.nishant.openai.chatGPTArtifacts;

import java.util.ArrayList;
import java.util.List;

import com.openai.models.ChatModel;

/**
 * SastaGPT - Chat Session
 * ----------------------------------------
 * 📘 Overview:
 * Represents a complete chat session between a user and
 * an AI model.
 *
 * This class acts as the application's conversation memory.
 *
 * Responsibilities:
 * - Store chat history
 * - Track token consumption
 * - Track session cost
 * - Reconstruct conversation context
 * - Maintain active model information
 *
 * Most importantly:
 *
 * LLMs do NOT remember previous messages.
 *
 * This class creates the illusion of memory by storing all
 * conversation history and replaying it back to the model
 * with every request.
 *
 * ⚙️ Flow:
 *
 * User Message
 *      ↓
 * Store in ChatSession
 *      ↓
 * Assistant Response
 *      ↓
 * Store in ChatSession
 *      ↓
 * Build Prompt
 *      ↓
 * Send Entire History to LLM
 *
 * Example:
 *
 * USER: Hi
 * ASSISTANT: Hello
 * USER: My name is Nishant
 * ASSISTANT: Nice to meet you
 *
 * When the user asks:
 *
 * USER: What is my name?
 *
 * The entire conversation history is replayed,
 * allowing the model to answer correctly.
 *
 * 🧠 Key Insights:
 * - ChatSession is the application's memory.
 * - The model itself remembers nothing.
 * - Conversation history grows over time.
 * - Larger history means higher token usage.
 * - Token consumption and cost are tracked
 *   at session level.
 *
 * 🔍 Related Topics:
 * Context Windows,
 * Conversation Memory,
 * Prompt Engineering,
 * Token Accounting,
 * LLM Applications
 *
 * ----------------------------------------
 * Author: Nishant Anand
 * Project: SastaGPT
 */
public class ChatSession {

	/**
	 * Complete conversation history.
	 *
	 * Every user, assistant and system message
	 * is stored here.
	 */
	private List<ChatMessage> messages;

	/**
	 * Total input tokens consumed during
	 * the session.
	 */
	private long inputTokens;

	/**
	 * Total output tokens consumed during
	 * the session.
	 */
	private long outputTokens;

	/**
	 * Model being used for this session.
	 */
	private ChatModel model;

	/**
	 * Creates a new chat session.
	 *
	 * Initializes:
	 * - Empty chat history
	 * - Token counters
	 * - Active model
	 *
	 * @param model OpenAI model for the session
	 */
	public ChatSession(ChatModel model) {

		messages = new ArrayList<>();

		inputTokens = 0;
		outputTokens = 0;

		this.model = model;

		System.out.println(
				"\n===== Welcome to New Chat Session | Model : "
				+ model
				+ " =====\n\n");
	}

	/**
	 * Returns the active model.
	 *
	 * @return Active chat model
	 */
	public ChatModel getModel() {
		return model;
	}

	/**
	 * Adds a message to the conversation history.
	 *
	 * @param role Message role
	 * @param msg Message text
	 * @return true if successfully added
	 */
	public boolean addMessage(Role role, String msg) {

		return messages.add(
				new ChatMessage(role, msg));
	}

	/**
	 * Adds an existing ChatMessage object.
	 *
	 * @param msg Message object
	 * @return true if successfully added
	 */
	public boolean addMessage(ChatMessage msg) {

		return messages.add(msg);
	}

	/**
	 * Returns the complete conversation history.
	 *
	 * @return List of all session messages
	 */
	public List<ChatMessage> getSessionMessages() {

		return messages;
	}

	/**
	 * Adds a user message.
	 *
	 * @param msg User text
	 * @return true if successfully added
	 */
	public boolean addUserMessage(String msg) {

		return addMessage(Role.USER, msg);
	}

	/**
	 * Adds a system message.
	 *
	 * System messages are instructions given
	 * to the model.
	 *
	 * Example:
	 * "You are a Java tutor."
	 *
	 * @param msg System instruction
	 * @return true if successfully added
	 */
	public boolean addSystemMessage(String msg) {

		return addMessage(Role.SYSTEM, msg);
	}

	/**
	 * Adds an assistant response.
	 *
	 * @param msg Assistant response
	 * @return true if successfully added
	 */
	public boolean addAssistantMessage(String msg) {

		return addMessage(Role.ASSISTANT, msg);
	}

	/**
	 * Adds input and output token usage.
	 *
	 * @param input Input tokens consumed
	 * @param output Output tokens consumed
	 */
	public void addTokensConsumed(
			long input,
			long output) {

		addInputTokenConsumed(input);
		addOutputTokenConsumed(output);
	}

	/**
	 * Adds consumed input tokens.
	 *
	 * @param consumedTokens Input tokens
	 */
	public void addInputTokenConsumed(
			long consumedTokens) {

		inputTokens += consumedTokens;
	}

	/**
	 * Adds consumed output tokens.
	 *
	 * @param consumedTokens Output tokens
	 */
	public void addOutputTokenConsumed(
			long consumedTokens) {

		outputTokens += consumedTokens;
	}

	/**
	 * Returns total input tokens consumed
	 * during the session.
	 *
	 * @return Total input tokens
	 */
	public long getTotalInputTokensConsumed() {

		return inputTokens;
	}

	/**
	 * Returns total output tokens consumed
	 * during the session.
	 *
	 * @return Total output tokens
	 */
	public long getTotalOutputTokensConsumed() {

		return outputTokens;
	}

	/**
	 * Builds the complete prompt to be sent
	 * to the LLM.
	 *
	 * Example:
	 *
	 * USER: Hi
	 * ASSISTANT: Hello
	 * USER: What is Java?
	 *
	 * The generated prompt becomes:
	 *
	 * USER: Hi
	 * ASSISTANT: Hello
	 * USER: What is Java?
	 *
	 * This is the most important method in the
	 * entire project because it demonstrates
	 * how conversation memory works.
	 *
	 * The LLM does not remember previous messages.
	 * We manually replay them every time.
	 *
	 * @return Complete prompt string
	 */
	public String buildPrompt() {

		StringBuilder sb = new StringBuilder();

		for (ChatMessage message : messages) {

			sb.append(message.getRole())
			  .append(": ")
			  .append(message.getMessage())
			  .append("\n");
		}

		return sb.toString();
	}

	/**
	 * Calculates total session cost based on:
	 * - Active model
	 * - Input tokens
	 * - Output tokens
	 *
	 * @return Total session cost in USD
	 */
	public double getTotalSessionCost() {

		return ModelPrice.calculateTotalPrice(
				model,
				inputTokens,
				outputTokens);
	}
}