package dk.ek.eksamensprojekt.member;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName,
            String lastName
    );

    Optional<Member> findFirstByAccountId(Long accountId);

    List<Member> findByAccountIdIn(Collection<Long> accountIds);

    List<Member> findByAccountId(Long accountId);
}
