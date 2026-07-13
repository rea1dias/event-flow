package com.disa.controller;

import com.disa.eventflow.auth.api.AuthUserApi;
import com.disa.eventflow.auth.model.AuthResponse;
import com.disa.eventflow.auth.model.LoginRequest;
import com.disa.eventflow.auth.model.RegisterRequest;
import com.disa.eventflow.auth.model.UpdateRequest;
import com.disa.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthUserApi {

    private final AuthService service;

    @Override
    public ResponseEntity<AuthResponse> login(LoginRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.login(request));
    }

    @Override
    public ResponseEntity<AuthResponse> registration(RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @Override
    public ResponseEntity<Void> update(UpdateRequest request) {
        service.update(request);
        return ResponseEntity.noContent().build();
    }
}
