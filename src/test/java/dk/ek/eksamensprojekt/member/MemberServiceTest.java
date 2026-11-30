package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.common.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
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
}
