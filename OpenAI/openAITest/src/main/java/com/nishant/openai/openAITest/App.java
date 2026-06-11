package com.nishant.openai.openAITest;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.Reasoning;
import com.openai.models.ReasoningEffort;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;

/**
 * Pricing
 * https://developers.openai.com/api/docs/pricing
 * 
 * Response
├── id: resp_0a8c61bf7b19a69b006a25c26dd2788194bc4dbfe217ce1cb2
├── status: completed
├── model: gpt-5.5-2026-04-23
├── createdAt: 1780859501
│
├── Output
│   └── Message
│       ├── role: assistant
│       ├── status: completed
│       ├── type: message
│       ├── phase: final_answer
│       └── content:
│           "Hello Nishant bhai!"
│
├── Generation Settings
│   ├── temperature: 1.0
│   ├── topP: 0.98
│   ├── parallelToolCalls: true
│   ├── toolChoice: auto
│   ├── tools: []
│   ├── background: false
│   ├── serviceTier: default
│   ├── truncation: disabled
│   └── verbosity: medium
│
├── Reasoning
│   ├── effort: medium
│   └── context: current_turn
│
├── Usage
│   ├── inputTokens: 17
│   ├── cachedTokens: 0
│   ├── outputTokens: 10
│   ├── reasoningTokens: 0
│   └── totalTokens: 27
│
├── Error Information
│   ├── error: null
│   ├── incompleteDetails: null
│   └── safetyIdentifier: null
│
└── Additional Properties
    ├── store: true
    ├── prompt_cache_retention: 24h
    ├── presence_penalty: 0.0
    ├── frequency_penalty: 0.0
    ├── completed_at: 1780859503
    └── billing:
        └── payer: developer
 *
 *============================================================
 *
 *Response
├── id: resp_03a7840d93241660006a29baec04ec81968286369aa4224839
├── status: completed
├── model: gpt-5-mini-2025-08-07
├── createdAt: 1781119724
│
├── Output
│   ├── Reasoning Item
│   │   ├── id: rs_03a7840d93241660006a29baecc5fc8196ad7cb503aad3c43d
│   │   ├── type: reasoning
│   │   └── summary: []
│   │
│   └── Message
│       ├── id: msg_03a7840d93241660006a29baee6b108196a14d6022130e181b
│       ├── role: assistant
│       ├── status: completed
│       ├── type: message
│       └── content:
│           "Hello Nishant bhai, hope you're having a great day!"
│
├── Generation Settings
│   ├── temperature: 1.0
│   ├── topP: 1.0
│   ├── parallelToolCalls: true
│   ├── toolChoice: auto
│   ├── tools: []
│   ├── background: false
│   ├── serviceTier: default
│   ├── truncation: disabled
│   └── verbosity: medium
│
├── Reasoning Configuration
│   ├── effort: medium
│   └── context: current_turn
│
├── Usage
│   ├── inputTokens: 17
│   ├── cachedTokens: 0
│   ├── outputTokens: 147
│   ├── reasoningTokens: 128
│   └── totalTokens: 164
│
├── Error Information
│   ├── error: null
│   ├── incompleteDetails: null
│   └── safetyIdentifier: null
│
└── Additional Properties
    ├── store: true
    ├── prompt_cache_retention: in_memory
    ├── presence_penalty: 0.0
    ├── frequency_penalty: 0.0
    ├── completed_at: 1781119726
    └── billing:
        └── payer: developer
        
========================================================================

Response
├── id: resp_0ec18c652978773e006a29c0c2390c8194b781da71f27a6d70
├── status: completed
├── model: gpt-5-mini-2025-08-07
├── createdAt: 1781121218
│
├── Output
│   ├── Reasoning Item
│   │   ├── id: rs_0ec18c652978773e006a29c0c2bf8c8194ac52d1f0de347150
│   │   ├── type: reasoning
│   │   └── summary: []
│   │
│   └── Message
│       ├── id: msg_0ec18c652978773e006a29c0c2e6c4819496ef825283cb1b0d
│       ├── role: assistant
│       ├── status: completed
│       ├── type: message
│       └── content:
│           "Hello Nishant bhai!"
│
├── Generation Settings
│   ├── temperature: 1.0
│   ├── topP: 1.0
│   ├── parallelToolCalls: true
│   ├── toolChoice: auto
│   ├── tools: []
│   ├── background: false
│   ├── serviceTier: default
│   ├── truncation: disabled
│   └── verbosity: medium
│
├── Reasoning Configuration
│   ├── effort: minimal
│   └── context: current_turn
│
├── Usage
│   ├── inputTokens: 17
│   ├── cachedTokens: 0
│   ├── outputTokens: 24
│   ├── reasoningTokens: 0
│   └── totalTokens: 41
│
├── Error Information
│   ├── error: null
│   ├── incompleteDetails: null
│   └── safetyIdentifier: null
│
└── Additional Properties
    ├── store: true
    ├── prompt_cache_retention: in_memory
    ├── presence_penalty: 0.0
    ├── frequency_penalty: 0.0
    ├── completed_at: 1781121224
    └── billing:
        └── payer: developer
 */
public class App 
{
    public static void main( String[] args )
    {
    	System.out.println("== Going to call GPT == \n");
    	OpenAIClient client = OpenAIOkHttpClient.fromEnv();

        Response response = client.responses().create(
                ResponseCreateParams.builder()
                        .model(ChatModel.GPT_5_NANO)
                        .input("Capital of India?")
                        .reasoning(Reasoning.builder().effort(ReasoningEffort.MINIMAL).build())
                        .build());

        System.out.println("Response:");
        System.out.println(response);
        
        System.out.println("\nResponse Text:");
        int size = response.output().size();
        System.out.println(response
        		.output()
        		.get(size - 1)
        		.message()
        		.get()
        		.content()
        		.get(0)
        		.asOutputText()
        		.text());
        
        System.out.println("\nResponse Input Tokens:");
        System.out.println(response.usage().get().inputTokens());
        
        System.out.println("\nResponse Output Tokens:");
        System.out.println(response.usage().get().outputTokens());
        
        System.out.println("\nResponse Total Tokens:");
        System.out.println(response.usage().get().totalTokens()); 
        
    }
}
