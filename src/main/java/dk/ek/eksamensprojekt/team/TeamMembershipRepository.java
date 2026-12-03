package dk.ek.eksamensprojekt.team;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

interface TeamMembershipRepository extends JpaRepository<TeamMembership, Long> {
    /** All memberships on a specific team. */
    List<TeamMembership> findByTeamId(Long teamId);

    /** The membership of this specific member on this specific team, if there is one. */
    Optional<TeamMembership> findByTeamIdAndMemberId(Long teamId, Long memberId);

    /** Whether this specific member is on this specific team. */
    boolean existsByTeamIdAndMemberId(Long teamId, Long memberId);

    /** The ids of all members on at least one team, each id once. */
    @Query("select distinct tm.memberId from TeamMembership tm")
    List<Long> findDistinctMemberIds();
}
