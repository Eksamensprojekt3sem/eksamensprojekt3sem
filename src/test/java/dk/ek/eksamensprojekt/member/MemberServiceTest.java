package dk.ek.eksamensprojekt.member;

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

    @InjectMocks
    MemberService memberService;

    @Test
    void getByIdReturnsMember() {
        // Arrange
        Member member = mock(Member.class);
        when(member.getId()).thenReturn(1L);
        when(member.getFirstName()).thenReturn("Lone");
        when(member.getLastName()).thenReturn("Jensen");
        when(member.getBeltGrade()).thenReturn(BeltGrade.KYU_5);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        // Act
        MemberResponse result = memberService.getById(1L);

        // Assert
        assertEquals(new MemberResponse(1L, "Lone", "Jensen", BeltGrade.KYU_5), result);
    }

    @Test
    void getByIdThrowsWhenMemberDoesNotExist() {
        // Arrange
        when(memberRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(NotFoundException.class, () -> memberService.getById(99L));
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
}
