package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    MemberRepository memberRepository;

    @Mock
    AccountApi accountApi;

    @InjectMocks
    MemberService memberService;

    @Test
    void memberCanSeeOwnMember() {
        // Arrange
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(1L);
        when(member.getAccountId()).thenReturn(7L);
        when(member.getFirstName()).thenReturn("Lone");
        when(member.getLastName()).thenReturn("Jensen");
        when(member.getBeltGrade()).thenReturn(BeltGrade.KYU_5);
        when(member.ageOn(any(LocalDate.class))).thenReturn(43);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(accountApi.getAccountId("lone@example.dk")).thenReturn(7L);

        // Act
        MemberResponse result = memberService.getById(1L, "lone@example.dk", false);

        // Assert
        assertEquals(new MemberResponse(1L, "Lone", "Jensen", BeltGrade.KYU_5, 43), result);
    }

    @Test
    void getByIdThrowsWhenMemberDoesNotExist() {
        // Arrange
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(NotFoundException.class, () -> memberService.getById(99L, "lone@example.dk", false));
    }

    @Test
    void parentCanSeeOwnChild() {
        // Arrange
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(3L);
        when(member.getAccountId()).thenReturn(5L);
        when(member.getFirstName()).thenReturn("Lasse");
        when(member.getLastName()).thenReturn("Nordvik");
        when(member.getBeltGrade()).thenReturn(BeltGrade.KYU_2);
        when(member.ageOn(any(LocalDate.class))).thenReturn(34);
        when(memberRepository.findById(3L)).thenReturn(Optional.of(member));
        when(accountApi.getAccountId("morten@example.dk")).thenReturn(5L);

        // Act
        MemberResponse result = memberService.getById(3L, "morten@example.dk", false);

        // Assert
        assertEquals(new MemberResponse(3L, "Lasse", "Nordvik", BeltGrade.KYU_2, 34), result);
    }

    @Test
    void memberCannotSeeOtherMember() {
        // Arrange
        Member member = mock(Member.class);
        when(member.getAccountId()).thenReturn(20L);
        when(memberRepository.findById(17L)).thenReturn(Optional.of(member));
        when(accountApi.getAccountId("noah@example.dk")).thenReturn(9L);

        // Act + Assert
        assertThrows(NotFoundException.class,
                () -> memberService.getById(17L, "noah@example.dk", false));
    }

    @Test
    void instructorCanSeeAnyMember() {
        // Arrange
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(4L);
        when(member.getFirstName()).thenReturn("Louise");
        when(member.getLastName()).thenReturn("Nielsen");
        when(member.getBeltGrade()).thenReturn(BeltGrade.KYU_6);
        when(member.ageOn(any(LocalDate.class))).thenReturn(20);
        when(memberRepository.findById(4L)).thenReturn(Optional.of(member));

        // Act
        MemberResponse result = memberService.getById(4L, "instructor@example.dk", true);

        // Assert
        assertEquals(new MemberResponse(4L, "Louise", "Nielsen", BeltGrade.KYU_6, 20), result);
    }

    @Test
    void adminCanSeeAnyMember() {
        // Arrange
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(5L);
        when(member.getFirstName()).thenReturn("Nicklas");
        when(member.getLastName()).thenReturn("Madsen");
        when(member.getBeltGrade()).thenReturn(BeltGrade.KYU_10);
        when(member.ageOn(any(LocalDate.class))).thenReturn(10);
        when(memberRepository.findById(5L)).thenReturn(Optional.of(member));

        // Act
        MemberResponse result = memberService.getById(5L, "admin@example.dk", true);

        // Assert
        assertEquals(new MemberResponse(5L, "Nicklas", "Madsen", BeltGrade.KYU_10, 10), result);
    }

    @Test
    void createMemberSavesMemberAtLowestBeltAndReturnsId() {
        // Arrange
        Member saved = mock(Member.class);
        when(saved.getId()).thenReturn(42L);
        when(memberRepository.save(any(Member.class))).thenReturn(saved);

        // Act
        Long id = memberService.createMember(3L, new NewMember("Anna", "Andersen",
                LocalDate.of(1980, 1, 1), "Testvej 1", "2500", "Valby", null));

        // Assert
        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(captor.capture());
        assertEquals(42L, id);
        assertEquals(3L, captor.getValue().getAccountId());
        assertEquals(BeltGrade.KYU_10, captor.getValue().getBeltGrade());
    }

    @Test
    void updateBeltGradeThrowsWhenMemberDoesNotExist() {
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> memberService.updateBeltGrade(99L, BeltGrade.KYU_2));
    }

    @Test
    void updateBeltGradeChangesGrade() {
        Member member = Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.KYU_8);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        memberService.updateBeltGrade(1L, BeltGrade.KYU_7);

        assertEquals(BeltGrade.KYU_7, member.getBeltGrade());
    }

    @Test
    void updateBeltGradeWithNullThrowsInvalidInput() {
        Member member = Member.create(1L, "Peter", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.KYU_8);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        assertThrows(InvalidInputException.class, () -> memberService.updateBeltGrade(1L, null));
    }
}
