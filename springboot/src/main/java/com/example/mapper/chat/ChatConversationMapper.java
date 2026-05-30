package com.example.mapper.chat;

import com.example.entity.chat.ChatConversation;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ChatConversationMapper {

    int insert(ChatConversation conversation);

    int deleteById(Integer id);

    int updateById(ChatConversation conversation);

    ChatConversation selectById(Integer id);

    List<ChatConversation> selectAll(ChatConversation conversation);
}
