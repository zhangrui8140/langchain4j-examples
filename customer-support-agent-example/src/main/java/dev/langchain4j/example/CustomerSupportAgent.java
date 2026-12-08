package dev.langchain4j.example;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

/**
 * 客户支持代理接口
 * <p>
 * 该接口定义了一个基于 AI 的客户支持代理，名为 Roger，
 * 他是汽车租赁公司 "Miles of Smiles" 的虚拟客服代表。
 * </p>
 * 
 * <p>主要功能：</p>
 * <ul>
 *   <li>提供客户咨询服务</li>
 *   <li>处理预订查询和取消</li>
 *   <li>回答与公司业务相关的问题</li>
 *   <li>使用 RAG（检索增强生成）技术访问公司政策知识库</li>
 *   <li>维护对话上下文记忆</li>
 * </ul>
 * 
 * <p>使用技术：</p>
 * <ul>
 *   <li>Google Gemini 2.5 Flash Lite 模型</li>
 *   <li>LangChain4j 框架</li>
 *   <li>Spring Boot 3.4.2</li>
 *   <li>嵌入式向量存储（In-Memory Embedding Store）</li>
 *   <li>对话窗口记忆管理（TokenWindowChatMemory）</li>
 * </ul>
 * 
 * <p>系统提示词规则：</p>
 * <ol>
 *   <li>在获取预订详情或取消预订前，必须确认客户的姓名和预订号</li>
 *   <li>取消预订时需先确认预订存在，并请求明确确认</li>
 *   <li>取消成功后必须说 "We hope to welcome you back again soon"</li>
 *   <li>只回答与 Miles of Smiles 公司业务相关的问题</li>
 *   <li>对于不相关的问题，礼貌地表示无法帮助</li>
 * </ol>
 * 
 * @author Roger - Miles of Smiles 客户支持代理
 */
@AiService
public interface CustomerSupportAgent {

    /**
     * 回答用户的问题
     * 
     * <p>该方法使用 Google Gemini AI 模型处理用户查询，
     * 结合检索到的公司政策信息和对话历史，生成适当的回复。</p>
     * 
     * @param memoryId 对话记忆 ID，用于区分不同用户的对话历史
     * @param userMessage 用户的查询消息
     * @return 包含 AI 生成回复的 Result 对象
     */
    Result<String> answer(@MemoryId String memoryId, @UserMessage String userMessage);
}
