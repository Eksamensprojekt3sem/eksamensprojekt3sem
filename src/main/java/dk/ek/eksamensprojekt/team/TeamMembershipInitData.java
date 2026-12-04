package dk.ek.eksamensprojekt.team;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(3)
class TeamMembershipInitData implements CommandLineRunner {

    private final TeamMembershipRepository teamMembershipRepository;
    private final TeamApi teamApi;
    private final MemberApi memberApi;
    private final AccountApi accountApi;

    TeamMembershipInitData(TeamMembershipRepository teamMembershipRepository, TeamApi teamApi,
                           MemberApi memberApi, AccountApi accountApi) {
        this.teamMembershipRepository = teamMembershipRepository;
        this.teamApi = teamApi;
        this.memberApi = memberApi;
        this.accountApi = accountApi;
    }

    @Override
    public void run(String... args) {
        if (teamMembershipRepository.count() > 0) {
            return;
        }

        List<TeamInfo> teams = teamApi.getAllTeams();
        List<MemberInfo> members = memberApi.getAllMembers();

        Long boernehold = teamId(teams, "Børnehold");
        Long begynderhold = teamId(teams, "Begynderhold");
        Long oevede = teamId(teams, "Øvede");
        Long voksenhold = teamId(teams, "Voksenhold");

        Long idaId = memberApi
                .getMembersByAccountIds(List.of(accountApi.getAccountId("instructor@example.dk")))
                .getFirst().id();

        teamMembershipRepository.saveAll(List.of(
                // Børnehold
                student(boernehold, memberId(members, "Emma", "Jensen")),
                student(boernehold, memberId(members, "Lucas", "Jensen")),
                student(boernehold, memberId(members, "Freja", "Nielsen")),
                student(boernehold, memberId(members, "Anders", "Nielsen")),
                // Begynderhold
                student(begynderhold, memberId(members, "Petra", "Jensen")),
                TeamMembership.create(begynderhold, idaId, TeamRole.INSTRUCTOR),
                // Øvede
                student(oevede, memberId(members, "Peter", "Hansen")),
                student(oevede, memberId(members, "Oliver", "Jensen")),
                // Voksenhold (Peter Hansen er på to hold)
                student(voksenhold, memberId(members, "Peter", "Hansen"))
        ));
    }

    private TeamMembership student(Long teamId, Long memberId) {
        return TeamMembership.create(teamId, memberId, TeamRole.STUDENT);
    }

    private Long teamId(List<TeamInfo> teams, String name) {
        return teams.stream()
                .filter(team -> team.name().equals(name))
                .findFirst()
                .orElseThrow()
                .id();
    }

    private Long memberId(List<MemberInfo> members, String firstName, String lastName) {
        return members.stream()
                .filter(member -> member.firstName().equals(firstName) && member.lastName().equals(lastName))
                .findFirst()
                .orElseThrow()
                .id();
    }
}