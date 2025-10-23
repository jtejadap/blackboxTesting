package com.blackbox.blackboxTesting.service;

import com.blackbox.blackboxTesting.dto.UserRegistrationRequest;
import com.blackbox.blackboxTesting.dto.UserRegistrationResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {
    
    // Simulación de base de datos en memoria
    private final Map<String, UserRegistrationResponse> users = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);
    
    public UserRegistrationResponse registerUser(UserRegistrationRequest request) {
        // Verificar si el email ya existe
        if (users.containsKey(request.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, 
                "Email ya registrado en el sistema"
            );
        }
        
        // Crear respuesta
        UserRegistrationResponse response = UserRegistrationResponse.builder()
                .id(idCounter.getAndIncrement())
                .username(request.getUsername())
                .email(request.getEmail())
                .age(request.getAge())
                .message("Usuario registrado exitosamente")
                .build();
        
        // Guardar en "base de datos"
        users.put(request.getEmail(), response);
        
        return response;
    }
}
