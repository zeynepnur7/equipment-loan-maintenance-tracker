package com.equipmenttracker.loan;

import com.equipmenttracker.security.AuthenticationRoles;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans/overdue")
public class OverdueController {

    private final OverdueService service;

    public OverdueController(OverdueService service) {
        this.service = service;
    }

    @GetMapping
    public List<OverdueLoanResponse> getOverdueLoans(
            Authentication authentication) {

        return service.getOverdueLoanDetails(
                AuthenticationRoles.getRole(authentication));
    }
}
