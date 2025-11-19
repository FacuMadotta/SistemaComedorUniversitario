package ar.uba.fi.ingsoft1.product_example.promotions.evaluators;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidConditionProductIdExceptionTest {

    @Test
    void constructor_storesMessage() {
        InvalidConditionProductIdException ex =
                new InvalidConditionProductIdException("Invalid product id");

        assertThat(ex.getMessage()).contains("Invalid product id");
    }
}
