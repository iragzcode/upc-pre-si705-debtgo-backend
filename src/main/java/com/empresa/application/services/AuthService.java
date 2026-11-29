package com.empresa.application.services;

import com.empresa.interfaces.dto.auth.AuthResponseDTO;
import com.empresa.interfaces.dto.auth.SignInRequestDTO;
import com.empresa.interfaces.dto.auth.SignUpRequestDTO;

public interface AuthService {
    AuthResponseDTO signIn(SignInRequestDTO request);
    AuthResponseDTO signUp(SignUpRequestDTO request);
}
