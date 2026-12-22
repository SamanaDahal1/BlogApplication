package com.example.BlogApplication.dto.v2;

import com.example.BlogApplication.entity.BlogStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class BlogRequestV2 {
        @NotBlank
        @Size(max=150)
        private String blogTitle;
        @NotBlank
        private String content;
        private String category;
        private BlogStatus blogStatus;
        private Set<UUID> tagIds = new HashSet<>();
}
