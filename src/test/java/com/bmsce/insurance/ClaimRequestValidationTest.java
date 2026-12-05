package com.bmsce.insurance;

import com.bmsce.insurance.dto.ClaimDto.SubmitClaimRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaimRequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void rejectsIncidentDatesInTheFutureWithAHelpfulMessage() {
        SubmitClaimRequest request = new SubmitClaimRequest();
        request.setPolicyId(1L);
        request.setIncidentDate(LocalDate.now().plusDays(1));
        request.setIncidentDescription("Test future incident");
        request.setRequestedAmount(new BigDecimal("1000"));

        assertTrue(validator.validate(request).stream().anyMatch(error ->
                error.getPropertyPath().toString().equals("incidentDate")
                        && error.getMessage().equals("Incident date cannot be in the future")));
    }
}
