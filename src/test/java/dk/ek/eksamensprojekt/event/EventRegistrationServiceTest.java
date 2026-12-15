package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import dk.ek.eksamensprojekt.team.TeamApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

    @Mock
    TeamApi teamApi;

    @InjectMocks
    EventRegistrationService service;

    private Event selfSignupEvent() {
        return Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().plusDays(2), null,
                RegistrationMode.SELF_SIGNUP, null, null);
    }

    private MemberInfo memberInfo(Long id, String firstName, String lastName) {
        return new MemberInfo(id, firstName, lastName, BeltGrade.KYU_10, 20);
    }

    private Event preRegisteredEvent() {
        return Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().plusDays(2), null,
                RegistrationMode.PRE_REGISTERED, null, null);
    }

    private Event instructorSelectedEvent() {
        return Event.create(EventType.TRAINING, null, "Træning", LocalDateTime.now().plusDays(2), null, RegistrationMode.INSTRUCTOR_SELECTED, null, null);
    }

    private Event preRegisteredTeamEvent(Long teamId) {
        return Event.create(EventType.TRAINING, teamId, "Træning", LocalDateTime.now().plusDays(2), null, RegistrationMode.PRE_REGISTERED, null, null);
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
    void register_preRegistered_memberNotOnTeam_throwsInvalidInputException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));  // ← 1
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(99L));                                         // ← 2

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Du er ikke tilmeldt dette event.");                                       // ← 3

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void register_whenEventIsInstructorSelected_throwsInvalidInputException() {
        Event instructorSelectedEvent = instructorSelectedEvent();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(instructorSelectedEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.register(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Instruktøren udvælger deltagerne.");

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

    @Test
    void cancel_whenEventIsInstructorSelected_throwsInvalidInputException() {
        Event instructorSelectedEvent = instructorSelectedEvent();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(instructorSelectedEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);

        assertThatThrownBy(() -> service.cancel(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Instruktøren udvælger deltagerne.");

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void getParticipants_whenNoOneRegistered_returnsEmptyList() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of());

        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        assertThat(result).isEmpty();
    }

    @Test
    void getParticipants_withSeveralRegistered_returnsNamesSorted() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of(
                EventRegistration.create(EVENT_ID, 5L),
                EventRegistration.create(EVENT_ID, 6L)));
        when(memberApi.getMembers(List.of(5L, 6L))).thenReturn(List.of(
                memberInfo(6L, "Peter", "Jensen"),
                memberInfo(5L, "Anna", "Jensen")));

        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        assertThat(result).extracting(ParticipantResponse::displayName)
                .containsExactly("Anna J.", "Peter J.");
    }

    @Test
    void getParticipants_whenCancelled_doesNotIncludeMember() {
        EventRegistration cancelled = EventRegistration.create(EVENT_ID, 6L);
        cancelled.cancel();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of(
                EventRegistration.create(EVENT_ID, 5L), cancelled));
        when(memberApi.getMembers(List.of(5L))).thenReturn(List.of(memberInfo(5L, "Anna", "Jensen")));

        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        assertThat(result).extracting(ParticipantResponse::displayName)
                .containsExactly("Anna J.");
    }

    @Test
    void getParticipants_whenEventNotFound_throwsNotFoundException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getParticipants(EVENT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");
    }

    @Test
    void getParticipants_whenEventIsNotSelfSignup_returnsEmptyList() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(instructorSelectedEvent()));

        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        assertThat(result).isEmpty();
        verifyNoInteractions(registrationRepository);
    }

    @Test
    void getMyRegistrations_withSeveralMembers_marksWhoIsRegistered() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.getMembersByAccountIds(List.of(ACCOUNT_ID))).thenReturn(List.of(
                memberInfo(5L, "Anna", "Jensen"),
                memberInfo(6L, "Peter", "Jensen")));
        when(registrationRepository.findByEventId(EVENT_ID))
                .thenReturn(List.of(EventRegistration.create(EVENT_ID, 5L)));

        MyRegistrationsResponse result = service.getMyRegistrations(EVENT_ID, EMAIL);

        assertThat(result.open()).isTrue();
        assertThat(result.members()).hasSize(2);
        assertThat(result.members().get(0).firstName()).isEqualTo("Anna");
        assertThat(result.members().get(0).registered()).isTrue();
        assertThat(result.members().get(1).firstName()).isEqualTo("Peter");
        assertThat(result.members().get(1).registered()).isFalse();
    }

    @Test
    void getMyRegistrations_whenRegistrationClosed_returnsOpenFalse() {
        Event startedEvent = Event.create(EventType.TRAINING, null, "Træning",
                LocalDateTime.now().minusHours(1), null,
                RegistrationMode.SELF_SIGNUP, null, null);

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(startedEvent));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.getMembersByAccountIds(List.of(ACCOUNT_ID)))
                .thenReturn(List.of(memberInfo(5L, "Anna", "Jensen")));

        MyRegistrationsResponse result = service.getMyRegistrations(EVENT_ID, EMAIL);

        assertThat(result.open()).isFalse();
    }

    @Test
    void getMyRegistrations_whenEventIsNotSelfSignup_returnsClosedAndNoMembers() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(instructorSelectedEvent()));

        MyRegistrationsResponse result = service.getMyRegistrations(EVENT_ID, EMAIL);

        assertThat(result.open()).isFalse();
        assertThat(result.members()).isEmpty();
        verifyNoInteractions(accountApi, memberApi);
    }

    @Test
    void getMyRegistrations_whenEventNotFound_throwsNotFoundException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMyRegistrations(EVENT_ID, EMAIL))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");
    }

    @Test
    void getParticipants_preRegisteredWithTeam_includesStudentAndInstructor() {
        //Arrange
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(5L, 6L));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of());
        when(memberApi.getMembers(List.of(5L, 6L))).thenReturn(List.of(memberInfo(5L, "Anna", "Jensen"),
                memberInfo(6L, "Peter", "Jensen")));

        //Act
        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        //Assert
        assertThat(result).extracting(ParticipantResponse::displayName).containsExactly("Anna J.", "Peter J.");
    }

    @Test
    void getParticipants_preRegisteredWithoutTeam_includesAllMembers() {
        //Arrange
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(null)));
        when(memberApi.getAllMembers()).thenReturn(List.of(memberInfo(5L, "Anna", "Jensen"), memberInfo(6L, "Peter", "Jensen")));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of());
        when(memberApi.getMembers(List.of(5L, 6L))).thenReturn(List.of(memberInfo(5L, "Anna", "Jensen"),
                memberInfo(6L, "Peter", "Jensen")));

        //Act
        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        //Assert
        assertThat(result).extracting(ParticipantResponse::displayName).containsExactly("Anna J.", "Peter J.");
    }

    @Test
    void getParticipants_preRegistered_cancelledMemberIsNotIncluded() {
        //Arrange
        EventRegistration cancelled = EventRegistration.create(EVENT_ID, 6L);
        cancelled.cancel();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(5L, 6L));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of(cancelled));
        when(memberApi.getMembers(List.of(5L))).thenReturn(List.of(memberInfo(5L, "Anna", "Jensen")));

        //Act
        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        //Assert
        assertThat(result).extracting(ParticipantResponse::displayName).containsExactly("Anna J.");
    }

    @Test
    void getParticipants_preRegistered_newTeamMemberIsIncluded() {
        //Arrange
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(5L, 7L));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of());
        when(memberApi.getMembers(List.of(5L, 7L))).thenReturn(List.of(memberInfo(5L, "Anna", "Jensen"),
                memberInfo(7L, "Emma", "Pedal")));

        //Act
        List<ParticipantResponse> result = service.getParticipants(EVENT_ID);

        //Assert
        assertThat(result).extracting(ParticipantResponse::displayName).containsExactly("Anna J.", "Emma P.");
    }

    @Test
    void getParticipantMemberIds_preRegisteredWithTeam_returnsTeamMemberIds() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(5L, 6L));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of());


        List<Long> result = service.getParticipantMemberIds(EVENT_ID);


        assertThat(result).containsExactly(5L, 6L);
    }

    @Test
    void getParticipantMemberIds_selfSignup_returnsRegisteredMemberIds() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of(
                EventRegistration.create(EVENT_ID, 5L),
                EventRegistration.create(EVENT_ID, 6L)));


        List<Long> result = service.getParticipantMemberIds(EVENT_ID);


        assertThat(result).containsExactly(5L, 6L);
    }

    @Test
    void getParticipantMemberIds_cancelledMember_isNotIncluded() {
        EventRegistration cancelled = EventRegistration.create(EVENT_ID, 6L);
        cancelled.cancel();

        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(selfSignupEvent()));
        when(registrationRepository.findByEventId(EVENT_ID)).thenReturn(List.of(
                EventRegistration.create(EVENT_ID, 5L),
                cancelled
        ));


        List<Long> result = service.getParticipantMemberIds(EVENT_ID);


        assertThat(result).containsExactly(5L);
    }

    @Test
    void getParticipantMemberIds_instructorSelected_returnsEmptyList() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(instructorSelectedEvent()));


        List<Long> result = service.getParticipantMemberIds(EVENT_ID);


        assertThat(result).isEmpty();
        verifyNoInteractions(registrationRepository);
    }

    @Test
    void cancel_preRegistered_withoutRow_SavesCancelledRow() {
        //Arrange
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(MEMBER_ID));

        //Act
        service.cancel(EVENT_ID, MEMBER_ID, EMAIL);

        //Assert
        ArgumentCaptor<EventRegistration> captor = ArgumentCaptor.forClass(EventRegistration.class);
        verify(registrationRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(EventRegistrationStatus.CANCELLED);
    }

    @Test
    void register_preRegistered_afterCancelling_setsRegistered() {
        //Arrange
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(MEMBER_ID));
        EventRegistration row = EventRegistration.create(EVENT_ID, MEMBER_ID);
        row.cancel();
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID)).thenReturn(Optional.of(row));

        //Act
        service.register(EVENT_ID, MEMBER_ID, EMAIL);

        //Assert
        assertThat(row.getStatus()).isEqualTo(EventRegistrationStatus.REGISTERED);
    }

    @Test
    void cancel_preRegistered_whenAlreadyCancelled_throwsNotFoundException() {
        //Arrange
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.of(preRegisteredTeamEvent(3L)));
        when(accountApi.getAccountId(EMAIL)).thenReturn(ACCOUNT_ID);
        when(memberApi.isOwnedBy(MEMBER_ID, ACCOUNT_ID)).thenReturn(true);
        when(teamApi.getMemberIds(3L)).thenReturn(List.of(MEMBER_ID));
        EventRegistration row = EventRegistration.create(EVENT_ID, MEMBER_ID);
        row.cancel();
        when(registrationRepository.findByEventIdAndMemberId(EVENT_ID, MEMBER_ID)).thenReturn(Optional.of(row));

        //Act & Assert
        assertThatThrownBy(() -> service.cancel(EVENT_ID, MEMBER_ID, EMAIL))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Du er ikke tilmeldt.");
    }


    @Test
    void getParticipantMemberIds_unknownEvent_throwsNotFoundException() {
        when(eventRepository.findById(EVENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getParticipantMemberIds(EVENT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Eventet findes ikke.");
    }
}
