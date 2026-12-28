package ro.utilitybills.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChatMessageRequest(
        @NotNull Long userId,
        @NotBlank @Size(max = 4000) String content
) {
}