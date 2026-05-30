package com.example.service.chat;

import com.example.entity.chat.ChatConversation;
import com.example.mapper.chat.ChatConversationMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatConversationService {

    @Resource
    private ChatConversationMapper chatConversationMapper;

    public void add(ChatConversation conversation) {
        chatConversationMapper.insert(conversation);
    }

    public void deleteById(Integer id) {
        chatConversationMapper.deleteById(id);
    }

    public void updateById(ChatConversation conversation) {
        conversation.setUpdatedAt(LocalDateTime.now());
        chatConversationMapper.updateById(conversation);
    }

    public ChatConversation selectById(Integer id) {
        return chatConversationMapper.selectById(id);
    }

    public List<ChatConversation> selectByUserId(Integer userId, String role) {
        ChatConversation params = new ChatConversation();
        params.setUserId(userId);
        params.setRole(role);
        return chatConversationMapper.selectAll(params);
    }
}
