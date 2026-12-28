package ro.utilitybills.chat;

import java.time.LocalDateTime;

public record ChatMessageResponse(
        Long id,
        Long userId,
        ChatRole role,
        String content,
        LocalDateTime createdAt
) {
    public static ChatMessageResponse from(ChatMessage entity) {
        return new ChatMessageResponse(
                entity.getId(),
                entity.getUser().getId(),
                entity.getRole(),
                entity.getContent(),
                entity.getCreatedAt()
        );
    }
}