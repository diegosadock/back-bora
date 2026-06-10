package com.studyrats.infrastructure.security.token;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class InMemoryAccessTokenStore {

    private final Map<String, AccessTokenData> store = new ConcurrentHashMap<>();

    public void store(AccessTokenData tokenData) {
        store.put(tokenData.getToken(), tokenData);
    }

    public Optional<AccessTokenData> find(String token) {
        AccessTokenData tokenData = store.get(token);
        
        if (tokenData != null && tokenData.isExpired()) {
            store.remove(token);
            return Optional.empty();
        }
        
        return Optional.ofNullable(tokenData);
    }

    public void remove(String token) {
        store.remove(token);
    }

    public void removeByUserId(Long userId) {
        store.entrySet().removeIf(entry -> entry.getValue().getUserId().equals(userId));
    }
}
