package com.nexo_chain.modules.search.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.search.dto.GlobalSearchResultDTO;
import com.nexo_chain.modules.search.service.GlobalSearchService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Global Search", description = "Cross-entity search honoring the user's role and company scope.")
@RestController
@RequestMapping("/search")
@AllArgsConstructor
public class GlobalSearchController {

    private final GlobalSearchService globalSearchService;

    @GetMapping("/global")
    @Operation(summary = "Global search", description = "Global search. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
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
