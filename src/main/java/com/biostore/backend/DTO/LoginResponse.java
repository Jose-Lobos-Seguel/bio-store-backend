package com.biostore.backend.DTO;

public record LoginResponse(String token, Integer id, String nombre, String email, Integer rol, String nombreRol) {}