package dev.langchain4j.example;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.TokenWindowChatMemory;
import dev.langchain4j.model.TokenCountEstimator;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiTokenCountEstimator;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

/**
 * 客户支持代理配置类
 * <p>
 * 配置 AI 客户支持代理所需的所有 Spring Bean，包括：
 * <ul>
 *   <li>对话记忆提供者（ChatMemoryProvider）</li>
 *   <li>嵌入模型（EmbeddingModel）</li>
 *   <li>向量存储（EmbeddingStore）</li>
 *   <li>内容检索器（ContentRetriever）</li>
 *   <li>Token 计数估算器（TokenCountEstimator）</li>
 * </ul>
 * 
 * <p>该配置使用 RAG（检索增强生成）技术，将公司政策文档（miles-of-smiles-terms-of-use.txt）
 * 加载到向量存储中，使 AI 模型能够检索相关信息来回答用户问题。</p>
 * 
 * <p>使用 DeepSeek API 作为后端模型服务。</p>
 */
@Configuration
public class CustomerSupportAgentConfiguration {

    /**
     * 创建对话记忆提供者
     * 
     * <p>使用 TokenWindowChatMemory 管理对话历史，限制每个对话最多 5000 个 tokens。
     * 这有助于控制上下文长度，避免超出模型的 token 限制。</p>
     * 
     * @param tokenizer Token 计数估算器，用于计算文本的 token 数量
     * @return 对话记忆提供者
     */
    @Bean
    ChatMemoryProvider chatMemoryProvider(TokenCountEstimator tokenizer) {
        return memoryId -> TokenWindowChatMemory.builder()
                .id(memoryId)
                .maxTokens(5000, tokenizer)
                .build();
    }

    /**
     * 创建嵌入模型
     * 
     * <p>使用 AllMiniLmL6V2 嵌入模型，这是一个轻量级的句子嵌入模型，
     * 可以将文本转换为向量表示，用于相似性搜索。</p>
     * 
     * @return 嵌入模型实例
     */
    @Bean
    EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }

    /**
     * 创建向量存储
     * 
     * <p>该方法加载公司政策文档（miles-of-smiles-terms-of-use.txt），
     * 将文档分割成小段，使用嵌入模型转换为向量，并存储在内存向量存储中。
     * 这样 AI 模型可以通过语义搜索检索相关信息。</p>
     * 
     * @param embeddingModel 嵌入模型，用于将文本转换为向量
     * @param resourceLoader 资源加载器，用于加载类路径下的文档
     * @param tokenizer Token 计数估算器，用于确定文档分割大小
     * @return 向量存储实例
     * @throws IOException 如果文档加载失败
     */
    @Bean
    EmbeddingStore<TextSegment> embeddingStore(EmbeddingModel embeddingModel, ResourceLoader resourceLoader, TokenCountEstimator tokenizer) throws IOException {

        // Normally, you would already have your embedding store filled with your data.
        // However, for the purpose of this demonstration, we will:

        // 1. Create an in-memory embedding store
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

        // 2. Load an example document ("Miles of Smiles" terms of use)
        Resource resource = resourceLoader.getResource("classpath:miles-of-smiles-terms-of-use.txt");
        Document document = loadDocument(resource.getFile().toPath(), new TextDocumentParser());

        // 3. Split the document into segments 100 tokens each
        // 4. Convert segments into embeddings
        // 5. Store embeddings into embedding store
        // All this can be done manually, but we will use EmbeddingStoreIngestor to automate this:
        DocumentSplitter documentSplitter = DocumentSplitters.recursive(100, 0, tokenizer);
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(documentSplitter)
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(document);

        return embeddingStore;
    }

    /**
     * 创建内容检索器
     * 
     * <p>配置内容检索器的参数：
     * <ul>
     *   <li>maxResults: 最大返回结果数（1）</li>
     *   <li>minScore: 最小相似度分数（0.6）</li>
     * </ul>
     * 
     * 当用户提问时，检索器会将问题转换为向量，在存储中搜索最相似的内容片段。</p>
     * 
     * @param embeddingStore 向量存储实例
     * @param embeddingModel 嵌入模型实例
     * @return 内容检索器实例
     */
    @Bean
    ContentRetriever contentRetriever(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {

        int maxResults = 1;
        double minScore = 0.6;

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(maxResults)
                .minScore(minScore)
                .build();
    }

    /**
     * 创建 Token 计数估算器
     * 
     * <p>使用 OpenAI TokenCountEstimator 来准确估算文本的 token 数量，
     * 用于对话记忆管理和文档分割。DeepSeek API 兼容 OpenAI 格式，
     * 因此可以使用 OpenAI 的 TokenCountEstimator。</p>
     * 
     * @return Token 计数估算器实例
     */
    @Bean
    TokenCountEstimator tokenCountEstimator() {
        return new OpenAiTokenCountEstimator(GPT_4_O_MINI);
    }
}
