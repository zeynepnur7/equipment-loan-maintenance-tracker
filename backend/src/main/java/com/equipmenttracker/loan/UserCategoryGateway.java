package com.equipmenttracker.loan;

public interface UserCategoryGateway {
    UserCategory findCategoryByUserId(String userId);
}