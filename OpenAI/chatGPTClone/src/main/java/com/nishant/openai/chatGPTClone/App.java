package com.nishant.openai.chatGPTClone;

import java.util.Scanner;

import com.nishant.openai.chatGPTArtifacts.ChatService;
import com.openai.models.ChatModel;

/**
 * SastaGPT - Console Chat Application
 * ----------------------------------------
 * 📘 Overview:
 * Entry point of the application.
 *
 * Creates a ChatService instance and starts an interactive
 * console-based chat session with an OpenAI model.
 *
 * This class is intentionally lightweight and is responsible only
 * for application bootstrap and initialization.
 *
 * ⚙️ Flow:
 * 1. Create Scanner for reading console input.
 * 2. Initialize ChatService with:
 *    - Scanner
 *    - OpenAI Model
 * 3. Start interactive chat session.
 *
 * 🧠 Key Insights:
 * - Keeps application startup logic separate from chat logic.
 * - ChatService handles all conversation management,
 *   OpenAI API interaction, token tracking, and command processing.
 * - Makes it easy to switch models from a single location.
 *
 * 🔍 Related Topics:
 * OpenAI API, Console Applications, Dependency Injection,
 * Separation of Concerns
 *
 * ----------------------------------------
 * Author: Nishant Anand
 * Project: SastaGPT
 */
public class App {

    /**
     * Application entry point.
     *
     * Creates a ChatService configured to use GPT-5 Nano and
     * starts an interactive chat session.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {

        /*
         * Create the chat service.
         *
         * Components injected:
         * 1. Scanner     -> Reads user input from console.
         * 2. Chat Model  -> OpenAI model to be used for responses.
         */
        ChatService svc =
                new ChatService(
                        new Scanner(System.in),
                        ChatModel.GPT_5_NANO);

        // Start the interactive chat loop.
        svc.startChatting();
    }
}