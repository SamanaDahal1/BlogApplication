package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.dto.BlogResponse;
import com.example.BlogApplication.dto.TagResponse;
import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.entity.Category;
import com.example.BlogApplication.entity.Tag;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.repository.BlogRepository;
import com.example.BlogApplication.repository.CategoryRepository;
import com.example.BlogApplication.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    private Blog findById(Long id){
       return blogRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found: " + id));
    }
    private Category getCategoriesName (String name){
        return categoryRepository.findByName(name).orElseThrow(()->new ResourceNotFoundException("Category not found: "+ name));
    }

    private Set<Tag> getTag(Set<Long> tagId){
        Set<Tag> tags = new HashSet<>();
        for(Long id : tagId){
            tags.add(tagRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Tag not found: "+tagId)));

        }
       return tags;
    }

    public BlogResponse createBlog(BlogRequest request){
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setAuthor(request.getAuthor());
        blog.setContent(request.getContent());
        Category category = getCategoriesName(request.getCategory());
        blog.setCategory(category);
        if(request.getBlogStatus()==null){
            blog.setBlogStatus(BlogStatus.DRAFT);
        }
        else {
            blog.setBlogStatus(request.getBlogStatus());
        }
        blog.setTags(getTag(request.getTagIds()));
        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
    }
    public Page<BlogResponse> getALlBlogsSort(Pageable pageable){
        Page<Blog> blog = blogRepository.findAll(pageable);
        return blog.map(this::response);
    }

    public BlogResponse getBlogById(Long id)  {
        Blog blog = findById(id);
        blog.setViews(blog.getViews()+1);
        Blog blog1 = blogRepository.save(blog);

        return  response(blog1);
    }
    public BlogResponse updateBlog(Long id ,BlogRequest blogRequest)  {
        Blog blog = findById(id);
        blog.setTitle(blogRequest.getTitle());
        blog.setAuthor(blogRequest.getAuthor());
        blog.setContent(blogRequest.getContent());
        Category category = getCategoriesName(blogRequest.getCategory());
        blog.setCategory(category);
        if(blogRequest.getBlogStatus()!=null){
            blog.setBlogStatus(blogRequest.getBlogStatus());
        }
        blog.setTags(getTag(blogRequest.getTagIds()));
        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
    }
    public void deleteBlog(Long id){
        Blog blog = findById(id);
        blogRepository.delete(blog);
    }
    public BlogResponse markFavBlogs (Long id){
        Blog blog = findById(id);
        blog.setFav(true);
        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
    }
    public BlogResponse removeFromFav(Long id){
        Blog blog = findById(id);
        blog.setFav(false);
        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
    }
    public Page<BlogResponse> searchBlogs (String keyword,Pageable pageable){
        Page<Blog> blog= blogRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword,keyword,keyword,pageable);
        return blog.map(this::response) ;
    }
    public Page<BlogResponse> paginationGetFav (Pageable pageable){
        Page<Blog> blog = blogRepository.findByFavTrue(pageable);
        return blog.map(this::response);
    }
    public BlogResponse response (Blog blog){
        BlogResponse blogResponse = new BlogResponse();
        blogResponse.setId(blog.getId());
        blogResponse.setTitle(blog.getTitle());
        blogResponse.setAuthor(blog.getAuthor());
        blogResponse.setContent(blog.getContent());
        blogResponse.setCreatedAt(blog.getCreatedAt());
        blogResponse.setFav(blog.isFav());
        blogResponse.setCategory(blog.getCategory().getName());
        blogResponse.setViews(blog.getViews());
        blogResponse.setBlogStatus(blog.getBlogStatus());
        blogResponse.setLikes(blog.getLikes());
        blogResponse.setTags(blog.getTags()
                        .stream()
                        .map(tag -> {
            TagResponse tagRes = new TagResponse();
            tagRes.setId(tag.getId());
            tagRes.setName(tag.getName());
            return tagRes;
        })
                        .collect(Collectors.toSet()
                        ));
        return blogResponse;
    }
    public Page<BlogResponse> getByCategory(String name,Pageable pageable){
        Page<Blog> blog = blogRepository.findByCategoryName(name ,pageable);
        return blog.map(this::response);
    }
     public Page<BlogResponse> getByStatus(BlogStatus blogStatus,Pageable pageable){
        Page<Blog> blog = blogRepository.findByBlogStatus(blogStatus,pageable);
        return blog.map(this::response);
     }
     public BlogResponse likeBlog(Long id){
        Blog blog = findById(id);
        blog.setLikes(blog.getLikes()+1);
        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
     }
    public BlogResponse unlikeBlog(Long id){
        Blog blog = findById(id);
        if(blog.getLikes()>0){
            blog.setLikes(blog.getLikes()-1);
        }

        Blog blog1 = blogRepository.save(blog);
        return response(blog1);
    }
    public Page<BlogResponse> getByTag(String tagName,Pageable pageable){
        Page<Blog> tag = blogRepository.findByTags_Name(tagName,pageable);
        return tag.map(this::response);
    }


}
