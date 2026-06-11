package com.nishant.openai.chatGPTArtifacts;

import java.util.Scanner;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.Reasoning;
import com.openai.models.ReasoningEffort;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseCreateParams.Builder;

/**
 * SastaGPT - Chat Service
 * ----------------------------------------
 * 📘 Overview:
 * Core service responsible for managing the complete chat lifecycle.
 *
 * Responsibilities:
 * - Accept user input
 * - Maintain conversation session
 * - Build prompts
 * - Communicate with OpenAI APIs
 * - Process model responses
 * - Track token consumption and cost
 * - Handle reserved commands
 *
 * This class acts as the orchestration layer between:
 *
 * User
 *   ↓
 * ChatSession
 *   ↓
 * OpenAI API
 *   ↓
 * Response Processing
 *
 * ⚙️ Flow:
 *
 * User Input
 *      ↓
 * ChatSession stores message
 *      ↓
 * Build complete prompt history
 *      ↓
 * OpenAI API Call
 *      ↓
 * Extract assistant response
 *      ↓
 * Store assistant message
 *      ↓
 * Update token consumption
 *      ↓
 * Print response
 *
 * 🧠 Key Insights:
 * - LLM itself does NOT remember conversations.
 * - Memory is simulated by replaying chat history
 *   with every request.
 * - ChatSession acts as the conversation memory.
 * - This is the foundation of most AI chat systems.
 *
 * 🔍 Related Topics:
 * OpenAI SDK, Prompt Engineering, Context Windows,
 * Conversation Memory, Token Accounting
 *
 * ----------------------------------------
 * Author: Nishant Anand
 * Project: SastaGPT
 */
public class ChatService {

	/**
	 * Console scanner used for reading user input.
	 */
	private Scanner sc;

	/**
	 * Active chat session.
	 *
	 * Stores conversation history and token statistics.
	 */
	private ChatSession session;

	/**
	 * Reusable OpenAI client.
	 *
	 * Created once and reused for all API calls.
	 */
	private OpenAIClient client;

	/**
	 * Creates a new ChatService instance.
	 *
	 * @param sc Scanner used for console input
	 * @param model OpenAI model to use
	 */
	public ChatService(Scanner sc, ChatModel model) {
		this.sc = sc;

		// Create first chat session
		startNewSession(model);

		// Create reusable OpenAI client
		client = OpenAIOkHttpClient.fromEnv();
	}

	/**
	 * Starts the interactive chat loop.
	 *
	 * Flow:
	 * User Input
	 *      ↓
	 * Process Input
	 *      ↓
	 * Continue or Exit
	 */
	public void startChatting() {

		printWelcomePrompt();

		boolean continueChat = true;

		while (continueChat) {
			continueChat = chat();
		}

		sc.close();
	}

	/**
	 * Executes one chat interaction.
	 *
	 * Reads a line from console and determines whether
	 * it is:
	 *
	 * 1. A reserved command
	 * 2. A normal LLM prompt
	 *
	 * @return true if chat should continue
	 */
	private boolean chat() {

		printNewCommandLine();

		String input = sc.nextLine();

		if (ReservedCommand.isReservedCommand(input)) {
			return processReservedCommand(ReservedCommand.getValueOf(input));
		}

		return processPrompt(input);
	}

	/**
	 * Processes a normal user prompt.
	 *
	 * Steps:
	 * 1. Store user message in session
	 * 2. Build full conversation context
	 * 3. Send prompt to LLM
	 * 4. Process response
	 *
	 * @param input User message
	 * @return true if chat should continue
	 */
	private boolean processPrompt(String input) {

		// Add user message to memory
		session.addUserMessage(input);

		/*
		 * Build complete conversation history.
		 *
		 * Example:
		 *
		 * USER: Hello
		 * ASSISTANT: Hi
		 * USER: What is Java?
		 *
		 * This entire history is sent to the LLM.
		 */
		String prompt = session.buildPrompt();

		Response response = getPromptResponseFromLLM(prompt);

		if (response == null) {
			return false;
		}

		processResponse(response);

		return true;
	}

	/**
	 * Processes an OpenAI response.
	 *
	 * Steps:
	 * 1. Extract assistant text
	 * 2. Store in chat memory
	 * 3. Update token statistics
	 * 4. Print response
	 *
	 * @param response OpenAI response
	 */
	private void processResponse(Response response) {

		String printableResponse = getPrintableResponse(response);

		// Store assistant response in memory
		session.addAssistantMessage(printableResponse);

		// Update token statistics
		session.addTokensConsumed(response.usage().get().inputTokens(), response.usage().get().outputTokens());

		printNewCommandLine();

		System.out.println(printableResponse + "\n");
	}

	/**
	 * Extracts assistant text from OpenAI response.
	 *
	 * Response structure:
	 *
	 * Response
	 *   └── Output Items
	 *          └── Message
	 *                  └── Content
	 *                          └── Text
	 *
	 * @param response OpenAI response
	 * @return assistant text
	 */
	private String getPrintableResponse(Response response) {

		int size = response.output().size();

		return response.output().get(size - 1).message().get().content().get(0).asOutputText().text();
	}

	/**
	 * Sends prompt to OpenAI model.
	 *
	 * @param prompt Full conversation prompt
	 * @return OpenAI response
	 */
	private Response getPromptResponseFromLLM(String prompt) {

		ResponseCreateParams responseParams = createResponseParams(prompt);

		return client.responses().create(responseParams);
	}

	/**
	 * Processes reserved commands.
	 *
	 * Supported Commands:
	 * - EXIT
	 * - NEW_SESSION
	 * - SHOW_HISTORY
	 * - SHOW_RESERVED_COMMANDS
	 * - SHOW_TOTAL_CONSUMPTION
	 *
	 * @param command Command entered by user
	 * @return true if chat should continue
	 */
	private boolean processReservedCommand(ReservedCommand command) {

		switch (command) {

		case EXIT:
			printThanksMessage();
			return false;

		case NEW_SESSION:
			startNewSession(session.getModel());
			break;

		case SHOW_HISTORY:
			printHistory();
			break;

		case SHOW_RESERVED_COMMANDS:
			ReservedCommand.printList();
			break;

		case SHOW_TOTAL_CONSUMPTION:
			printTotalConsumption();
			break;
		}

		return true;
	}

	/**
	 * Prints cumulative token consumption and cost
	 * for the active chat session.
	 */
	private void printTotalConsumption() {

		System.out.println("\nTotal Token Consumption in active session");
		System.out.println("-----------------------------------------\n");

		System.out.println("=> Input Tokens: " + session.getTotalInputTokensConsumed());

		System.out.println("=> Output Tokens: " + session.getTotalOutputTokensConsumed());

		double totalCostInUSD = session.getTotalSessionCost();

		/*
		 * Approximate conversion.
		 *
		 * Used only for quick cost visibility.
		 */
		double totalCostInINR = totalCostInUSD * 100;

		System.out.printf("\n===> TOTAL COST (USD): $%.8f%n", totalCostInUSD);

		System.out.printf("\n===> TOTAL COST (INR): Rs. %.8f%n", totalCostInINR);
	}

	/**
	 * Prints complete conversation history.
	 */
	private void printHistory() {

		System.out.println("\nChat History");
		System.out.println("------------\n");

		System.out.println(session.buildPrompt());
	}

	/**
	 * Starts a fresh chat session.
	 *
	 * Previous chat history is discarded.
	 *
	 * @param model OpenAI model to use
	 */
	private void startNewSession(ChatModel model) {

		session = new ChatSession(model);
	}

	/**
	 * Prints welcome banner and available commands.
	 */
	private void printWelcomePrompt() {

		System.out.println(
				"\n==============================================================================================================");
		System.out.println("                                   WELCOME TO YOUR CHAT WITH SASTAGPT!!");
		System.out.println(
				"==============================================================================================================\n");
		System.out.println("You can talk normally.\nBut there are some Reserved Commands ofcourse.\n");
		ReservedCommand.printList();
		System.out.println(
				"\n==============================================================================================================");
	}

	/**
	 * Creates a base ResponseCreateParams builder.
	 *
	 * Configuration:
	 * - Active Model
	 * - Minimal Reasoning
	 *
	 * Minimal reasoning reduces token consumption and
	 * is ideal for learning projects.
	 *
	 * @return configured builder
	 */
	private Builder createBaseResponseParamsBuilder() {

		Reasoning reasoning = Reasoning.builder().effort(ReasoningEffort.MINIMAL).build();

		return ResponseCreateParams.builder().model(session.getModel()).reasoning(reasoning);
	}

	/**
	 * Creates request parameters for a prompt.
	 *
	 * @param inputString Prompt text
	 * @return ResponseCreateParams
	 */
	private ResponseCreateParams createResponseParams(String inputString) {

		return createBaseResponseParamsBuilder().input(inputString).build();
	}

	/**
	 * Prints the console prompt symbol.
	 */
	private void printNewCommandLine() {
		System.out.print("\n> ");
	}

	/**
	 * Prints final exit message.
	 */
	private void printThanksMessage() {

		System.out.println(
				"\n==============================================================================================================");
		System.out.println("                                   THANKS FOR CHATTING WITH SASTAGPT!!");
		System.out.println(
				"==============================================================================================================\n");
		printTotalConsumption();
		System.out.println(
				"\n==============================================================================================================");
	}
}