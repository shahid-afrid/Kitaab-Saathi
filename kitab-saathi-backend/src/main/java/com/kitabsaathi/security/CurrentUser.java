package com.kitabsaathi.security;

public record CurrentUser(long id, String name, String email, String role) {}
