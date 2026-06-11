package com.nishant.openai.chatGPTArtifacts;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * SastaGPT - Reserved Commands
 * ----------------------------------------
 * 📘 Overview:
 * Defines all special commands supported by the chat application.
 *
 * Reserved commands are interpreted locally by the application and
 * are NOT sent to the LLM.
 *
 * Examples:
 * - EXIT
 * - SHOW_HISTORY
 * - NEW_SESSION
 *
 * These commands allow users to control the chat application itself.
 *
 * ⚙️ Responsibilities:
 * - Define available commands
 * - Store command descriptions
 * - Provide fast command lookup
 * - Print help information
 * - Validate user input
 *
 * 🧠 Key Insights:
 * - Reserved commands never consume tokens.
 * - Reserved commands never trigger API calls.
 * - A lookup map provides O(1) command resolution.
 * - Enum-based design makes it easy to add new commands.
 *
 * Example:
 *
 * User Input:
 * SHOW_HISTORY
 *
 * Application:
 * Recognizes it as a reserved command
 * and prints chat history instead of
 * sending it to the LLM.
 *
 * 🔍 Related Topics:
 * Enums, Command Pattern, Lookup Tables,
 * Console Applications
 *
 * ----------------------------------------
 * Author: Nishant Anand
 * Project: SastaGPT
 */
public enum ReservedCommand {

	/**
	 * Terminates the chat session.
	 */
	EXIT(
			"Exits the chat."),

	/**
	 * Starts a fresh session using the same model.
	 *
	 * Previous conversation history is discarded.
	 */
	NEW_SESSION(
			"Start a new chat session with the same model. "
			+ "This will wipe off all the existing memory."),

	/**
	 * Displays the complete conversation history.
	 */
	SHOW_HISTORY(
			"Shows the entire chat history."),

	/**
	 * Displays token usage and session cost.
	 */
	SHOW_TOTAL_CONSUMPTION(
			"Shows the total number of tokens consumed, "
			+ "and total cost of the session."),

	/**
	 * Prints all available reserved commands.
	 */
	SHOW_RESERVED_COMMANDS(
			"Lists the reserved commands.");

	/**
	 * Human-readable description of the command.
	 */
	private String description;

	/**
	 * Lookup table used for fast command resolution.
	 *
	 * Key:
	 * Command name (uppercase)
	 *
	 * Value:
	 * Corresponding enum constant
	 *
	 * Example:
	 *
	 * "EXIT"
	 *      ↓
	 * ReservedCommand.EXIT
	 *
	 * Using a Map avoids repeatedly scanning
	 * all enum values.
	 */
	private static final Map<String, ReservedCommand> LOOKUP =
			Arrays.stream(values())
				  .collect(Collectors.toMap(
						  ReservedCommand::name,
						  Function.identity()));

	/**
	 * Creates a ReservedCommand.
	 *
	 * @param description Description shown to the user
	 */
	private ReservedCommand(String description) {
		this.description = description;
	}

	/**
	 * Returns the corresponding ReservedCommand
	 * for a given string.
	 *
	 * Lookup is case-insensitive.
	 *
	 * Example:
	 *
	 * "exit"
	 *      ↓
	 * EXIT
	 *
	 * "SHOW_HISTORY"
	 *      ↓
	 * SHOW_HISTORY
	 *
	 * @param str User input
	 * @return Matching command or null
	 */
	public static ReservedCommand getValueOf(String str) {

		return LOOKUP.get(str.toUpperCase());
	}

	/**
	 * Determines whether the supplied input is
	 * a valid reserved command.
	 *
	 * Lookup is case-insensitive.
	 *
	 * @param input User input
	 * @return true if input is a reserved command
	 */
	public static boolean isReservedCommand(String input) {

		return LOOKUP.containsKey(input.toUpperCase());
	}

	/**
	 * Prints all supported reserved commands
	 * along with their descriptions.
	 *
	 * Example Output:
	 *
	 * EXIT                     : Exits the chat.
	 * SHOW_HISTORY             : Shows chat history.
	 * NEW_SESSION              : Starts a new session.
	 */
	public static void printList() {

		System.out.println("Reserved Commands");
		System.out.println("-----------------\n");

		for (ReservedCommand command : ReservedCommand.values()) {

			System.out.printf(
					"==> %-25s : %s%n",
					command.name(),
					command.description);
		}
	}
}