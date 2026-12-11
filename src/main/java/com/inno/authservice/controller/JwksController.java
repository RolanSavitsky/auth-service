package com.inno.authservice.controller;

import com.inno.authservice.security.RsaKeyProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class JwksController {

    private final RsaKeyProvider keys;

    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> jwks(){
        return keys.publicJwkSet().toJSONObject();
    }
}
