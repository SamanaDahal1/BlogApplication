package com.example.BlogApplication.dto.v2;

import com.example.BlogApplication.dto.TagResponse;
import com.example.BlogApplication.entity.BlogStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class BlogResponseV2 {
    private UUID blogId;
    private String blogTitle;
    private String authorName;
    private String content;
    private LocalDateTime createdAt;
    private boolean fav = false;
    private Long favCount;
    private String category;
    private Long views;
    private BlogStatus blogStatus;
    private Long likes;
    private boolean liked;
    private Set<TagResponse> tags = new HashSet<>();
    private String coverImagePath;

}
