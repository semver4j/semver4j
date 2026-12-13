package org.semver4j.range;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.semver4j.Semver.ZERO;
import static org.semver4j.range.Range.RangeOperator.GTE;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.semver4j.Semver;
import org.semver4j.processor.IvyProcessor;
import org.semver4j.processor.XRangeProcessor;

class RangeListFactoryTest {
    @Test
    void shouldCreateRangesListThatSatisfiesAny() {
        // given
        RangeList rangeList = RangeListFactory.create("*");

        // when/then
        assertThat(rangeList.isSatisfiedByAny()).isTrue();
        assertThat(rangeList.get()).isEqualTo(singletonList(singletonList(new Range(ZERO, GTE))));
    }

    @Test
    void shouldCreateRangesListIncludingPreReleasesThatSatisfiesAny() {
        // given
        RangeList rangeList = RangeListFactory.create("*", true);

        // when/then
        assertThat(rangeList.isSatisfiedByAny()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"=1.2", "1.2"})
    void shouldBuildRangeListFromExactVersion(String range) {
        // given
        RangeList rangeList = RangeListFactory.create(range);
        Semver semver = new Semver("1.2.0");

        // when
        boolean satisfiedBy = rangeList.isSatisfiedBy(semver);

        // then
        assertThat(satisfiedBy).isTrue();
    }

    @Test
    void shouldStripWhitespacesBetweenRangeOperator() {
        // given
        RangeList rangeList = RangeListFactory.create("<=   2.6.8 ||    >= 3.0.0 <= 3.0.1 || >5.0.0");

        // when
        String range = rangeList.toString();

        // then
        assertThat(range).isEqualTo("<=2.6.8 or (>=3.0.0 and <=3.0.1) or >5.0.0");
    }

    @Test
    void shouldCorrectParseCaretRangesWithSpace() {
        // given
        RangeList rangeList = RangeListFactory.create("^14.14.20 || ^16.0.0");

        // when
        String range = rangeList.toString();

        // then
        assertThat(range).isEqualTo("(>=14.14.20 and <15.0.0) or (>=16.0.0 and <17.0.0)");
    }

    @ParameterizedTest
    @CsvSource({
        "^1.2.0 <1.5.0, >=1.2.0 and <2.0.0 and <1.5.0",
        "<1.5.0 ^1.2.0, <1.5.0 and >=1.2.0 and <2.0.0",
        "~1.2.0 >=1.2.5, >=1.2.0 and <1.3.0 and >=1.2.5",
        "^1.2 ^1, >=1.2.0 and <2.0.0 and >=1.0.0 and <2.0.0",
        "~>1.2 1.x, >=1.2.0 and <1.3.0 and >=1.0.0 and <2.0.0",
        "^ 1.2.0 < 1.5.0, >=1.2.0 and <2.0.0 and <1.5.0",
        "~> 1.2.0  >=1.2.5, >=1.2.0 and <1.3.0 and >=1.2.5",
    })
    void shouldKeepCaretAndTildeNextToOtherComparators(String range, String expected) {
        // given
        RangeList rangeList = RangeListFactory.create(range);

        // when
        String actual = rangeList.toString();

        // then
        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "^1.2.0 <1.5.0, 1.4.9, true",
        "^1.2.0 <1.5.0, 0.5.0, false",
        "^1.2.0 >=1.2.5, 5.0.0, false",
        "~1.2.0 >=1.2.5, 1.3.0, false",
        "~ 1.2.0 >=1.2.5, 1.2.6, true",
    })
    void shouldSatisfyEveryComparatorInTheSet(String range, String version, boolean expected) {
        // given
        RangeList rangeList = RangeListFactory.create(range);

        // when
        boolean satisfiedBy = rangeList.isSatisfiedBy(new Semver(version));

        // then
        assertThat(satisfiedBy).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "1+build, >=1.0.0 and <2.0.0",
        "1.2+build.123, >=1.2.0 and <1.3.0",
        "1.x+meta-data, >=1.0.0 and <2.0.0",
        "*+build, >=0.0.0",
        "^1.x+build, >=1.0.0 and <2.0.0",
        "~1.2+build, >=1.2.0 and <1.3.0",
        ">=1.2+build <2.0.0, >=1.2.0 and <2.0.0",
        "1.2.3+build - 2+build, >=1.2.3 and <3.0.0",
        "1+build || 3.x+build, (>=1.0.0 and <2.0.0) or (>=3.0.0 and <4.0.0)",
    })
    void shouldIgnoreBuildMetadataInRange(String range, String expected) {
        // given
        RangeList rangeList = RangeListFactory.create(range);

        // when
        String actual = rangeList.toString();

        // then
        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
        "1+build, 1.2.3, true",
        "^1.x+build, 1.5.0, true",
        "~1.2+build, 1.2.5, true",
        ">=1.2+build <2.0.0, 0.1.0, false",
        "1.2.3+build - 2+build, 2.5.0, true",
        "1.2.3+build, 1.2.3, true",
    })
    void shouldSatisfyRangeWithBuildMetadata(String range, String version, boolean expected) {
        // given
        RangeList rangeList = RangeListFactory.create(range);

        // when
        boolean satisfiedBy = rangeList.isSatisfiedBy(new Semver(version));

        // then
        assertThat(satisfiedBy).isEqualTo(expected);
    }

    @Test
    void shouldAllowToConfigureProcessors() {
        // given
        String ivyRange = "[1.0.0,2.0.0]";

        // when
        RangeList ivyRangeList = RangeListFactory.create(ivyRange, new IvyProcessor());
        RangeList nonIvyRangeList = RangeListFactory.create(ivyRange, new XRangeProcessor());

        // then
        assertThat(ivyRangeList.toString()).hasToString(">=1.0.0 and <=2.0.0");
        assertThat(nonIvyRangeList.get()).isEmpty();
    }
}
