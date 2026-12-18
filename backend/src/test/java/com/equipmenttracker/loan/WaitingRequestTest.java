package com.equipmenttracker.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class WaitingRequestTest {

    @Test
    void constructor_initializesOpenWaitingRequest() {
        WaitingRequest request = new WaitingRequest("EQ-1", "BORROWER-2");

        assertThat(request.getWaitingRequestId()).isNotBlank();
        assertThat(request.getEquipmentId()).isEqualTo("EQ-1");
        assertThat(request.getBorrowerId()).isEqualTo("BORROWER-2");
        assertThat(request.getStatus()).isEqualTo(WaitingRequestStatus.OPEN);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructor_rejectsBlankEquipmentId(String equipmentId) {
        assertThatThrownBy(() -> new WaitingRequest(equipmentId, "BORROWER-2"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructor_rejectsBlankBorrowerId(String borrowerId) {
        assertThatThrownBy(() -> new WaitingRequest("EQ-1", borrowerId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void close_transitionsOpenToClosedAndIsIdempotent() {
        WaitingRequest request = new WaitingRequest("EQ-1", "BORROWER-2");

        request.close();
        assertThat(request.getStatus()).isEqualTo(WaitingRequestStatus.CLOSED);

        request.close();
        assertThat(request.getStatus()).isEqualTo(WaitingRequestStatus.CLOSED);
    }
}