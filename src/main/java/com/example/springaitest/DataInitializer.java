package com.example.springaitest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final VectorStore vectorStore;

    @Value("classpath:/documents/faq.txt")
    private Resource faqResource;

    public DataInitializer(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("Loading document: {}", faqResource.getFilename());

        // TextReader를 사용하여 문서를 읽습니다.
        TextReader textReader = new TextReader(faqResource);
        textReader.getCustomMetadata().put("filename", "faq.txt");
        List<Document> documents = textReader.read();

        // 텍스트를 적절한 크기로 분할합니다.
        TokenTextSplitter textSplitter = new TokenTextSplitter();
        List<Document> splitDocuments = textSplitter.apply(documents);

        // VectorStore에 분할된 문서를 추가합니다.
        this.vectorStore.add(splitDocuments);
        logger.info("VectorStore에 {}개의 문서 조각을 추가했습니다.", splitDocuments.size());
    }
}
