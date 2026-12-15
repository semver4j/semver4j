package org.semver4j.range;

import static org.assertj.core.api.Assertions.assertThat;
import static org.semver4j.range.RangeExpression.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.semver4j.Semver;

class RangeExpressionTest {
    @Test
    void shouldHandleRangeWithOneExpression() {
        // given
        RangeExpression rangeExpressions = eq("1.0.0");

        // when
        RangeList rangeList = rangeExpressions.get();

        // then
        assertThat(rangeList.toString()).hasToString("=1.0.0");
    }

    @Test
    void shouldComplexRangeExpression() {
        // given
        RangeExpression rangeExpressions = eq("1.0.0")
                .and(eq("2.0.0")
                        .and(eq("3.0.0"))
                        .or(eq("4.0.0").and(eq("5.0.0")))
                        .or(eq("6.0.0")))
                .and(less("7.0.0"))
                .and(eq("8.0.0"))
                .or(less("9.0.0"));

        // when
        RangeList rangeList = rangeExpressions.get();

        // then
        assertThat(rangeList.toString())
                .hasToString("(=1.0.0 and =2.0.0 and =3.0.0 and <7.0.0 and =8.0.0) or "
                        + "(=1.0.0 and =4.0.0 and =5.0.0 and <7.0.0 and =8.0.0) or "
                        + "(=1.0.0 and =6.0.0 and <7.0.0 and =8.0.0) or <9.0.0");
    }

    @Test
    void shouldAndExpressionWithEveryPartOfOrExpression() {
        // given
        RangeExpression rangeExpression =
                greaterOrEqual("1.0.0").and(less("2.0.0")).and(less("1.5.0").or(greaterOrEqual("1.6.0")));

        // when
        RangeList rangeList = rangeExpression.get();

        // then
        assertThat(rangeList.toString())
                .hasToString("(>=1.0.0 and <2.0.0 and <1.5.0) or (>=1.0.0 and <2.0.0 and >=1.6.0)");
    }

    @Test
    void shouldAndNextExpressionWithEveryPartOfOrExpression() {
        // given
        RangeExpression rangeExpression = greaterOrEqual("1.0.0")
                .and(less("1.5.0").or(greaterOrEqual("1.6.0")))
                .and(less("2.0.0"))
                .or(eq("3.0.0"));

        // when
        RangeList rangeList = rangeExpression.get();

        // then
        assertThat(rangeList.toString())
                .hasToString("(>=1.0.0 and <1.5.0 and <2.0.0) or (>=1.0.0 and >=1.6.0 and <2.0.0) or =3.0.0");
    }

    @ParameterizedTest
    @CsvSource({"0.5.0, false", "1.2.0, true", "1.5.3, false", "1.7.0, true", "2.5.0, false"})
    void shouldSatisfyBothSidesOfAndWithOrExpression(String version, boolean expected) {
        // given
        RangeExpression rangeExpression =
                greaterOrEqual("1.0.0").and(less("2.0.0")).and(less("1.5.0").or(greaterOrEqual("1.6.0")));

        // when
        boolean satisfies = new Semver(version).satisfies(rangeExpression);

        // then
        assertThat(satisfies).isEqualTo(expected);
    }

    @Test
    void shouldKeepArgumentExpressionUnchanged() {
        // given
        RangeExpression lower = greaterOrEqual("1.0.0");
        RangeExpression rangeExpression = less("2.0.0").and(lower);

        // when
        lower.and(less("1.5.0"));

        // then
        assertThat(lower.get().toString()).hasToString(">=1.0.0 and <1.5.0");
        assertThat(rangeExpression.get().toString()).hasToString("<2.0.0 and >=1.0.0");
    }

    @Test
    void shouldGenerateEqualExpression() {
        // when
        RangeExpression rangeExpression = eq("1.0.0");

        // then
        assertThat(rangeExpression.get().toString()).hasToString("=1.0.0");
    }

    @Test
    void shouldGenerateGreaterExpression() {
        // when
        RangeExpression rangeExpression = greater("1.0.0");

        // then
        assertThat(rangeExpression.get().toString()).hasToString(">1.0.0");
    }

    @Test
    void shouldGenerateGreaterOrEqualExpression() {
        // when
        RangeExpression rangeExpression = greaterOrEqual("1.0.0");

        // then
        assertThat(rangeExpression.get().toString()).hasToString(">=1.0.0");
    }

    @Test
    void shouldGenerateLessExpression() {
        // when
        RangeExpression rangeExpression = less("1.0.0");

        // then
        assertThat(rangeExpression.get().toString()).hasToString("<1.0.0");
    }

    @Test
    void shouldGenerateLessOrEqualExpression() {
        // when
        RangeExpression rangeExpression = lessOrEqual("1.0.0");

        // then
        assertThat(rangeExpression.get().toString()).hasToString("<=1.0.0");
    }
}
