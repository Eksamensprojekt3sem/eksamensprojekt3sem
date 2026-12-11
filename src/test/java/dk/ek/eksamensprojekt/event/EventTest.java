package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventTest {

    private static final EventType TYPE = EventType.TRAINING;
    private static final Long TEAM_ID = 1L;
    private static final String TITLE = "Træning";
    private static final LocalDateTime STARTS_AT = LocalDateTime.of(2026, 12, 5, 10, 0);
    private static final LocalDateTime ENDS_AT = LocalDateTime.of(2026, 12, 5, 12, 0);
    private static final RegistrationMode REGISTRATION_MODE = RegistrationMode.SELF_SIGNUP;

    @Test
    void createWithAllValues_keepsAllValues() {
        // Tester at alle getters har en værdi undtagen getId

        // Arrange
        // arrange er lavet øverst med konstanter

        // Act
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, null);

        // Assert
        assertThat(event).isNotNull();
        assertThat(event.getId()).isNull();
        assertThat(event.getType()).isEqualTo(TYPE);
        assertThat(event.getTeamId()).isEqualTo(TEAM_ID);
        assertThat(event.getTitle()).isEqualTo(TITLE);
        assertThat(event.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(event.getEndsAt()).isEqualTo(ENDS_AT);
        assertThat(event.getRegistrationMode()).isEqualTo(REGISTRATION_MODE);
    }

    @Test
    void createWithoutTeamIdAndEndsAt_isAllowed() {
        // Tester at teamId og endsAt begge godt må være null

        // Act
        Event event = Event.create(TYPE, null, TITLE, STARTS_AT,
                null, REGISTRATION_MODE, null, null);

        // Assert
        assertThat(event).isNotNull();
        assertThat(event.getId()).isNull();
        assertThat(event.getType()).isEqualTo(TYPE);
        assertThat(event.getTeamId()).isNull();
        assertThat(event.getTitle()).isEqualTo(TITLE);
        assertThat(event.getStartsAt()).isEqualTo(STARTS_AT);
        assertThat(event.getEndsAt()).isNull();
        assertThat(event.getRegistrationMode()).isEqualTo(REGISTRATION_MODE);
    }

    @Test
    void blankTitle_throwsInvalidInputException() {
        // Tester at hvis titlen er tom, at den rigtige fejlbesked bliver sendt
        assertThatThrownBy(() -> Event.create(TYPE, TEAM_ID, "   ", STARTS_AT, ENDS_AT, REGISTRATION_MODE, null, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Titlen må ikke være tom.");
    }

    @Test
    void titleTooLong_throwsInvalidInputException() {
        // Tester at hvis titlen er for lang, at den rigtige fejlbesked bliver sendt

        String tooLongTitle = "x".repeat(Event.TITLE_MAX_LENGTH + 1);

        assertThatThrownBy(() -> Event.create(TYPE, TEAM_ID, tooLongTitle, STARTS_AT, ENDS_AT, REGISTRATION_MODE, null, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Titlen må højst være 100 tegn.");
    }

    @Test
    void endsBeforeStartsAt_throwsInvalidInputException() {
        // Tester at hvis slut tidspunkt er før start tidspunkt at den rigtige fejlbesked bliver sendt
        assertThatThrownBy(() -> Event.create(TYPE, TEAM_ID, TITLE, ENDS_AT, STARTS_AT, REGISTRATION_MODE, null, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Sluttidspunktet skal være efter starttidspunktet.");
    }

    @Test
    void endsAtSameTimeAsStartsAt_throwsInvalidInputException() {
        // Tester at hvis start og slut tidspunkt er det samme, at den rigtige fejlbesked bliver sendt
        assertThatThrownBy(() -> Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT, STARTS_AT, REGISTRATION_MODE, null, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Sluttidspunktet skal være efter starttidspunktet.");
    }

    @Test
    void validDescriptionAndDeadline_areAllowed() {
        // Arrange
        String description = "Træning for alle medlemmer.";
        LocalDateTime deadline = STARTS_AT.minusDays(1);

        // Act
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, description, deadline);

        // Assert
        assertThat(event.getDescription()).isEqualTo(description);
        assertThat(event.getRegistrationDeadline()).isEqualTo(deadline);
    }

    @Test
    void descriptionTooLong_throwsInvalidInputException() {
        // Arrange
        String description = "x".repeat(Event.DESCRIPTION_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> Event.create(TYPE, TEAM_ID, TITLE,
                STARTS_AT, ENDS_AT, REGISTRATION_MODE, description, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Beskrivelsen må højst være 1000 tegn.");
    }

    @Test
    void blankDescription_isStoredAsNull() {
        // Act
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, "   ", null);

        // Assert
        assertThat(event.getDescription()).isNull();
    }

    @Test
    void registrationDeadlineAfterStartsAt_throwsInvalidInputException() {
        // Arrange
        LocalDateTime deadline = STARTS_AT.plusMinutes(1);

        // Act & Assert
        assertThatThrownBy(() -> Event.create(TYPE, TEAM_ID, TITLE,
                STARTS_AT, ENDS_AT, REGISTRATION_MODE, null, deadline))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Tilmeldingsfristen må ikke være efter starttidspunktet.");
    }

    @Test
    void registrationDeadlineEqualToStartsAt_isAllowed() {
        // Act
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, STARTS_AT);

        // Assert
        assertThat(event.getRegistrationDeadline()).isEqualTo(STARTS_AT);
    }

    @Test
    void descriptionWithMaxLength_isAllowed() {
        // Arrange
        String description = "x".repeat(Event.DESCRIPTION_MAX_LENGTH);

        // Act
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, description, null);

        // Assert
        assertThat(event.getDescription()).isEqualTo(description);
    }

    @Test
    void optionalDescriptionAndDeadline_canBeNull() {
        // Act
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, null);

        // Assert
        assertThat(event.getDescription()).isNull();
        assertThat(event.getRegistrationDeadline()).isNull();
    }

    @Test
    void isOpenForRegistration_oneMinuteBeforeDeadline_returnsTrue() {
        LocalDateTime deadline = STARTS_AT.minusDays(1);
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, deadline);

        assertThat(event.isOpenForRegistration(deadline.minusMinutes(1))).isTrue();
    }

    @Test
    void isOpenForRegistration_exactlyAtDeadline_returnsTrue() {
        LocalDateTime deadline = STARTS_AT.minusDays(1);
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, deadline);

        assertThat(event.isOpenForRegistration(deadline)).isTrue();
    }

    @Test
    void isOpenForRegistration_oneMinuteAfterDeadline_returnsFalse() {
        LocalDateTime deadline = STARTS_AT.minusDays(1);
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, deadline);

        assertThat(event.isOpenForRegistration(deadline.plusMinutes(1))).isFalse();
    }

    @Test
    void isOpenForRegistration_noDeadlineAndBeforeStartsAt_returnsTrue() {
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, null);

        assertThat(event.isOpenForRegistration(STARTS_AT.minusDays(7))).isTrue();
    }

    @Test
    void isOpenForRegistration_oneMinuteBeforeStartsAt_returnsTrue() {
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, null);

        assertThat(event.isOpenForRegistration(STARTS_AT.minusMinutes(1))).isTrue();
    }

    @Test
    void isOpenForRegistration_exactlyAtStartsAt_returnsFalse() {
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, null);

        assertThat(event.isOpenForRegistration(STARTS_AT)).isFalse();
    }

    @Test
    void isOpenForRegistration_deadlineEqualToStartsAtAndNowIsStartsAt_returnsFalse() {
        Event event = Event.create(TYPE, TEAM_ID, TITLE, STARTS_AT,
                ENDS_AT, REGISTRATION_MODE, null, STARTS_AT);

        assertThat(event.isOpenForRegistration(STARTS_AT)).isFalse();
    }
}
