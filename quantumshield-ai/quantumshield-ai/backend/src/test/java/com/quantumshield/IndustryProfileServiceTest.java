package com.quantumshield;

import com.quantumshield.dto.IndustryProfileDtos.CreateRequest;
import com.quantumshield.repository.IndustryProfileRepository;
import com.quantumshield.repository.UserRepository;
import com.quantumshield.service.IndustryProfileService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.mock;

/** Unit test: priority weights must sum to ~1.0. */
class IndustryProfileServiceTest {

    private final IndustryProfileService service =
            new IndustryProfileService(mock(IndustryProfileRepository.class), mock(UserRepository.class));

    private CreateRequest req(String s, String sp, String sz, String lg) {
        return new CreateRequest("Test", "Banking",
                new BigDecimal(s), new BigDecimal(sp), new BigDecimal(sz), new BigDecimal(lg), null);
    }

    @Test
    void rejectsWeightsThatDoNotSumToOne() {
        assertThatThrownBy(() -> service.create(1L, req("0.5", "0.5", "0.5", "0.5")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sum to");
    }

    @Test
    void acceptsWeightsWithinTolerance() {
        // owner lookup is mocked to null -> ResourceNotFound, proving weight validation passed first
        assertThatThrownBy(() -> service.create(1L, req("0.25", "0.25", "0.25", "0.25")))
                .isNotInstanceOf(IllegalArgumentException.class);
    }
}
