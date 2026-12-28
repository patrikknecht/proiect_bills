package ro.utilitybills.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.utilitybills.common.NotFoundException;
import ro.utilitybills.users.User;
import ro.utilitybills.users.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatMessageService {

    private final ChatMessageRepository repository;
    private final UserRepository userRepository;

    public List<ChatMessageResponse> findByUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtAscIdAsc(userId).stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    public ChatMessageResponse findById(Long id) {
        return ChatMessageResponse.from(getOrThrow(id));
    }

    @Transactional
    public ChatMessageResponse create(ChatMessageRequest request) {
        return save(request.userId(), ChatRole.USER, request.content());
    }

    /** O va folosi si agentul, cu ChatRole.ASSISTANT. */
    @Transactional
    public ChatMessageResponse save(Long userId, ChatRole role, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilizatorul " + userId + " nu exista"));
        ChatMessage entity = new ChatMessage();
        entity.setUser(user);
        entity.setRole(role);
        entity.setContent(content);
        return ChatMessageResponse.from(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    @Transactional
    public void deleteHistory(Long userId) {
        repository.deleteByUserId(userId);
    }

    private ChatMessage getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Mesajul " + id + " nu exista"));
    }
}