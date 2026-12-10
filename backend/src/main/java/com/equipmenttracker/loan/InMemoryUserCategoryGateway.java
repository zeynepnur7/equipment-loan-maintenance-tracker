package com.equipmenttracker.loan;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryUserCategoryGateway implements UserCategoryGateway {

    private final Map<String, UserCategory> categories = new ConcurrentHashMap<>();

    public void register(String userId, UserCategory category) {
        categories.put(userId, category);
    }

    public void clear() {
        categories.clear();
    }

    @Override
    public UserCategory findCategoryByUserId(String userId) {
        return categories.getOrDefault(userId, UserCategory.STUDENT);
    }
}