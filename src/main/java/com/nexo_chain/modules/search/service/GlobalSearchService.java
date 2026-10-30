package com.nexo_chain.modules.search.service;

import com.nexo_chain.modules.search.dto.GlobalSearchResultDTO;

import java.util.List;

public interface GlobalSearchService {

    List<GlobalSearchResultDTO> search(String term, int limit);
}
