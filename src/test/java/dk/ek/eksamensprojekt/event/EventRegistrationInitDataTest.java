package dk.ek.eksamensprojekt.event;

import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import dk.ek.eksamensprojekt.member.BeltGrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EventRegistrationInitDataTest {

    private EventRegistrationRepository registrationRepository;
    private EventRepository eventRepository;
    private MemberApi memberApi;
    private EventRegistrationInitData initData;

    @BeforeEach
    void setUp() {
        registrationRepository = mock(EventRegistrationRepository.class);
        eventRepository = mock(EventRepository.class);
        memberApi = mock(MemberApi.class);

        initData = new EventRegistrationInitData(
                registrationRepository, eventRepository, memberApi);
    }

    @Test
    void run_createsThreeRegistrations() {
        // Arrange
        when(registrationRepository.count()).thenReturn(0L);

        LocalDateTime startsAt = LocalDateTime.now().plusDays(7);

        Event event = spy(Event.create(
                EventType.GATHERING,
                null,
                "Klubaften",
                startsAt,
                startsAt.plusHours(2),
                RegistrationMode.SELF_SIGNUP,
                null,
                null
        ));

        doReturn(1L).when(event).getId();

        when(eventRepository.findAll()).thenReturn(List.of(event));

        when(memberApi.getAllMembers()).thenReturn(List.of(
                new MemberInfo(1L, "Emma", "Jensen", BeltGrade.KYU_8, 12),
                new MemberInfo(2L, "Oliver", "Jensen", BeltGrade.KYU_5, 14),
                new MemberInfo(3L, "Peter", "Hansen", BeltGrade.KYU_3, 28)
        ));

        // Act
        initData.run();

        // Assert
        ArgumentCaptor<Iterable<EventRegistration>> captor =
                ArgumentCaptor.captor();

        verify(registrationRepository).saveAll(captor.capture());

        assertThat(captor.getValue())
                .hasSize(3)
                .allSatisfy(registration -> {
                    assertThat(registration.getEventId()).isEqualTo(1L);
                    assertThat(registration.getStatus())
                            .isEqualTo(EventRegistrationStatus.REGISTERED);
                    assertThat(registration.getRegisteredAt()).isNotNull();
                });

        assertThat(captor.getValue())
                .extracting(EventRegistration::getMemberId)
                .containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    @Test
    void runWithExistingRegistrations_skipsInitialization() {
        // Arrange
        when(registrationRepository.count()).thenReturn(3L);

        // Act
        initData.run();

        // Assert
        verify(registrationRepository, never()).saveAll(any());
        verifyNoInteractions(eventRepository, memberApi);
    }

    @Test
    void runWithoutEvents_skipsInitialization() {
        // Arrange
        when(registrationRepository.count()).thenReturn(0L);
        when(eventRepository.findAll()).thenReturn(List.of());

        // Act
        initData.run();

        // Assert
        verify(registrationRepository, never()).saveAll(any());
        verifyNoInteractions(memberApi);
    }
}