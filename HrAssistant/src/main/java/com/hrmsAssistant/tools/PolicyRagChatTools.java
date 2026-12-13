package com.hrmsAssistant.tools;

import com.hrmsAssistant.service.PolicyRagCallService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

//@Component
//@RequiredArgsConstructor
//public class PolicyRagChatTools {
//
//
//    private final PolicyRagCallService policyRagCallService;
//
//    @Tool(description = "Answer questions about the hospital's HR policies and rules, such as leave rules, "
//            + "working hours, shifts, conduct, notice periods or benefits. Use it ONLY for policy or rule "
//            + "questions. Do NOT use it for personal data such as someone's leave balance, manager or profile.")
//    public Object searchHrPolicy(
//            @ToolParam(description = "The policy question in plain words. Make it self-contained.") String question,
//            ToolContext ctx) {
//
//        if (question == null || question.isBlank()) {
//            return Map.of("error", "A question is required");
//        }
//        if (question.length() > 500) {
//            return Map.of("error", "The question is too long. Please make it shorter.");
//        }
//
//        Object policyConversationId = ctx == null ? null : ctx.getContext().get("policyConversationId");
//        if (policyConversationId == null) {
//            return Map.of("error", "The policy lookup could not be started for this request.");
//        }
//
//        try {
//            String answer = policyRagCallService.ask(question.trim(), policyConversationId.toString());
//            if (answer == null || answer.isBlank()) {
//                return Map.of("error", "The policy service returned no answer.");
//            }
//            return Map.of(
//                    "answer", answer,
//                    "instruction", "Relay this answer faithfully, keep its section references, "
//                            + "and add no policy details of your own.");
//        } catch (IllegalStateException e) {
//            return Map.of("error", e.getMessage());
//        }
//    }
//}

//@Component
//@RequiredArgsConstructor
//public class PolicyRagChatTools {
//
//    private final PolicyRagCallService policyRagCallService;
//
//    @Tool(description = """
//            Answer questions about the hospital's HR policies and rules, such as leave rules, "
//            + "working hours, shifts, conduct, notice periods or benefits. Use it ONLY for policy or rule "
//            + "questions. Do NOT use it for personal data such as someone's leave balance, manager or profile.
//            """)
//    public String searchPolicy(
//            @ToolParam(description = "The policy question in plain words. Make it self-contained.")
//            String question,
//            ToolContext toolContext
//    ) {
//
//        String conversationId = (String) toolContext
//                .getContext()
//                .get("conversationId");
//
//        return policyRagCallService
//                .chat(question, conversationId)
//                .collectList()
//                .map(responses -> String.join("", responses))
//                .block();
//    }
//}


@Component
@Slf4j
@RequiredArgsConstructor
public class PolicyRagChatTools {

    private final PolicyRagCallService policyRagCallService;

    @Tool(description = """
            Answer questions about the hospital's HR policies and rules, such as leave rules,
            working hours, shifts, conduct, notice periods or benefits. Use it ONLY for policy or rule
            questions. Do NOT use it for personal data such as someone's leave balance, manager or profile.
            """)
    public String searchPolicy(
            @ToolParam(description = "The policy question in plain words. Make it self-contained.")
            String question,
            ToolContext toolContext
    ) {
        String conversationId = "default-conversation";
        if (toolContext != null && toolContext.getContext() != null) {
            Object id = toolContext.getContext().get("conversationId");
            if (id != null && !id.toString().isBlank()) {
                conversationId = id.toString();
            }
        }

        try {
            List<String> chunks = policyRagCallService
                    .chat(question, conversationId)
                    .collectList()
                    .block();

            if (chunks == null || chunks.isEmpty()) {
                return "No policy information was returned.";
            }
            return String.join("", chunks);
        } catch (Exception ex) {
            log.error("Failed to fetch policy answer for question '{}': {}", question, ex.getMessage(), ex);
            return "Unable to reach the policy service right now.";
        }
    }
}