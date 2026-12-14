package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.account.Role;
import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    TeamRepository teamRepository;

    @Mock
    TeamMembershipRepository teamMembershipRepository;

    @Mock
    MemberApi memberApi;

    @Mock
    AccountApi accountApi;

    @InjectMocks
    TeamService teamService;

    @Test
    void create_saveAndReturnsTeam() {
        when(teamRepository.existsByNameIgnoreCase("Børnehold")).thenReturn(false);
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamResponse result = teamService.create(new CreateTeamRequest("Børnehold", "Hold for børn"));

        assertThat(result.name()).isEqualTo("Børnehold");
        assertThat(result.description()).isEqualTo("Hold for børn");
    }

    @Test
    void create_trimsName() {
        when(teamRepository.existsByNameIgnoreCase("Børnehold")).thenReturn(false);
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TeamResponse result = teamService.create(new CreateTeamRequest(" Børnehold ", null));

        assertThat(result.name()).isEqualTo("Børnehold");
    }

    @Test
    void create_duplicateName_throwsConflictException() {
        when(teamRepository.existsByNameIgnoreCase("Børnehold")).thenReturn(true);

        assertThatThrownBy(() -> teamService.create(new CreateTeamRequest("Børnehold", null)))
                .isInstanceOf(ConflictException.class);

        verify(teamRepository, never()).save(any());
    }

    @Test
    void getAll_sortsByNameIgnoreCase() {
        when(teamRepository.findAll()).thenReturn(List.of(
                Team.create("bravo", null),
                Team.create("Alpha", null),
                Team.create("Charlie", null)
        ));

        List<TeamResponse> result = teamService.getAll();

        assertThat(result).extracting(TeamResponse::name)
                .containsExactly("Alpha", "bravo", "Charlie");
    }

    @Test
    void getAll_noTeams_returnsEmptyList() {
        when(teamRepository.findAll()).thenReturn(List.of());

        assertThat(teamService.getAll()).isEmpty();
    }

    @Test
    void exists_knownTeam_returnTrue() {
        when(teamRepository.existsById(1L)).thenReturn(true);

        boolean result = teamService.exists(1L);

        assertThat(result).isTrue();
    }

    @Test
    void exists_unKnownteam_returnFalse() {
        when(teamRepository.existsById(99L)).thenReturn(false);

        boolean result = teamService.exists(99L);

        assertThat(result).isFalse();
    }

    @Test
    void getAllTeams_returnsTeamInfoForAllTeams() {
        when(teamRepository.findAll()).thenReturn(List.of(
                Team.create("Test 1", "blablabla"),
                Team.create("Test 2", "dadadada"),
                Team.create("Test 3", "nananana")
        ));

        List<TeamInfo> list = teamService.getAllTeams();

        assertThat(list).extracting(TeamInfo::name).containsExactly("Test 1", "Test 2", "Test 3");
    }

    @Test
    void getDetails_putsStudentsAndInstructorsInSeparateLists() {
        Team team = Team.create("Begyndere", "For elever der lige er startet.");
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));

        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(
                TeamMembership.create(1L, 10L, TeamRole.STUDENT),
                TeamMembership.create(1L, 20L, TeamRole.INSTRUCTOR)));

        MemberInfo student = mockMember(10L, "Jens", "Hansen");
        MemberInfo instructor = mockMember(20L, "Peter", "Hansen");

        when(memberApi.getMembers(List.of(10L, 20L))).thenReturn(List.of(student, instructor));


        TeamDetailResponse result = teamService.getDetails(1L);


        assertThat(result.students()).extracting(TeamMemberResponse::id).containsExactly(10L);
        assertThat(result.instructors()).extracting(TeamMemberResponse::id).containsExactly(20L);
    }

    @Test
    void getDetails_sortsBothListsByName() {
        Team team = Team.create("Begyndere", "For elever der lige er startet.");
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));

        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(
                TeamMembership.create(1L, 10L, TeamRole.STUDENT),
                TeamMembership.create(1L, 11L, TeamRole.STUDENT),
                TeamMembership.create(1L, 20L, TeamRole.INSTRUCTOR),
                TeamMembership.create(1L, 21L, TeamRole.INSTRUCTOR)));

        MemberInfo zara = mockMember(10L, "zara", "Hansen");
        MemberInfo anders = mockMember(11L, "Anders", "Jensen");
        MemberInfo yuki = mockMember(20L, "Yuki", "Sato");
        MemberInfo bo = mockMember(21L, "bo", "Nielsen");

        when(memberApi.getMembers(List.of(10L, 11L, 20L, 21L)))
                .thenReturn(List.of(zara, anders, yuki, bo));


        TeamDetailResponse result = teamService.getDetails(1L);


        assertThat(result.students()).extracting(TeamMemberResponse::firstName)
                .containsExactly("Anders", "zara");

        assertThat(result.instructors()).extracting(TeamMemberResponse::firstName)
                .containsExactly("bo", "Yuki");

    }

    @Test
    void getDetails_teamWithoutMembers_returnsTwoEmptyLists() {
        Team team = Team.create("Begyndere", "For elever der lige er startet.");
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of());


        TeamDetailResponse result = teamService.getDetails(1L);


        assertThat(result.students()).isEmpty();
        assertThat(result.instructors()).isEmpty();
    }

    @Test
    void getDetails_instructorIsNotListedAmongStudents() {
        Team team = Team.create("Begyndere", "For elever der lige er startet.");
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));

        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(
                TeamMembership.create(1L, 10L, TeamRole.STUDENT),
                TeamMembership.create(1L, 20L, TeamRole.INSTRUCTOR)));

        MemberInfo student = mockMember(10L, "Jens", "Hansen");
        MemberInfo instructor = mockMember(20L, "Peter", "Hansen");

        when(memberApi.getMembers(List.of(10L, 20L))).thenReturn(List.of(student, instructor));


        TeamDetailResponse result = teamService.getDetails(1L);


        assertThat(result.students()).extracting(TeamMemberResponse::id)
                .doesNotContain(20L);

        assertThat(result.instructors()).extracting(TeamMemberResponse::id)
                .containsExactly(20L);

    }

    @Test
    void getDetails_unknownTeam_throwsNotFoundException() {
        when(teamRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.getDetails(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Holdet findes ikke.");

        verify(memberApi, never()).getMembers(any());
    }

    @Test
    void getTeam_knownTeam_returnsName(){
        Team team = Team.create("Begyndere", null);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));

        TeamInfo result = teamService.getTeam(1L);

        assertThat(result.name()).isEqualTo("Begyndere");
    }

    @Test
    void getTeam_unknownTeam_throwsNotFoundException() {
        when(teamRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.getTeam(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Holdet findes ikke.");
    }

    @Test
    void addStudent_savesMembershipAsStudent() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.existsByTeamIdAndMemberId(1L, 10L)).thenReturn(false);


        teamService.addStudent(1L, 10L);


        verify(teamMembershipRepository).save(any(TeamMembership.class));
    }

    @Test
    void addStudent_memberAlreadyOnTeam_throwsConflictException() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.existsByTeamIdAndMemberId(1L, 10L)).thenReturn(true);


        assertThatThrownBy(() -> teamService.addStudent(1L, 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Medlemmet er allerede på holdet.");


        verify(teamMembershipRepository, never()).save(any());

    }

    @Test
    void addStudent_unknownTeam_throwsNotFoundException() {
        when(teamRepository.existsById(1L)).thenReturn(false);


        assertThatThrownBy(() -> teamService.addStudent(1L, 10L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Holdet findes ikke.");


        verify(teamMembershipRepository, never()).save(any());
    }

    @Test
    void addStudent_unknownMember_throwsNotFoundException() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(memberApi.getMember(10L)).thenThrow(new NotFoundException("Medlemmet blev ikke fundet."));


        assertThatThrownBy(() -> teamService.addStudent(1L, 10L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Medlemmet blev ikke fundet.");


        verify(teamMembershipRepository, never()).save(any());
    }

    @Test
    void removeStudent_deletesOnlyTheMembership() {
        TeamMembership membership = TeamMembership.create(1L, 10L, TeamRole.STUDENT);

        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamIdAndMemberId(1L, 10L)).thenReturn(Optional.of(membership));

        teamService.removeStudent(1L, 10L);

        verify(teamMembershipRepository).delete(membership);
        verifyNoInteractions(memberApi);
    }

    @Test
    void removeStudent_memberIsNotStudentOnTeam_throwsNotFoundException() {
        TeamMembership instructor = TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR);

        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamIdAndMemberId(1L, 10L)).thenReturn(Optional.of(instructor));

        assertThatThrownBy(() -> teamService.removeStudent(1L, 10L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Medlemmet er ikke på holdet.");

        verify(teamMembershipRepository, never()).delete(any());
    }

    @Test
    void getMembersWithoutTeam_memberOnOneTeam_isNotIncluded() {
        when(teamMembershipRepository.findDistinctMemberIds()).thenReturn(List.of(10L));

        MemberInfo onTeam = mockMember(10L, "Jens", "Hansen");
        MemberInfo withoutTeam = mockMember(20L, "Peter", "Hansen");

        when(memberApi.getAllMembers()).thenReturn(List.of(onTeam, withoutTeam));


        List<TeamMemberResponse> result = teamService.getMembersWithoutTeam();


        assertThat(result).extracting(TeamMemberResponse::id)
                .doesNotContain(10L);

        assertThat(result).extracting(TeamMemberResponse::id)
                .containsExactly(20L);
    }

    @Test
    void getMembersWithoutTeam_noMembers_returnsEmptyList() {
        when(teamMembershipRepository.findDistinctMemberIds()).thenReturn(List.of());
        when(memberApi.getAllMembers()).thenReturn(List.of());


        List<TeamMemberResponse> result = teamService.getMembersWithoutTeam();


        assertThat(result).isEmpty();
    }

    @Test
    void getMembersWithoutTeam_allWithoutTeam_returnsAllSorted() {
        when(teamMembershipRepository.findDistinctMemberIds()).thenReturn(List.of());

        MemberInfo bo = mockMember(10L, "bo", "Nielsen");
        MemberInfo andersJensen = mockMember(11L, "Anders", "Jensen");
        MemberInfo andersAndersen = mockMember(12L, "anders", "Andersen");

        when(memberApi.getAllMembers()).thenReturn(List.of(bo, andersJensen, andersAndersen));


        List<TeamMemberResponse> result = teamService.getMembersWithoutTeam();


        assertThat(result).extracting(TeamMemberResponse::id)
                .containsExactly(12L, 11L, 10L);
    }

    @Test
    void getAvailableMembers_memberOnOtherTeam_isIncluded() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(
                TeamMembership.create(1L, 20L, TeamRole.STUDENT)));

        MemberInfo onOtherTeam = mockMember(10L, "Jens", "Hansen");
        MemberInfo onThisTeam = mockMember(20L, "Peter", "Hansen");
        MemberInfo withoutTeam = mockMember(30L, "Anna", "Nielsen");

        when(memberApi.getAllMembers()).thenReturn(List.of(onOtherTeam, onThisTeam, withoutTeam));


        List<TeamMemberResponse> result = teamService.getAvailableMembers(1L);


        assertThat(result).extracting(TeamMemberResponse::id)
                .containsExactlyInAnyOrder(10L, 30L);
    }

    @Test
    void getAvailableMembers_instructorOnTeam_isNotIncluded() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(
                TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR)));

        MemberInfo instructor = mockMember(10L, "Jens", "Hansen");
        MemberInfo other = mockMember(20L, "Peter", "Hansen");

        when(memberApi.getAllMembers()).thenReturn(List.of(instructor, other));


        List<TeamMemberResponse> result = teamService.getAvailableMembers(1L);


        assertThat(result).extracting(TeamMemberResponse::id)
                .containsExactly(20L);
    }

    @Test
    void getAvailableMembers_returnsSortedByName() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of());

        MemberInfo bo = mockMember(10L, "bo", "Nielsen");
        MemberInfo andersJensen = mockMember(11L, "Anders", "Jensen");
        MemberInfo andersAndersen = mockMember(12L, "anders", "Andersen");

        when(memberApi.getAllMembers()).thenReturn(List.of(bo, andersJensen, andersAndersen));


        List<TeamMemberResponse> result = teamService.getAvailableMembers(1L);


        assertThat(result).extracting(TeamMemberResponse::id)
                .containsExactly(12L, 11L, 10L);
    }

    @Test
    void getAvailableMembers_unknownTeam_throwsNotFound() {
        when(teamRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> teamService.getAvailableMembers(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Holdet findes ikke.");

        verify(memberApi, never()).getAllMembers();
    }

    @Test
    void getInstructorCandidates_returnsOnlyInstructorsNotAlreadyOnTeam() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(accountApi.getAccountIdsByRole(Role.INSTRUCTOR)).thenReturn(List.of(100L, 200L));

        MemberInfo onTeam = mockMember(10L, "Jens", "Hansen");
        MemberInfo available = mockMember(20L, "Peter", "Hansen");

        when(memberApi.getMembersByAccountIds(List.of(100L, 200L))).thenReturn(List.of(onTeam, available));
        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(
                TeamMembership.create(1L, 10L, TeamRole.STUDENT)));


        List<TeamMemberResponse> result = teamService.getInstructorCandidates(1L);


        assertThat(result).extracting(TeamMemberResponse::id)
                .containsExactly(20L);
    }

    @Test
    void addInstructor_savesMembershipAsInstructor() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(accountApi.getAccountIdsByRole(Role.INSTRUCTOR)).thenReturn(List.of(100L));

        MemberInfo instructor = mockMember(10L, "Peter", "Hansen");

        when(memberApi.getMembersByAccountIds(List.of(100L))).thenReturn(List.of(instructor));
        when(teamMembershipRepository.existsByTeamIdAndMemberId(1L, 10L)).thenReturn(false);


        teamService.addInstructor(1L, 10L);


        verify(teamMembershipRepository).save(any(TeamMembership.class));
    }

    @Test
    void addInstructor_memberWithoutInstructorAccount_throwsInvalidInputException() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(accountApi.getAccountIdsByRole(Role.INSTRUCTOR)).thenReturn(List.of(100L));

        MemberInfo otherInstructor = mockMember(20L, "Peter", "Hansen");

        when(memberApi.getMembersByAccountIds(List.of(100L))).thenReturn(List.of(otherInstructor));

        assertThatThrownBy(() -> teamService.addInstructor(1L, 10L))
                .isInstanceOf(InvalidInputException.class)
                .hasMessage("Medlemmet har ikke instruktør-rollen.");

        verify(teamMembershipRepository, never()).save(any());
    }

    @Test
    void addInstructor_memberAlreadyOnTeam_throwsConflictException() {
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(accountApi.getAccountIdsByRole(Role.INSTRUCTOR)).thenReturn(List.of(100L));

        MemberInfo instructor = mockMember(10L, "Peter", "Hansen");

        when(memberApi.getMembersByAccountIds(List.of(100L))).thenReturn(List.of(instructor));
        when(teamMembershipRepository.existsByTeamIdAndMemberId(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> teamService.addInstructor(1L, 10L))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Medlemmet er allerede på holdet.");

        verify(teamMembershipRepository, never()).save(any());
    }

    @Test
    void removeInstructor_deletesOnlyTheMembership() {
        TeamMembership membership = TeamMembership.create(1L, 10L, TeamRole.INSTRUCTOR);

        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamIdAndMemberId(1L, 10L)).thenReturn(Optional.of(membership));

        teamService.removeInstructor(1L, 10L);

        verify(teamMembershipRepository).delete(membership);
        verifyNoInteractions(memberApi);
    }

    @Test
    void removeInstructor_memberIsNotInstructorOnTeam_throwsNotFoundException() {
        TeamMembership student = TeamMembership.create(1L, 10L, TeamRole.STUDENT);

        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamIdAndMemberId(1L, 10L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> teamService.removeInstructor(1L, 10L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Instruktøren er ikke på holdet.");

        verify(teamMembershipRepository, never()).delete(any());
    }

    @Test
    void getMemberIds_returnsStudentsAndInstructors() {
        //Arrange
        when(teamRepository.existsById(1L)).thenReturn(true);
        when(teamMembershipRepository.findByTeamId(1L)).thenReturn(List.of(TeamMembership.create(1L, 10L, TeamRole.STUDENT),
                TeamMembership.create(1L, 20L, TeamRole.INSTRUCTOR)));

        //Act
        List<Long> result = teamService.getMemberIds(1L);

        //Assert
        assertThat(result).containsExactly(10L, 20L);
    }

    @Test
    void getMemberIds_unknownTeam_throwsNotFoundException() {
        //Arrange
        when(teamRepository.existsById(99L)).thenReturn(false);

        //Act & Assert
        assertThatThrownBy(() -> teamService.getMemberIds(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Holdet findes ikke.");
    }

    private MemberInfo mockMember(Long id, String firstName, String lastName) {
        MemberInfo member = mock(MemberInfo.class);
        lenient().when(member.id()).thenReturn(id);
        lenient().when(member.firstName()).thenReturn(firstName);
        lenient().when(member.lastName()).thenReturn(lastName);
        return member;
    }
}