package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.MemberApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class EventRegistrationServiceTest {

    private static final Long EVENT_ID = 1L;
    private static final Long MEMBER_ID = 5L;
    private static final Long ACCOUNT_ID = 10L;
    private static final String EMAIL = "anna@example.dk";

    @Mock
    EventRepository eventRepository;

    @Mock
    EventRegistrationRepository registrationRepository;

    @Mock
    AccountApi accountApi;

    @Mock
    MemberApi memberApi;

    @InjectMocks
    EventRegistrationService service;

    private Event selfSignupEvent() {
        return Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().plusDays(2), null,
                RegistrationMode.SELF_SIGNUP, null, null);
    }

    @Test
    void register_firstTime_savesRegisteredRegistration() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.empty());

        service.register(EVENT_ID, MEMBER_ID, EMAIL);

        ArgumentCaptor<EventRegistration> captor = ArgumentCaptor.forClass(EventRegistration.class);
        verify(registrationRepository).save(captor.capture());
        assertThat(captor.getValue().getEventId()).isEqualTo(EVENT_ID);
        assertThat(captor.getValue().getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(captor.getValue().getStatus()).isEqualTo(EventRegistrationStatus.REGISTERED);
    }

    @Test
    void register_afterCancelling_registersExistingRegistrationAgain() {
        EventRegistration cancelled = EventRegistration.create(EVENT_ID, MEMBER_ID);
        cancelled.cancel();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.of(cancelled));

        service.register(EVENT_ID, MEMBER_ID, EMAIL);

        assertThat(cancelled.getStatus()).isEqualTo(EventRegistrationStatus.REGISTERED);
    }

    @Test
    void register_whenEventNotFound_throwsNotFoundException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenMemberNotOwnedByCaller_throwsNotFoundException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Medlemmet findes ikke.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenEventIsPreRegistered_throwsInvalidInputException() {
        Event preRegisteredEvent = Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().plusDays(2), null,
                RegistrationMode.PRE_REGISTERED, null, null);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Dette event har ikke selvtilmelding.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenEventIsInstructorSelected_throwsInvalidInputException() {
        Event instructorSelectedEvent = Event.create(EventType.TRAINING, null, "Graduering",
                LocalDateTime.now().plusDays(2), null,
                RegistrationMode.INSTRUCTOR_SELECTED, null, null);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(instructorSelectedEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Dette event har ikke selvtilmelding.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenEventHasStarted_throwsInvalidInputException() {
        Event startedEvent = Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().minusHours(1), null,
                RegistrationMode.SELF_SIGNUP, null, null);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(startedEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Tilmeldingen er lukket.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenDeadlineHasPassed_throwsInvalidInputException() {
        Event event = Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().plusDays(2), null,
                RegistrationMode.SELF_SIGNUP, null,
                LocalDateTime.now().minusHours(1));

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(event));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Tilmeldingen er lukket.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenAlreadyRegistered_throwsConflictException() {
        EventRegistration existing = EventRegistration.create(EVENT_ID, MEMBER_ID);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Du er allerede tilmeldt.");
    }

    @Test
    void register_whenAlreadyRegistered_doesNotSave() {
        EventRegistration existing = EventRegistration.create(EVENT_ID, MEMBER_ID);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(ConflictException.class);

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void cancel_whenRegistered_setsStatusCancelled() {
        EventRegistration registration = EventRegistration.create(EVENT_ID, MEMBER_ID);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.of(registration));

        service.cancel(EVENT_ID, MEMBER_ID, EMAIL);

        assertThat(registration.getStatus()).isEqualTo(EventRegistrationStatus.CANCELLED);
    }

    @Test
    void cancel_whenNotRegistered_throwsNotFoundException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancel(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Du er ikke tilmeldt.");
    }

    @Test
    void cancel_whenAlreadyCancelled_throwsNotFoundException() {
        EventRegistration cancelled = EventRegistration.create(EVENT_ID, MEMBER_ID);
        cancelled.cancel();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.cancel(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Du er ikke tilmeldt.");
    }

    @Test
    void cancel_whenRegistrationClosed_throwsInvalidInputException() {
        Event startedEvent = Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().minusHours(1), null,
                RegistrationMode.SELF_SIGNUP, null, null);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(startedEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.cancel(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Tilmeldingen er lukket.");
    }
}
