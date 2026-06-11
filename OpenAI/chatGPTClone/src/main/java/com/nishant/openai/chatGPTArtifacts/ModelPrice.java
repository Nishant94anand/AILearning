package com.nishant.openai.chatGPTArtifacts;

import com.openai.models.ChatModel;

/**
 * SastaGPT - Model Pricing
 * ----------------------------------------
 * 📘 Overview:
 * Stores pricing information for supported OpenAI models
 * and provides utility methods for calculating API cost.
 *
 * Pricing is stored using:
 *
 * Input Cost  -> Cost per million input tokens
 * Output Cost -> Cost per million output tokens
 *
 * Example:
 *
 * GPT_5_NANO
 * Input  : $0.05 / 1M tokens
 * Output : $0.40 / 1M tokens
 *
 * This class allows the application to estimate
 * real-world API costs for every chat session.
 *
 * ⚙️ Cost Formula:
 *
 * Total Cost =
 *
 * (Input Tokens  × Input Rate  / 1,000,000)
 * +
 * (Output Tokens × Output Rate / 1,000,000)
 *
 * Example:
 *
 * Input Tokens  = 1000
 * Output Tokens = 500
 *
 * GPT_5_NANO:
 *
 * Input Cost  = 1000 × 0.05 / 1,000,000
 * Output Cost = 500  × 0.40 / 1,000,000
 *
 * Total Cost = Input Cost + Output Cost
 *
 * 🧠 Key Insights:
 * - Input and output tokens are priced differently.
 * - Output tokens are usually more expensive.
 * - Token usage can be translated into actual cost.
 * - Cost visibility is important when building
 *   production AI applications.
 *
 * 🔍 Related Topics:
 * Token Accounting,
 * API Billing,
 * Cost Optimization,
 * OpenAI Pricing
 *
 * ----------------------------------------
 * Author: Nishant Anand
 * Project: SastaGPT
 */
public enum ModelPrice {

	/**
	 * GPT-5 Nano pricing.
	 *
	 * Pricing is expressed in USD
	 * per one million tokens.
	 */
	GPT_5_NANO(0.05, 0.40);

	/**
	 * Cost per million input tokens.
	 */
	private double inputPricePerMillion;

	/**
	 * Cost per million output tokens.
	 */
	private double outputPricePerMillion;

	/**
	 * Creates a pricing configuration.
	 *
	 * @param inputPricePerMillion Input token price
	 * @param outputPricePerMillion Output token price
	 */
	private ModelPrice(
			double inputPricePerMillion,
			double outputPricePerMillion) {

		this.inputPricePerMillion = inputPricePerMillion;
		this.outputPricePerMillion = outputPricePerMillion;
	}

	/**
	 * Calculates total API cost for a request/session.
	 *
	 * Formula:
	 *
	 * Cost =
	 *
	 * (Input Tokens × Input Rate)
	 * +
	 * (Output Tokens × Output Rate)
	 *
	 * Example:
	 *
	 * GPT_5_NANO
	 * Input Tokens  = 1000
	 * Output Tokens = 500
	 *
	 * Cost =
	 * (1000 × 0.05 / 1,000,000)
	 * +
	 * (500 × 0.40 / 1,000,000)
	 *
	 * @param model OpenAI model
	 * @param inputTokens Total input tokens
	 * @param outputTokens Total output tokens
	 *
	 * @return Cost in USD
	 */
	public static double calculateTotalPrice(
			ChatModel model,
			long inputTokens,
			long outputTokens) {

		try {

			/*
			 * Converts:
			 *
			 * gpt-5-nano
			 *
			 * into:
			 *
			 * GPT_5_NANO
			 *
			 * so that it matches the enum constant.
			 */
			ModelPrice modelPrice =
					ModelPrice.valueOf(
							model.toString()
								 .replace('-', '_')
								 .toUpperCase());

			double inputCost =
					(double) inputTokens
					* modelPrice.inputPricePerMillion
					/ 1_000_000;

			double outputCost =
					(double) outputTokens
					* modelPrice.outputPricePerMillion
					/ 1_000_000;

			return inputCost + outputCost;

		} catch (Exception ex) {

			/*
			 * This can happen if:
			 *
			 * - A new model is used
			 * - Pricing has not yet been added
			 * - Enum mapping fails
			 */
			System.out.println(
					"\n==> Could not calculate price");
		}

		return 0;
	}
}