package dev.langchain4j.example;

import dev.langchain4j.service.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 客户支持代理控制器
 * <p>
 * 提供 RESTful API 接口，用于处理客户支持请求。
 * 该控制器接收用户的查询请求，并将其转发给 AI 客户支持代理进行处理。
 * </p>
 * 
 * <p>API 端点：</p>
 * <ul>
 *   <li>GET /customerSupportAgent - 处理客户支持查询</li>
 * </ul>
 * 
 * <p>使用示例：</p>
 * <pre>{@code
 * GET http://localhost:8080/customerSupportAgent?sessionId=user123&userMessage=我想取消预订
 * }</pre>
 */
@RestController
public class CustomerSupportAgentController {

    private final CustomerSupportAgent customerSupportAgent;

    /**
     * 构造函数
     * 
     * @param customerSupportAgent AI 客户支持代理实例
     */
    public CustomerSupportAgentController(CustomerSupportAgent customerSupportAgent) {
        this.customerSupportAgent = customerSupportAgent;
    }

    /**
     * 处理客户支持查询
     * 
     * <p>该端点接收用户的查询请求，调用 AI 客户支持代理进行处理，
     * 并返回 AI 生成的回复内容。</p>
     * 
     * @param sessionId 会话 ID，用于标识和维护用户的对话历史
     * @param userMessage 用户的查询消息
     * @return AI 生成的回复内容
     */
    @GetMapping("/customerSupportAgent")
    public String customerSupportAgent(@RequestParam String sessionId, @RequestParam String userMessage) {
        Result<String> result = customerSupportAgent.answer(sessionId, userMessage);
        return result.content();
    }
}
