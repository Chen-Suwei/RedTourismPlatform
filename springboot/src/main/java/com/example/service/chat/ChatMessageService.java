package com.example.service.chat;

import com.example.entity.chat.ChatMessage;
import com.example.mapper.chat.ChatMessageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageService {

    @Resource
    private ChatMessageMapper chatMessageMapper;

    public void add(ChatMessage message) {
        chatMessageMapper.insert(message);
    }

    public void deleteByConversationId(Integer conversationId) {
        chatMessageMapper.deleteByConversationId(conversationId);
    }

    public List<ChatMessage> selectByConversationId(Integer conversationId) {
        return chatMessageMapper.selectByConversationId(conversationId);
    }
}
