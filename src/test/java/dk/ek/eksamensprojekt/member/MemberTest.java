package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.common.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(2010, 1, 1);

    @Test
    void shouldCreateMemberWithCorrectValue() {

        // Arrange
        Long accountId = 1L;
        String firstName = "Peter";
        String lastName = "Pedal";
        BeltGrade beltGrade = BeltGrade.DAN_1;

        // Act
        Member member = Member.create(accountId, firstName, lastName, BIRTH_DATE,
                "Testvej 1", "2500", "Valby", "010110-1234", beltGrade);

        // Assert
        assertNotNull(member);
        assertNull(member.getId());
        assertEquals(accountId, member.getAccountId());
        assertEquals(firstName, member.getFirstName());
        assertEquals(lastName, member.getLastName());
        assertEquals(BIRTH_DATE, member.getBirthDate());
        assertEquals("Testvej 1", member.getAddress());
        assertEquals("2500", member.getPostalCode());
        assertEquals("Valby", member.getCity());
        assertEquals("0101101234", member.getCpr());
        assertEquals(beltGrade, member.getBeltGrade());
    }

    @Test
    void cprIsOptional() {
        Member member = Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1);

        assertNull(member.getCpr());
    }

    @Test
    void invalidCprThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                "Testvej 1", "2500", "Valby", "12345", BeltGrade.DAN_1));
    }

    @Test
    void futureBirthDateThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> Member.create(1L, "Peter", "Pedal",
                LocalDate.now().plusDays(1), "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1));
    }

    @Test
    void invalidPostalCodeThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                "Testvej 1", "25", "Valby", null, BeltGrade.DAN_1));
    }

    @Test
    void blankAddressThrowsInvalidInput() {
        assertThrows(InvalidInputException.class, () -> Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                " ", "2500", "Valby", null, BeltGrade.DAN_1));
    }

    @Test
    void ageOnTheDayBeforeBirthdayIsStillYounger() {
        Member member = memberBornOnBirthDate();

        assertEquals(15, member.ageOn(LocalDate.of(2025, 12, 31)));
    }

    @Test
    void ageOnBirthdayTurnsOlder() {
        Member member = memberBornOnBirthDate();

        assertEquals(20, member.ageOn(LocalDate.of(2030, 1, 1)));
    }

    @Test
    void ageTheDayAfterBirthdayStaysTheSame() {
        Member member = memberBornOnBirthDate();

        assertEquals(20, member.ageOn(LocalDate.of(2030, 1, 2)));
    }

    @Test
    void ageIsZeroWhenBornToday() {
        Member member = memberBornOnBirthDate();

        assertEquals(0, member.ageOn(LocalDate.of(2010, 1, 1)));
    }

    private Member memberBornOnBirthDate() {
        return Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                "Testvej 1", "2500", "Valby", null, BeltGrade.DAN_1);
    }

    @Test
    void updateBeltGradeChangesGrade() {
        Member member = Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                "Testvej 1", "2500", "Valby", null, BeltGrade.KYU_10);

        member.updateBeltGrade(BeltGrade.KYU_9);

        assertEquals(BeltGrade.KYU_9, member.getBeltGrade());
    }

    @Test
    void updateBeltGradeWithNullThrowsInvalidInput() {
        Member member = Member.create(1L, "Peter", "Pedal", BIRTH_DATE,
                "Testvej 1", "2500", "Valby", null, BeltGrade.KYU_10);

        assertThrows(InvalidInputException.class, () -> member.updateBeltGrade(null));

        assertEquals(BeltGrade.KYU_10, member.getBeltGrade());

    }
}
