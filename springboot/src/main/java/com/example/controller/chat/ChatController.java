package com.example.controller.chat;

import com.example.entity.chat.ChatConversation;
import com.example.entity.chat.ChatMessage;
import com.example.service.chat.ChatConversationService;
import com.example.service.chat.ChatMessageService;
import com.example.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.api-url:https://api.deepseek.com/v1/chat/completions}")
    private String apiUrl;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    @Resource
    private ScenicQueryTool scenicQueryTool;

    @Resource
    private ChatConversationService chatConversationService;

    @Resource
    private ChatMessageService chatMessageService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String systemPrompt;

    /**
     * 从 chat-prompt.md 加载系统提示词
     */
    private String getSystemPrompt() {
        if (systemPrompt != null) return systemPrompt;
        // 尝试从 classpath 读取（JAR 包内也支持）
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("chat-prompt.md")) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                systemPrompt = new String(bytes, StandardCharsets.UTF_8);
                log.info("✅ AI系统提示词已从classpath加载 ({}字符)", systemPrompt.length());
                return systemPrompt;
            }
        } catch (Exception e) {
            log.warn("⚠️ 从classpath加载失败", e);
        }
        // 备用：尝试从容器文件系统读取
        try {
            File file = new File("chat-prompt.md");
            if (file.exists()) {
                byte[] bytes = Files.readAllBytes(file.toPath());
                systemPrompt = new String(bytes, StandardCharsets.UTF_8);
                log.info("✅ AI系统提示词已从文件系统加载 ({}字符)", systemPrompt.length());
                return systemPrompt;
            }
        } catch (Exception e) {
            log.warn("⚠️ 从文件系统加载失败", e);
        }
        systemPrompt = "你是星火之旅旅游系统的AI助手，帮助用户解答问题、推荐景点、引导商品购买。回答简洁友好，给出具体操作步骤。";
        log.warn("⚠️ 使用默认提示词");
        return systemPrompt;
    }

    // ==================== 会话管理 API ====================

    @GetMapping("/conversations")
    public Result getConversations(
            @RequestParam Integer userId,
            @RequestParam(defaultValue = "user") String role) {
        return Result.success(chatConversationService.selectByUserId(userId, role));
    }

    @GetMapping("/conversation/{id}/messages")
    public Result getConversationMessages(@PathVariable Integer id) {
        return Result.success(chatMessageService.selectByConversationId(id));
    }

    @PostMapping("/conversation")
    public Result createConversation(@RequestBody ChatConversation conversation) {
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        chatConversationService.add(conversation);
        return Result.success(conversation);
    }

    @DeleteMapping("/conversation/{id}")
    public Result deleteConversation(@PathVariable Integer id) {
        chatConversationService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/conversation/{id}/title")
    public Result updateConversationTitle(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        ChatConversation conv = chatConversationService.selectById(id);
        if (conv == null) return Result.error("会话不存在");
        conv.setTitle(body.get("title"));
        chatConversationService.updateById(conv);
        return Result.success();
    }

    // ==================== 流式对话 ====================

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(
            @RequestParam String message,
            @RequestParam(defaultValue = "0") Integer conversationId,
            @RequestParam(defaultValue = "0") Integer userId,
            @RequestParam(defaultValue = "user") String role) {

        SseEmitter emitter = new SseEmitter(180_000L);

        Thread thread = new Thread(() -> {
            try {
                processStreamRequest(message, conversationId, userId, role, emitter);
            } catch (Exception e) {
                try {
                    log.error("处理流式请求失败", e);
                    emitter.send(SseEmitter.event().data("【系统错误】" + e.getMessage()).build());
                    emitter.complete();
                } catch (IOException ex) {
                    emitter.completeWithError(ex);
                }
            }
        });
        thread.start();
        return emitter;
    }

    /**
     * 构建含历史消息的 API 消息列表
     */
    private List<Map<String, Object>> buildApiMessages(Integer conversationId) {
        List<Map<String, Object>> apiMessages = new ArrayList<>();
        Map<String, Object> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", getSystemPrompt());
        apiMessages.add(systemMessage);

        if (conversationId != null && conversationId > 0) {
            List<ChatMessage> history = chatMessageService.selectByConversationId(conversationId);
            int startIdx = Math.max(0, history.size() - 20);
            for (int i = startIdx; i < history.size(); i++) {
                ChatMessage msg = history.get(i);
                Map<String, Object> msgMap = new HashMap<>();
                msgMap.put("role", msg.getRole());
                msgMap.put("content", msg.getContent());
                apiMessages.add(msgMap);
            }
        }
        return apiMessages;
    }

    private void processStreamRequest(String message, Integer conversationId,
                                      Integer userId, String role, SseEmitter emitter) {
        try {
            // 无 conversationId 则自动创建新会话
            if (conversationId == null || conversationId == 0) {
                ChatConversation conv = new ChatConversation();
                conv.setUserId(userId);
                conv.setRole(role);
                String title = message.length() > 50 ? message.substring(0, 50) + "..." : message;
                conv.setTitle(title);
                conv.setCreatedAt(LocalDateTime.now());
                conv.setUpdatedAt(LocalDateTime.now());
                chatConversationService.add(conv);
                conversationId = conv.getId();
                emitter.send(SseEmitter.event().name("conversationCreated").data(String.valueOf(conversationId)).build());
            }

            // 保存用户消息到 DB
            ChatMessage userMsg = new ChatMessage();
            userMsg.setConversationId(conversationId);
            userMsg.setRole("user");
            userMsg.setContent(message);
            chatMessageService.add(userMsg);

            // 构建 API 消息
            List<Map<String, Object>> apiMessages = buildApiMessages(conversationId);
            Map<String, Object> currentUserMsg = new HashMap<>();
            currentUserMsg.put("role", "user");
            currentUserMsg.put("content", message);
            apiMessages.add(currentUserMsg);

            // 第一次请求
            Map<String, Object> response = sendRequest(apiMessages, emitter);
            StringBuilder fullResponse = new StringBuilder();

            if (response.containsKey("toolCalls")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> toolCalls = (List<Map<String, Object>>) response.get("toolCalls");
                String assistantContent = (String) response.get("content");
                if (assistantContent != null) fullResponse.append(assistantContent);

                Map<String, Object> assistantMessage = new HashMap<>();
                assistantMessage.put("role", "assistant");
                if (assistantContent != null && !assistantContent.isEmpty()) {
                    assistantMessage.put("content", assistantContent);
                }
                List<Map<String, Object>> mergedToolCalls = mergeToolCalls(toolCalls);
                if (!mergedToolCalls.isEmpty()) {
                    assistantMessage.put("tool_calls", mergedToolCalls);
                }
                apiMessages.add(assistantMessage);

                for (Map<String, Object> toolCall : mergedToolCalls) {
                    String toolCallId = (String) toolCall.get("id");
                    @SuppressWarnings("unchecked")
                    Map<String, Object> func = (Map<String, Object>) toolCall.get("function");
                    String toolName = (String) func.get("name");
                    String toolArgs = (String) func.get("arguments");
                    String toolResult = executeTool(toolName, toolArgs);
                    emitter.send(SseEmitter.event().data("\n\n【正在查询景点信息...】\n\n").build());

                    Map<String, Object> toolMessage = new HashMap<>();
                    toolMessage.put("role", "tool");
                    toolMessage.put("content", toolResult);
                    toolMessage.put("tool_call_id", toolCallId);
                    apiMessages.add(toolMessage);
                }

                Map<String, Object> finalResponse = sendRequest(apiMessages, emitter);
                String finalContent = (String) finalResponse.get("content");
                if (finalContent != null) fullResponse.append(finalContent);
            } else {
                String content = (String) response.get("content");
                if (content != null) fullResponse.append(content);
            }

            // 保存 AI 回复到 DB
            if (fullResponse.length() > 0) {
                ChatMessage aiMsg = new ChatMessage();
                aiMsg.setConversationId(conversationId);
                aiMsg.setRole("assistant");
                aiMsg.setContent(fullResponse.toString());
                chatMessageService.add(aiMsg);
            }

            // 更新会话标题
            ChatConversation conv = chatConversationService.selectById(conversationId);
            if (conv != null) {
                String title = message.length() > 50 ? message.substring(0, 50) + "..." : message;
                conv.setTitle(title);
                chatConversationService.updateById(conv);
            }

            emitter.complete();

        } catch (Exception e) {
            log.error("处理流式请求时发生异常", e);
            try {
                emitter.send(SseEmitter.event().data("【错误】" + e.getMessage()).build());
                emitter.complete();
            } catch (IOException ex) {
                emitter.completeWithError(ex);
            }
        }
    }

    private List<Map<String, Object>> mergeToolCalls(List<Map<String, Object>> toolCalls) {
        Map<Integer, Map<String, Object>> mergedCalls = new HashMap<>();
        for (Map<String, Object> call : toolCalls) {
            Integer index = (Integer) call.get("index");
            if (index == null) continue;
            Map<String, Object> existing = mergedCalls.get(index);
            if (existing == null) {
                existing = new HashMap<>();
                existing.put("id", call.get("id"));
                existing.put("type", call.get("type"));
                Map<String, Object> function = new HashMap<>();
                function.put("name", "");
                function.put("arguments", "");
                existing.put("function", function);
                mergedCalls.put(index, existing);
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> deltaFunc = (Map<String, Object>) call.get("function");
            if (deltaFunc != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> existingFunc = (Map<String, Object>) existing.get("function");
                String name = (String) deltaFunc.get("name");
                if (name != null && !name.isEmpty()) existingFunc.put("name", name);
                String args = (String) deltaFunc.get("arguments");
                if (args != null) existingFunc.put("arguments", existingFunc.get("arguments") + args);
            }
        }
        return new ArrayList<>(mergedCalls.values());
    }

    private Map<String, Object> sendRequest(List<Map<String, Object>> apiMessages, SseEmitter emitter) throws IOException {
        HttpURLConnection connection = null;
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("stream", true);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);
            requestBody.put("messages", apiMessages);
            requestBody.put("tools", getTools());
            requestBody.put("tool_choice", "auto");

            URL url = URI.create(apiUrl).toURL();
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setDoOutput(true);
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);

            try (OutputStream os = connection.getOutputStream()) {
                os.write(objectMapper.writeValueAsString(requestBody).getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("API调用失败: HTTP " + responseCode + " - " + readErrorStream(connection));
            }
            return parseStreamResponse(connection, emitter);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private Map<String, Object> parseStreamResponse(HttpURLConnection connection, SseEmitter emitter) throws IOException {
        StringBuilder fullResponse = new StringBuilder();
        List<Map<String, Object>> toolCalls = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("data: ")) {
                    String data = line.substring(6);
                    if ("[DONE]".equals(data)) break;
                    try {
                        Map<String, Object> response = objectMapper.readValue(data, new TypeReference<Map<String, Object>>() {});
                        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                        if (choices != null && !choices.isEmpty()) {
                            Map<String, Object> delta = (Map<String, Object>) choices.get(0).get("delta");
                            String finishReason = (String) choices.get(0).get("finish_reason");
                            if (delta != null) {
                                List<Map<String, Object>> dtc = (List<Map<String, Object>>) delta.get("tool_calls");
                                if (dtc != null) {
                                    toolCalls.addAll(dtc);
                                    log.info("收到工具调用数据块: {} 个", dtc.size());
                                }
                                String content = (String) delta.get("content");
                                if (content != null && !content.isEmpty()) {
                                    fullResponse.append(content);
                                    emitter.send(SseEmitter.event().data(content).build());
                                }
                            }
                            if ("tool_calls".equals(finishReason)) {
                                log.info("流结束原因: tool_calls");
                            }
                        }
                    } catch (Exception ignored) {}
                }
            }
        }
        result.put("content", fullResponse.toString());
        if (!toolCalls.isEmpty()) {
            result.put("toolCalls", toolCalls);
            log.info("解析到 {} 个工具调用, 文本内容: {}字节", toolCalls.size(), fullResponse.length());
        }
        return result;
    }

    private String readErrorStream(HttpURLConnection connection) {
        try (InputStream es = connection.getErrorStream();
             BufferedReader br = new BufferedReader(new InputStreamReader(es, StandardCharsets.UTF_8))) {
            return br.lines().reduce("", (a, b) -> a + b);
        } catch (Exception e) {
            return "读取错误流失败";
        }
    }

    private String executeTool(String toolName, String argsJson) {
        log.info("执行工具: {} 参数: [{}]", toolName, argsJson != null ? argsJson : "null");
        try {
            if ("scenic_query".equals(toolName)) {
                ScenicQueryTool.Request req;
                try {
                    req = objectMapper.readValue(
                            argsJson != null && !argsJson.isEmpty() ? argsJson : "{}",
                            ScenicQueryTool.Request.class);
                } catch (Exception parseEx) {
                    log.warn("参数解析失败,使用空参数: {}", parseEx.getMessage());
                    req = new ScenicQueryTool.Request(null, null, null, null, 5);
                }
                String result = scenicQueryTool.apply(req);
                log.info("✅ 工具执行成功: {} ({}字节), 前100字符: {}", toolName, result.length(),
                        result.length() > 100 ? result.substring(0, 100) : result);
                return result;
            }
            return "未知工具: " + toolName;
        } catch (Exception e) {
            log.error("工具调用失败", e);
            try {
                String fallback = scenicQueryTool.apply(new ScenicQueryTool.Request(null, null, null, null, 5));
                log.info("✅ 工具降级查询成功 ({}字节)", fallback.length());
                return fallback;
            } catch (Exception ex) {
                log.error("工具降级也失败", ex);
                return "查询景点信息失败，请稍后重试。";
            }
        }
    }

    private List<Map<String, Object>> getTools() {
        List<Map<String, Object>> tools = new ArrayList<>();
        Map<String, Object> toolFunction = new HashMap<>();
        toolFunction.put("type", "function");
        Map<String, Object> function = new HashMap<>();
        function.put("name", "scenic_query");
        function.put("description", "查询旅游景点信息，可以按名称、主题、推荐状态筛选，支持排序和限制返回数量");

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("type", "object");
        Map<String, Object> properties = new HashMap<>();

        Map<String, Object> nameProp = new HashMap<>();
        nameProp.put("type", "string");
        nameProp.put("description", "景点名称，支持模糊搜索");
        properties.put("name", nameProp);

        Map<String, Object> themeIdProp = new HashMap<>();
        themeIdProp.put("type", "integer");
        themeIdProp.put("description", "主题类型ID");
        properties.put("themeId", themeIdProp);

        Map<String, Object> onlyRecommendProp = new HashMap<>();
        onlyRecommendProp.put("type", "boolean");
        onlyRecommendProp.put("description", "是否只查询推荐的景点");
        properties.put("onlyRecommend", onlyRecommendProp);

        Map<String, Object> orderByProp = new HashMap<>();
        orderByProp.put("type", "string");
        orderByProp.put("enum", Arrays.asList("rating", "visitCount", "name"));
        orderByProp.put("description", "排序方式：rating-按评分，visitCount-按访问量，name-按名称");
        properties.put("orderBy", orderByProp);

        Map<String, Object> limitProp = new HashMap<>();
        limitProp.put("type", "integer");
        limitProp.put("description", "返回结果数量限制，默认5");
        properties.put("limit", limitProp);

        parameters.put("properties", properties);
        function.put("parameters", parameters);
        toolFunction.put("function", function);
        tools.add(toolFunction);
        return tools;
    }

    @DeleteMapping("/history/{sessionId}")
    public void clearHistory(@PathVariable String sessionId) {
        // 保留旧端点兼容
    }
}