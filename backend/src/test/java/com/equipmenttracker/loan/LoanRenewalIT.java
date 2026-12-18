package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.equipmenttracker.equipment.EquipmentStatus;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class LoanRenewalIT {

    @Autowired
    private LoanService loanService;

    @Autowired
    private InMemoryEquipmentGateway equipmentGateway;

    @Autowired
    private InMemoryUserCategoryGateway userCategoryGateway;

    @Test
    void borrowerCanRenewActiveLoanOnceAndSecondRenewalIsRejected() {
        String equipmentId = "EQ-" + UUID.randomUUID();
        String borrowerId = "BORROWER-" + UUID.randomUUID();
        LocalDate initialDueDate = LocalDate.now().plusDays(7);

        equipmentGateway.register(equipmentId, EquipmentStatus.AVAILABLE);
        userCategoryGateway.register(borrowerId, UserCategory.STUDENT);

        LoanResponse created = loanService.createLoan(
                borrowerId, "BORROWER", new CreateLoanRequest(equipmentId, initialDueDate));

        LoanResponse renewed = loanService.renewLoan(created.loanId(), borrowerId, "BORROWER");

        assertThat(renewed.dueDate()).isEqualTo(initialDueDate.plusDays(7));
        assertThat(renewed.renewed()).isTrue();

        assertThatThrownBy(() -> loanService.renewLoan(created.loanId(), borrowerId, "BORROWER"))
                .isInstanceOf(LoanException.class)
                .satisfies(ex -> {
                    LoanException loanEx = (LoanException) ex;
                    assertThat(loanEx.getStatus()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(loanEx.getCode()).isEqualTo("NOT_RENEWABLE");
                });
    }
}