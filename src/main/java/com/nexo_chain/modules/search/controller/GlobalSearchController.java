package com.nexo_chain.modules.search.controller;

import com.nexo_chain.modules.search.dto.GlobalSearchResultDTO;
import com.nexo_chain.modules.search.service.GlobalSearchService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
@AllArgsConstructor
public class GlobalSearchController {

    private final GlobalSearchService globalSearchService;

    @GetMapping("/global")
    public ResponseEntity<ApiResponse<List<GlobalSearchResultDTO>>> globalSearch(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String term,
            @RequestParam(defaultValue = "20") int limit
    ) {

        String search = (q != null && !q.isBlank()) ? q : term;

        List<GlobalSearchResultDTO> results = globalSearchService.search(search, limit);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, results);
    }
}
