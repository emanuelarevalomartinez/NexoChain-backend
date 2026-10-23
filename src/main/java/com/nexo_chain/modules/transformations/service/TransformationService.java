package com.nexo_chain.modules.transformations.service;

import com.nexo_chain.modules.transformations.dto.CreateTransformationDTO;
import com.nexo_chain.modules.transformations.dto.TransformationInputResponseDTO;
import com.nexo_chain.modules.transformations.dto.TransformationOutputResponseDTO;
import com.nexo_chain.modules.transformations.dto.TransformationResponseDTO;
import com.nexo_chain.modules.transformations.dto.TransformationSearchParams;
import com.nexo_chain.shared.response.PageResponse;

import java.util.List;
import java.util.UUID;

public interface TransformationService {

    TransformationResponseDTO createTransformation(CreateTransformationDTO createTransformationDTO);

    TransformationResponseDTO cancelTransformation(UUID id);

    TransformationResponseDTO findTransformationById(UUID id);

    List<TransformationInputResponseDTO> findInputs(UUID transformationId);

    List<TransformationOutputResponseDTO> findOutputs(UUID transformationId);

    PageResponse<TransformationResponseDTO> findAllTransformations(int page, int size);

    PageResponse<TransformationResponseDTO> searchTransformations(TransformationSearchParams params);
}
