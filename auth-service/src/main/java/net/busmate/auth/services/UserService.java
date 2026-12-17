package net.busmate.auth.services;


import jakarta.servlet.http.HttpServletResponse;
import net.busmate.auth.DTO.UserRequestDTO;
import net.busmate.auth.DTO.UserResponseDTO;
import net.busmate.auth.entites.User;
import org.modelmapper.ValidationException;

import java.io.IOException;
import java.util.Map;

public interface UserService {
    UserResponseDTO getUserById(String id);
    UserResponseDTO getUserByEmail(String email);
    UserResponseDTO saveUser(User user);
    boolean verifyPassword(String email, String password);
    UserResponseDTO resetPassword(Map<String, String> request) throws ValidationException;
    void generateAndSendOtp(String email, String purpose);
    boolean verifyOtp(UserRequestDTO userRequest) throws IOException;
    void refresh(String rt, HttpServletResponse resp);
    void generateAndSetTokens(HttpServletResponse resp, String email);
    void registerUser(UserRequestDTO userRequestDTO);
}
