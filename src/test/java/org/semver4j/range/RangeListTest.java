package org.semver4j.range;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RangeListTest {
    @ParameterizedTest
    @CsvSource({"* || 1.2.3, true", "1.2.3 || *, true", "* <2.0.0 || 3.0.0, false", "1.2.3 || 3.0.0, false"})
    void shouldRequireOneUnrestrictedAlternative(String expression, boolean expected) {
        // given
        RangeList rangeList = RangeListFactory.create(expression, true);

        // when
        boolean satisfiedByAny = rangeList.isSatisfiedByAny();

        // then
        assertThat(satisfiedByAny).isEqualTo(expected);
    }

    @Test
    void shouldTreatAnEmptyRangeListAsUnrestricted() {
        // given
        RangeList rangeList = new RangeList(false);

        // when
        boolean satisfiedByAny = rangeList.isSatisfiedByAny();

        // then
        assertThat(satisfiedByAny).isTrue();
    }

    @Test
    void shouldHaveHumanReadableToString() {
        // given
        RangeList rangeList = RangeListFactory.create("<=2.6.8 || >=3.0.0 <=3.0.1");

        // when
        String string = rangeList.toString();

        // then
        assertThat(string).isEqualTo("<=2.6.8 or (>=3.0.0 and <=3.0.1)");
    }

    @Test
    void shouldOmitOuterParentheses() {
        // given
        RangeList rangeList = RangeListFactory.create(">=3.0.0 <=3.0.1");

        // when
        String string = rangeList.toString();

        // then
        assertThat(string).isEqualTo(">=3.0.0 and <=3.0.1");
    }
}
