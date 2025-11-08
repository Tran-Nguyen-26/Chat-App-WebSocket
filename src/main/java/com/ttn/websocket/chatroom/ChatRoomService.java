package com.ttn.websocket.chatroom;

import java.util.Optional;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatRoomService {

  private final ChatRoomRepository chatRoomRepository;

  public Optional<String> getChatRoomId(String senderId, String recipientId, boolean createNewRoomIfNotExists) {
    return chatRoomRepository.findBySenderIdAndRecipientId(senderId, recipientId)
      .map(ChatRoom::getChatId)
      .or(() -> createNewRoomIfNotExists
        ? Optional.of(createChatId(senderId, recipientId))
        : Optional.empty());
  }

  private String createChatId(String senderId, String recipientId) {
    var chatId = String.format("%s_%s", senderId, recipientId);

    ChatRoom senderRecipient = ChatRoom.builder()
      .chatId(chatId)
      .senderId(senderId)
      .recipientId(recipientId)
      .build();
    
    ChatRoom recipientSender = ChatRoom.builder()
      .chatId(chatId)
      .senderId(recipientId)
      .recipientId(senderId)
      .build();
    
    chatRoomRepository.save(senderRecipient);
    chatRoomRepository.save(recipientSender);
    return chatId;
  }
}
