package com.example.mapper.chat;

import com.example.entity.chat.ChatMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    int insert(ChatMessage message);

    int deleteByConversationId(Integer conversationId);

    ChatMessage selectById(Integer id);

    List<ChatMessage> selectByConversationId(@Param("conversationId") Integer conversationId);
}
