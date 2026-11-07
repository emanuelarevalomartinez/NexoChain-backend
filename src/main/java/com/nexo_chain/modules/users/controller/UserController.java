package com.nexo_chain.modules.users.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.users.dto.*;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import com.nexo_chain.modules.users.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Tag(name = "Users", description = "User administration, search, and profile images.")
@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create user", description = "Create user. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<UserResponseDTO>> createPatient(@Valid @RequestBody CreateUserDTO createUserDTO) {

        UserResponseDTO user = userService.createUser(createUserDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created user",
                user
        );
    }


    @GetMapping("/username/{username}")
    @Operation(summary = "Get user by username", description = "Get user by username. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserEntity>> findUserByUsername(@PathVariable String username) {

        UserEntity user = this.userService.findUserByUsername(username);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                user
        );
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email", description = "Get user by email. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserResponseDTO>> findUserByEmail(@PathVariable String email) {

        UserResponseDTO user = this.userService.findUserByEmail(email);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                user
        );
    }

    @GetMapping
    @Operation(summary = "List users", description = "List users. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> findAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<UserResponseDTO> users = userService.findAllUsers(page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                users
        );
    }

    @GetMapping("/search")
    @Operation(summary = "Search users", description = "Search users. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> searchUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm
    ) {

        UserSearchParams params = new UserSearchParams(page, size, ascending, searchTerm);
        PageResponse<UserResponseDTO> users = userService.searchUsers(params);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                users
        );
    }

    @GetMapping("{id}/image")
    @Operation(summary = "Get user image", description = "Get user image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<Resource> findUserImage(@PathVariable UUID id) {

        Resource image = userService.loadUserImage(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(image)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping(value = "{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload user image", description = "Upload user image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserResponseDTO>> uploadUserImage(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file
    ) {

        UserResponseDTO user = userService.uploadUserImage(id, file);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "User image uploaded successfully",
                user
        );
    }

    @DeleteMapping("{id}/image")
    @Operation(summary = "Delete user image", description = "Delete user image. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserResponseDTO>> deleteUserImage(@PathVariable UUID id) {

        UserResponseDTO user = userService.deleteUserImage(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "User image deleted successfully",
                user
        );
    }

    @GetMapping("{id}")
    @Operation(summary = "Get user by ID", description = "Get user by ID. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserResponseDTO>> findUserById(@PathVariable UUID id) {

        UserResponseDTO user = userService.findUserById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                user
        );
    }

    @PutMapping("{id}")
    @Operation(summary = "Update user", description = "Update user. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserDTO updateUserDTO) {

        UserResponseDTO userUpdate = this.userService.updateUser(id, updateUserDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "User updated successfully",
                userUpdate
        );
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete user", description = "Delete user. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<Boolean>> deleteUserById(@PathVariable UUID id) {

        this.userService.deleteUser(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete user",
                null
        );
    }

}
