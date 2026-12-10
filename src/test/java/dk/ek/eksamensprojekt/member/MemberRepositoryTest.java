package dk.ek.eksamensprojekt.member;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class MemberRepositoryTest {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveMember() {

        // Arrange
        Member member = Member.create(
                1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1
        );

        // Act
        Member savedMember = memberRepository.saveAndFlush(member);
        Long id = savedMember.getId();

        entityManager.clear();

        Member retrievedMember = memberRepository.findById(id)
                .orElseThrow();

        // Assert
        assertNotNull(id);
        assertEquals(1L, retrievedMember.getAccountId());
        assertEquals("Peter", retrievedMember.getFirstName());
        assertEquals("Pedal", retrievedMember.getLastName());
        assertEquals(BeltGrade.DAN_1, retrievedMember.getBeltGrade());
    }

    @Test
    void shouldFindMemberByFirstName() {

        // Arrange
        memberRepository.save(
                Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        memberRepository.save(
                Member.create(2L, "Manden", "Med den Gule Hat", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        // Act
        List<Member> result = memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "Peter", "Peter"
                );

        // Assert
        assertEquals(1, result.size());
        assertEquals("Peter", result.getFirst().getFirstName());
    }

    @Test
    void shouldFindMemberByLastName() {

        // Arrange
        memberRepository.save(
                Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        memberRepository.save(
                Member.create(2L, "Anders", "Jensen", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        // Act
        List<Member> result = memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "Jensen", "Jensen"
                );

        // Assert
        assertEquals(1, result.size());
        assertEquals("Jensen", result.getFirst().getLastName());
    }

    @Test
    void shouldFindMembersByPartialName() {

        // Arrange
        memberRepository.save(
                Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        memberRepository.save(
                Member.create(2L, "Anders", "Petersen", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        memberRepository.save(
                Member.create(3L, "Mikkel", "Jensen", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        // Act
        List<Member> result = memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "Pet", "Pet"
                );

        // Assert
        assertEquals(2, result.size());

        assertTrue(result.stream()
                .anyMatch(member -> member.getFirstName().equals("Peter")));

        assertTrue(result.stream()
                .anyMatch(member -> member.getLastName().equals("Petersen")));
    }

    @Test
    void shouldIgnoreCaseWhenSearching() {

        // Arrange
        memberRepository.save(
                Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        // Act
        List<Member> result = memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "PETER", "PETER"
                );

        // Assert
        assertEquals(1, result.size());
        assertEquals("Peter", result.getFirst().getFirstName());
    }

    @Test
    void shouldReturnEmptyListWhenNoMembersMatch() {

        // Arrange
        memberRepository.save(
                Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        // Act
        List<Member> result = memberRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "Mikkel", "Mikkel"
                );

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void findByAccountIdIn_returnsMembersWithMatchingAccountIds() {
        memberRepository.save(Member.create(10L, "Mette", "Hansen", LocalDate.of(2000, 1, 1),
                "Testvej 1", "2860", "Søborg", "000000-0000", BeltGrade.KYU_10));
        memberRepository.save(Member.create(11L, "Peter", "Larsen", LocalDate.of(2001, 2, 2),
                "Testvej 2", "2860", "Søborg", "000000-0001", BeltGrade.KYU_10));
        memberRepository.save(Member.create(12L, "Sofie", "Nielsen", LocalDate.of(2002, 3, 3),
                "Testvej 3", "2860", "Søborg", "000000-0002", BeltGrade.KYU_10));

        List<Member> result = memberRepository.findByAccountIdIn(List.of(10L, 11L));

        assertThat(result).extracting(Member::getFirstName)
                .containsExactlyInAnyOrder("Mette", "Peter");
    }

    @Test
    void findByAccountIdReturnsOnlyMembersOnThatAccount() {
        // Arrange
        memberRepository.save(
                Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        memberRepository.save(
                Member.create(1L, "Emma", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        memberRepository.save(
                Member.create(2L, "Oliver", "Hansen", LocalDate.of(2008, 5, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1)
        );

        //Act
        List<Member> members = memberRepository.findByAccountId(1L);

        //Assert
        assertThat(members).extracting(Member::getFirstName).containsExactlyInAnyOrder("Peter", "Emma");
    }
}

