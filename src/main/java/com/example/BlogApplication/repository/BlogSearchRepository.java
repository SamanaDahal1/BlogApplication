package com.example.BlogApplication.repository;

import com.example.BlogApplication.document.BlogDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface BlogSearchRepository extends ElasticsearchRepository<BlogDocument,String> {
}
