package com.example.springaitest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:/prompts/rag-prompt.st")
    private Resource ragPromptResource;

    public ChatController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
    }

    @GetMapping("/ai/chat")
    public String chat(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        // VectorStore에서 관련 문서 검색
        List<Document> similarDocuments = this.vectorStore.similaritySearch(message);

        if (similarDocuments.isEmpty()) {
            // 관련 문서가 없으면 RAG 없이 일반적인 답변 생성
            return chatClient.prompt()
                    .user(message)
                    .call()
                    .content();
        }

        // 검색된 문서 내용을 컨텍스트로 만듬
        String context = similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        // 프롬프트 템플릿에 컨텍스트와 질문을 전달
        PromptTemplate promptTemplate = new PromptTemplate(ragPromptResource);
        Map<String, Object> promptParameters = Map.of("context", context, "question", message);

        // RAG 프롬프트를 사용하여 답변 생성
        return chatClient.prompt(promptTemplate.create(promptParameters))
                .call()
                .content();
    }
}
