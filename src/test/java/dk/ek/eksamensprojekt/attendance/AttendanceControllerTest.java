package dk.ek.eksamensprojekt.attendance;

import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import dk.ek.eksamensprojekt.event.EventApi;
import dk.ek.eksamensprojekt.event.EventInfo;
import dk.ek.eksamensprojekt.event.EventType;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(AttendanceController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "tablet@example.dk", roles = "TABLET")
class AttendanceControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AttendanceService service;

    private ResultActions checkIn() throws Exception {
        return mockMvc.perform(post("/api/checkin/events/1/members/5").with(csrf()));
    }

    private ResultActions members() throws Exception {
        return mockMvc.perform(get("/api/checkin/events/1/members"));
    }

    @Test
    void todaysEvents_returnsOkWithEvents() throws Exception {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 18, 0);
        when(service.getTodaysEvents(any(LocalDateTime.class))).thenReturn(List.of(
                new CheckInEventResponse(1L, "Træning", start, start.plusMinutes(90), true)));

        mockMvc.perform(get("/api/checkin/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Træning"))
                .andExpect(jsonPath("$[0].open").value(true));
    }

    @Test
    void members_returnsOkWithMembers() throws Exception {
        when(service.getMembersToCheckIn(eq(1L), any(LocalDateTime.class))).thenReturn(List.of(
                new CheckInMemberResponse(5L, "Peter P.", BeltGrade.KYU_10, false)));

        members()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].memberId").value(5))
                .andExpect(jsonPath("$[0].displayName").value("Peter P."))
                .andExpect(jsonPath("$[0].checkedIn").value(false));
    }

    @Test
    void members_windowClosed_returnsBadRequest() throws Exception {
        when(service.getMembersToCheckIn(eq(1L), any(LocalDateTime.class)))
                .thenThrow(new InvalidInputException("Check-in er ikke åben."));

        members().andExpect(status().isBadRequest());
    }

    @Test
    void members_unknownEvent_returnsNotFound() throws Exception {
        when(service.getMembersToCheckIn(eq(1L), any(LocalDateTime.class)))
                .thenThrow(new InvalidInputException("Eventet findes ikke."));

        members().andExpect(status().isBadRequest());
    }

    @Test
    void checkIn_validRequest_returnsCreated() throws Exception {
        checkIn()
                .andExpect(status().isCreated())
                .andExpect(content().string(""));
    }

    @Test
    void checkIn_windowClosed_returnsBadRequest() throws Exception {
        doThrow(new InvalidInputException("Check-in er ikke åben."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isBadRequest());
    }

    @Test
    void checkIn_memberNotRegistered_returnsBadRequest() throws Exception {
        doThrow(new InvalidInputException("Du er ikke tilmeldt dette event."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isBadRequest());
    }

    @Test
    void checkIn_unknownEvent_returnsNotFound() throws Exception {
        doThrow(new NotFoundException("Eventet findes ikke."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isNotFound());
    }

    @Test
    void checkIn_alreadyCheckedIn_returnsConflict() throws Exception {
        doThrow(new ConflictException("Du er allerede tjekket ind."))
                .when(service).checkIn(eq(1L), eq(5L), any(LocalDateTime.class));

        checkIn().andExpect(status().isConflict());
    }

    @Test
    void todaysEvents_asMember_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/checkin/events").with(user("anna@example.dk").roles("MEMBER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void todaysEvents_asParent_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/checkin/events").with(user("peter@example.dk").roles("PARENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void todaysEvents_asInstructor_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/checkin/events").with(user("instructor@example.dk").roles("INSTRUCTOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void todaysEvents_asAdmin_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/checkin/events").with(user("admin@example.dk").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void todaysEvents_notLoggedIn_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/checkin/events").with(anonymous()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void checkIn_asMember_returnsForbidden() throws Exception {
        mockMvc.perform(post("/api/checkin/events/1/members/5").with(csrf())
                        .with(user("anna@example.dk").roles("MEMBER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void allMembers_asTablet_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/members")).andExpect(status().isForbidden());
    }

    @Test
    void allEvents_asTablet_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/events")).andExpect(status().isForbidden());
    }
}

@WebMvcTest(AttendanceController.class)
@Import({SecurityConfig.class, AttendanceService.class})
@WithMockUser(username = "tablet@example.dk", roles = "TABLET")
class CheckInAcceptanceTest {

    private static final Long EVENT_ID = 1L;
    private static final Long MEMBER_ID = 5L;
    private static final Long UNREGISTERED_MEMBER_ID = 6L;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AttendanceRepository repository;

    @MockitoBean
    EventApi eventApi;

    @MockitoBean
    MemberApi memberApi;

    private EventInfo training(
            Long id,
            LocalDateTime start,
            LocalDateTime end) {

        return new EventInfo(
                id,
                EventType.TRAINING,
                null,
                "Træning",
                start,
                end
        );
    }

    private void arrangeOpenTraining() {
        LocalDateTime now = LocalDateTime.now();

        when(eventApi.getEvent(EVENT_ID))
                .thenReturn(training(
                        EVENT_ID,
                        now.minusMinutes(10),
                        now.plusMinutes(80)
                ));
    }

    private void arrangeRegisteredMember() {
        when(eventApi.getParticipantMemberIds(EVENT_ID))
                .thenReturn(List.of(MEMBER_ID));

        when(memberApi.getMembers(List.of(MEMBER_ID)))
                .thenReturn(List.of(
                        new MemberInfo(
                                MEMBER_ID,
                                "Peter",
                                "Jensen",
                                BeltGrade.KYU_10,
                                20
                        )
                ));
    }

    private ResultActions checkIn(Long memberId) throws Exception {
        return mockMvc.perform(
                post("/api/checkin/events/{eventId}/members/{memberId}",
                        EVENT_ID, memberId)
                        .with(csrf())
        );
    }

    private ResultActions members() throws Exception {
        return mockMvc.perform(
                get("/api/checkin/events/{eventId}/members", EVENT_ID)
        );
    }

    @Test
    void todaysEvents_returnsOnlyTodaysTrainings() throws Exception {
        // Arrange
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atTime(17, 0);

        EventInfo todaysTraining = training(
                1L, start, start.plusMinutes(90));

        EventInfo yesterdaysTraining = training(
                2L,
                start.minusDays(1),
                start.minusDays(1).plusMinutes(90));

        EventInfo gathering = new EventInfo(
                3L,
                EventType.GATHERING,
                null,
                "Klubaften",
                start,
                start.plusHours(2)
        );

        when(eventApi.getEventsOn(today))
                .thenReturn(List.of(todaysTraining, gathering));

        when(eventApi.getEventsOn(today.minusDays(1)))
                .thenReturn(List.of(yesterdaysTraining));

        // Act & Assert
        mockMvc.perform(get("/api/checkin/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Træning"));

        verify(eventApi).getEventsOn(today);
        verify(eventApi, never()).getEventsOn(today.minusDays(1));
    }

    @Test
    void checkIn_withinWindow_registersAttendanceAndUpdatesMember()
            throws Exception {

        // Arrange
        arrangeOpenTraining();
        arrangeRegisteredMember();

        List<Attendance> savedAttendance = new ArrayList<>();

        when(repository.findByEventId(EVENT_ID))
                .thenAnswer(invocation -> List.copyOf(savedAttendance));

        when(repository.existsByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenAnswer(invocation -> !savedAttendance.isEmpty());

        when(repository.save(any(Attendance.class)))
                .thenAnswer(invocation -> {
                    Attendance attendance = invocation.getArgument(0);
                    savedAttendance.add(attendance);
                    return attendance;
                });

        // Assert initial state
        members()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].checkedIn").value(false));

        // Act
        checkIn(MEMBER_ID)
                .andExpect(status().isCreated());

        // Assert
        assertThat(savedAttendance).hasSize(1);

        assertThat(savedAttendance.getFirst().getEventId())
                .isEqualTo(EVENT_ID);

        assertThat(savedAttendance.getFirst().getMemberId())
                .isEqualTo(MEMBER_ID);

        members()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].memberId").value(5))
                .andExpect(jsonPath("$[0].displayName").value("Peter J."))
                .andExpect(jsonPath("$[0].checkedIn").value(true));

        verify(repository).save(any(Attendance.class));
    }

    @Test
    void checkIn_beforeWindowOpens_returnsBadRequest()
            throws Exception {

        // Arrange
        LocalDateTime start = LocalDateTime.now().plusHours(2);

        when(eventApi.getEvent(EVENT_ID))
                .thenReturn(training(
                        EVENT_ID,
                        start,
                        start.plusMinutes(90)
                ));

        // Act & Assert
        checkIn(MEMBER_ID)
                .andExpect(status().isBadRequest());

        verify(repository, never()).save(any(Attendance.class));
    }

    @Test
    void checkIn_afterWindowCloses_returnsBadRequest()
            throws Exception {

        // Arrange
        LocalDateTime end = LocalDateTime.now().minusHours(2);

        when(eventApi.getEvent(EVENT_ID))
                .thenReturn(training(
                        EVENT_ID,
                        end.minusMinutes(90),
                        end
                ));

        // Act & Assert
        checkIn(MEMBER_ID)
                .andExpect(status().isBadRequest());

        verify(repository, never()).save(any(Attendance.class));
    }

    @Test
    void checkIn_unregisteredMember_returnsBadRequest()
            throws Exception {

        // Arrange
        arrangeOpenTraining();

        when(eventApi.getParticipantMemberIds(EVENT_ID))
                .thenReturn(List.of(MEMBER_ID));

        // Act & Assert
        checkIn(UNREGISTERED_MEMBER_ID)
                .andExpect(status().isBadRequest());

        verify(repository, never()).save(any(Attendance.class));
    }

    @Test
    void members_returnsOnlyRegisteredMembers() throws Exception {
        // Arrange
        arrangeOpenTraining();
        arrangeRegisteredMember();

        when(repository.findByEventId(EVENT_ID))
                .thenReturn(List.of());

        // Act & Assert
        members()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].memberId").value(5))
                .andExpect(jsonPath("$[0].displayName").value("Peter J."))
                .andExpect(jsonPath("$[0].checkedIn").value(false));

        verify(memberApi).getMembers(List.of(MEMBER_ID));
    }

    @Test
    void members_returnsOnlyAllowedFields() throws Exception {
        // Arrange
        arrangeOpenTraining();
        arrangeRegisteredMember();

        when(repository.findByEventId(EVENT_ID))
                .thenReturn(List.of());

        // Act & Assert
        members()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].memberId").value(5))
                .andExpect(jsonPath("$[0].displayName").value("Peter J."))
                .andExpect(jsonPath("$[0].checkedIn").value(false))
                .andExpect(jsonPath("$[0].length()").value(4))
                .andExpect(jsonPath("$[0].beltGrade").value("KYU_10"));
    }

    @Test
    void checkIn_alreadyCheckedIn_returnsConflict()
            throws Exception {

        // Arrange
        arrangeOpenTraining();

        when(eventApi.getParticipantMemberIds(EVENT_ID))
                .thenReturn(List.of(MEMBER_ID));

        when(repository.existsByEventIdAndMemberId(EVENT_ID, MEMBER_ID))
                .thenReturn(true);

        // Act & Assert
        checkIn(MEMBER_ID)
                .andExpect(status().isConflict());

        verify(repository, never()).save(any(Attendance.class));
    }
}
