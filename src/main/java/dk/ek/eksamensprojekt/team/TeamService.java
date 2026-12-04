package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.account.Role;
import dk.ek.eksamensprojekt.common.ConflictException;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.MemberApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
class TeamService implements TeamApi {

    private final TeamRepository teamRepository;

    private final TeamMembershipRepository teamMembershipRepository;

    private final MemberApi memberApi;
    private final AccountApi accountApi;

    TeamService(TeamRepository repository, TeamMembershipRepository teamMembershipRepository, MemberApi memberApi, AccountApi accountApi) {
        this.teamRepository = repository;
        this.teamMembershipRepository = teamMembershipRepository;
        this.memberApi = memberApi;
        this.accountApi = accountApi;
    }

    @Transactional
    TeamResponse create(CreateTeamRequest request) {
        String name = request.name().trim();

        if (teamRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Der findes allerede et hold med det navn.");
        }

        Team team = Team.create(name, request.description());
        Team saved = teamRepository.save(team);
        return TeamResponse.from(saved);
    }

    List<TeamResponse> getAll() {

        return teamRepository.findAll().stream()
                .sorted(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER))
                .map(TeamResponse::from)
                .toList();
    }

    TeamDetailResponse getDetails(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Holdet findes ikke."));

        List<TeamMembership> memberships = teamMembershipRepository.findByTeamId(teamId);

        List<Long> memberIds = memberships.stream()
                .map(TeamMembership::getMemberId)
                .toList();

        List<Long> instructorIds = memberships.stream()
                .filter(m -> m.getRole() == TeamRole.INSTRUCTOR)
                .map(TeamMembership::getMemberId)
                .toList();

        List<TeamMemberResponse> members = memberApi.getMembers(memberIds).stream()
                .map(TeamMemberResponse::from)
                .sorted(Comparator.comparing(TeamMemberResponse::firstName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(TeamMemberResponse::lastName, String.CASE_INSENSITIVE_ORDER))
                .toList();

        List<TeamMemberResponse> instructors = members.stream()
                .filter(m -> instructorIds.contains(m.id()))
                .toList();

        List<TeamMemberResponse> students = members.stream()
                .filter(m -> !instructorIds.contains(m.id()))
                .toList();

        return new TeamDetailResponse(team.getId(), team.getName(), team.getDescription(), students, instructors);
    }

    @Transactional
    void addStudent(Long teamId, Long memberId) {
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Holdet findes ikke.");
        }

        memberApi.getMember(memberId);

        if (teamMembershipRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ConflictException("Medlemmet er allerede på holdet.");
        }

        teamMembershipRepository.save(TeamMembership.create(teamId, memberId, TeamRole.STUDENT));
    }

    @Transactional
    void removeStudent(Long teamId, Long memberId) {
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Holdet findes ikke.");
        }

        TeamMembership membership = teamMembershipRepository.findByTeamIdAndMemberId(teamId, memberId)
                .filter(m -> m.getRole() == TeamRole.STUDENT)
                .orElseThrow(() -> new NotFoundException("Medlemmet er ikke på holdet."));

        teamMembershipRepository.delete(membership);
    }

    List<TeamMemberResponse> getMembersWithoutTeam() {
        List<Long> memberIdsWithTeam = teamMembershipRepository.findDistinctMemberIds();

        return memberApi.getAllMembers().stream()
                .filter(member -> !memberIdsWithTeam.contains(member.id()))
                .map(TeamMemberResponse::from)
                .sorted(Comparator.comparing(TeamMemberResponse::firstName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(TeamMemberResponse::lastName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    List<TeamMemberResponse> getInstructorCandidates(Long teamId) {
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Holdet findes ikke.");
        }

        List<Long> instructorAccountIds = accountApi.getAccountIdsByRole(Role.INSTRUCTOR);

        List<Long> memberIdsOnTeam = teamMembershipRepository.findByTeamId(teamId).stream()
                .map(TeamMembership::getMemberId)
                .toList();


        return memberApi.getMembersByAccountIds(instructorAccountIds).stream()
                .filter(member -> !memberIdsOnTeam.contains(member.id()))
                .map(TeamMemberResponse::from)
                .sorted(Comparator.comparing(TeamMemberResponse::firstName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(TeamMemberResponse::lastName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Transactional
    void addInstructor(Long teamId, Long memberId) {
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Holdet findes ikke.");
        }

        List<Long> instructorAccountIds = accountApi.getAccountIdsByRole(Role.INSTRUCTOR);

        boolean hasInstructorAccount = memberApi.getMembersByAccountIds(instructorAccountIds).stream()
                .anyMatch(member -> member.id().equals(memberId));

        if (!hasInstructorAccount) {
            throw new InvalidInputException("Medlemmet har ikke instruktør-rollen.");
        }

        if (teamMembershipRepository.existsByTeamIdAndMemberId(teamId, memberId)) {
            throw new ConflictException("Medlemmet er allerede på holdet.");
        }

        teamMembershipRepository.save(TeamMembership.create(teamId, memberId, TeamRole.INSTRUCTOR));
    }

    @Transactional
    void removeInstructor(Long teamId, Long memberId) {
        if (!teamRepository.existsById(teamId)) {
            throw new NotFoundException("Holdet findes ikke.");
        }

        TeamMembership membership = teamMembershipRepository.findByTeamIdAndMemberId(teamId, memberId)
                .filter(m -> m.getRole() == TeamRole.INSTRUCTOR)
                .orElseThrow(() -> new NotFoundException("Instruktøren er ikke på holdet."));

        teamMembershipRepository.delete(membership);
    }

    @Override
    public boolean exists(Long teamId) {
        return teamRepository.existsById(teamId);
    }

    @Override
    public List<TeamInfo> getAllTeams() {
        return teamRepository.findAll().stream()
                .map(team -> new TeamInfo(team.getId(), team.getName()))
                .toList();
    }
}