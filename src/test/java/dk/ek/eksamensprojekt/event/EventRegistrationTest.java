package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventRegistrationTest {

    private static final Long EVENT_ID = 1L;
    private static final Long MEMBER_ID = 10L;

    @Test
    void create_withValues_createsRegisteredRegistration() {
        LocalDateTime before = LocalDateTime.now();

        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);

        LocalDateTime after = LocalDateTime.now();

        assertThat(registration.getEventId()).isEqualTo(EVENT_ID);
        assertThat(registration.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(registration.getStatus()).isEqualTo(EventRegistrationStatus.REGISTERED);
        assertThat(registration.getRegisteredAt()).isBetween(before, after);
    }

    @Test
    void create_withNullEventId_throwsInvalidInputException() {
        assertThatThrownBy(() -> EventRegistration.create(null, MEMBER_ID))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg et event.");
    }

    @Test
    void create_withNullMemberId_throwsInvalidInputException() {
        assertThatThrownBy(() -> EventRegistration.create(EVENT_ID, null))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Vælg et medlem.");
    }

    @Test
    void cancel_whenRegistered_setsStatusCancelled() {
        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);

        registration.cancel();

        assertThat(registration.getStatus()).isEqualTo(EventRegistrationStatus.CANCELLED);
    }

    @Test
    void cancel_whenAlreadyCancelled_throwsInvalidInputException() {
        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);

        registration.cancel();

        assertThatThrownBy(registration::cancel)
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Medlemmet er allerede afmeldt.");
    }

    @Test
    void register_whenCancelled_setsStatusRegistered() {
        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);

        registration.cancel();
        registration.register();

        assertThat(registration.getStatus()).isEqualTo(EventRegistrationStatus.REGISTERED);
    }

    @Test
    void register_whenCancelled_updatesRegisteredAt() {
        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);
        registration.cancel();

        LocalDateTime before = LocalDateTime.now();

        registration.register();

        LocalDateTime after = LocalDateTime.now();

        assertThat(registration.getRegisteredAt()).isBetween(before, after);
    }

    @Test
    void register_whenAlreadyRegistered_throwsInvalidInputException() {
        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);

        assertThatThrownBy(registration::register)
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Medlemmet er allerede tilmeldt.");
    }
}
