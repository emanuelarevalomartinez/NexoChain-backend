package com.nexo_chain.modules.users.service;

import com.nexo_chain.modules.auth.dto.LoginResponseDTO;
import com.nexo_chain.modules.auth.dto.LoginUserDTO;
import com.nexo_chain.modules.auth.dto.RegisterUserDTO;
import com.nexo_chain.modules.users.dto.*;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.shared.response.PageResponse;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface UserService {

    void registerUser(RegisterUserDTO registerUserDTO );
    LoginResponseDTO loginUser(LoginUserDTO loginUserDTO);
    UserResponseDTO createUser(CreateUserDTO createUserDTO);
    UserResponseDTO updateUser(UUID id, UpdateUserDTO updateUserDTO);
    PageResponse<UserResponseDTO> findAllUsers(int page, int size);
    PageResponse<UserResponseDTO> searchUsers(UserSearchParams params);
    UserResponseDTO findUserById(UUID id);
    UserEntity findUserByUsername(String username);
    UserResponseDTO findUserByEmail(String email);
    void deleteUser(UUID id);
    UserEntity findUserEntityById(UUID id);
    UserEntity findUserEntityByEmail(String email);

    UserResponseDTO uploadUserImage(UUID id, MultipartFile file);
    UserResponseDTO deleteUserImage(UUID id);
    Resource loadUserImage(UUID id);

}
