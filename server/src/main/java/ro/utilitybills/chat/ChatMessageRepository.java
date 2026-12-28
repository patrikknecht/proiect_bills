package ro.utilitybills.chat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // si dupa id, pentru mesajele salvate in aceeasi secunda
    List<ChatMessage> findByUserIdOrderByCreatedAtAscIdAsc(Long userId);

    void deleteByUserId(Long userId);
}