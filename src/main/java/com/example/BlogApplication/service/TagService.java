package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.TagRequest;
import com.example.BlogApplication.dto.TagResponse;
import com.example.BlogApplication.entity.Tag;
import com.example.BlogApplication.exception.CategoryInUseException;
import com.example.BlogApplication.exception.DuplicateNameException;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.exception.TagsInUseException;
import com.example.BlogApplication.repository.BlogRepository;
import com.example.BlogApplication.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class TagService {
    private final BlogRepository blogRepository;
    private final TagRepository tagRepository;
    private Tag tag(Long id){
        return tagRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Tag not found: "+id));
    }
    private TagResponse response(Tag tag) {
        TagResponse tagResponse = new TagResponse();
        tagResponse.setId(tag.getId());
        tagResponse.setName(tag.getName());
        return tagResponse;
    }
    public TagResponse createTag(TagRequest request){
        if(tagRepository.existsByName(request.getName())){
            throw new DuplicateNameException("Tag already exists");
        }
        Tag tag = new Tag();
        tag.setName(request.getName());
        Tag tags= tagRepository.save(tag);
        return response(tags);
    }
    public Page<TagResponse> getAllTags( Pageable pageable){
        Page<Tag> tagPage = tagRepository.findAll(pageable);
        return tagPage.map(this::response);
    }
    public TagResponse updateTag(Long id,TagRequest request){
        Tag tag = tag(id);
        if(!tag.getName().equalsIgnoreCase(request.getName())&& tagRepository.existsByName(request.getName())){
            throw new DuplicateNameException("tag already exists");
        }
        tag.setName(request.getName());
        Tag tags= tagRepository.save(tag);
        return response(tags);
    }
    public void deleteTag(Long id){
        Tag tag = tag(id);
        if (blogRepository.existsByTags_Id(id)) {
            throw new TagsInUseException("Cannot delete tag because it is assigned to blogs");
        }

        tagRepository.delete(tag);
    }
}
