package com.nishant.openai.chatGPTArtifacts;

/**
 * SastaGPT - Chat Message
 * ----------------------------------------
 * 📘 Overview:
 * Represents a single message within a chat session.
 *
 * Every conversation is composed of multiple ChatMessage
 * objects.
 *
 * Example Conversation:
 *
 * USER      : Hello
 * ASSISTANT : Hi Nishant
 * USER      : What is Java?
 *
 * Internally this becomes:
 *
 * ChatMessage(USER, "Hello")
 * ChatMessage(ASSISTANT, "Hi Nishant")
 * ChatMessage(USER, "What is Java?")
 *
 * A ChatSession stores these messages and later rebuilds
 * them into a complete prompt that is sent to the LLM.
 *
 * ⚙️ Responsibilities:
 * - Store the message role
 * - Store the message text
 * - Represent a single unit of conversation history
 *
 * 🧠 Key Insights:
 * - LLMs do not remember previous messages.
 * - Applications maintain memory by storing messages.
 * - ChatMessage is the fundamental building block
 *   of conversation memory.
 *
 * Example:
 *
 * User:
 * "My name is Nishant"
 *
 * Stored as:
 *
 * ChatMessage(
 *     Role.USER,
 *     "My name is Nishant"
 * )
 *
 * Later this message is replayed back to the LLM
 * as part of the conversation context.
 *
 * 🔍 Related Topics:
 * Conversation Memory,
 * Prompt Construction,
 * Chat Sessions,
 * Context Management
 *
 * ----------------------------------------
 * Author: Nishant Anand
 * Project: SastaGPT
 */
public class ChatMessage {

	/**
	 * Indicates who produced the message.
	 *
	 * Example:
	 * USER
	 * ASSISTANT
	 */
	private Role role;

	/**
	 * Actual text content of the message.
	 */
	private String message;

	/**
	 * Creates a ChatMessage.
	 *
	 * @param role Role associated with the message
	 * @param message Message content
	 */
	public ChatMessage(Role role, String message) {
		this.role = role;
		this.message = message;
	}

	/**
	 * Returns the role associated with this message.
	 *
	 * @return Message role
	 */
	public Role getRole() {
		return role;
	}

	/**
	 * Updates the role.
	 *
	 * Note:
	 * In most chat applications messages are immutable.
	 * This setter is retained for flexibility.
	 *
	 * @param role New role
	 */
	public void setRole(Role role) {
		this.role = role;
	}

	/**
	 * Returns the message text.
	 *
	 * @return Message content
	 */
	public String getMessage() {
		return message;
	}

	/**
	 * Updates the message content.
	 *
	 * Note:
	 * In most chat applications messages are immutable.
	 * This setter is retained for flexibility.
	 *
	 * @param message New message content
	 */
	public void setMessage(String message) {
		this.message = message;
	}

	/**
	 * Returns a human-readable representation
	 * of the message.
	 *
	 * Useful for debugging.
	 */
	@Override
	public String toString() {
		return role + ": " + message;
	}
}