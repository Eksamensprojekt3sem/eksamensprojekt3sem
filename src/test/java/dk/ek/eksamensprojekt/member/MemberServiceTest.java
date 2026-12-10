package dk.ek.eksamensprojekt.member;

import dk.ek.eksamensprojekt.account.AccountApi;
import dk.ek.eksamensprojekt.common.InvalidInputException;
import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.fee.FeeApi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    MemberRepository memberRepository;

    @Mock
    AccountApi accountApi;

    @Mock
    FeeApi feeApi;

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
        when(feeApi.getMonthlyFee(43)).thenReturn(235);

        // Act
        MemberResponse result = memberService.getById(1L, "lone@example.dk", false);

        // Assert
        assertEquals(new MemberResponse(1L, "Lone", "Jensen", BeltGrade.KYU_5, 43, 235), result);
    }

    @Test
    void monthlyFeeFollowsAge() {
        // Arrange
        Member member = mock(Member.class);
        when(member.ageOn(any(LocalDate.class))).thenReturn(12);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(feeApi.getMonthlyFee(12)).thenReturn(185);

        MemberResponse result = memberService.getById(1L, "admin@example.dk", true);

        assertThat(result.monthlyFee()).isEqualTo(185);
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
        when(feeApi.getMonthlyFee(34)).thenReturn(235);

        // Act
        MemberResponse result = memberService.getById(3L, "morten@example.dk", false);

        // Assert
        assertEquals(new MemberResponse(3L, "Lasse", "Nordvik", BeltGrade.KYU_2, 34, 235), result);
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
        when(feeApi.getMonthlyFee(20)).thenReturn(235);

        // Act
        MemberResponse result = memberService.getById(4L, "instructor@example.dk", true);

        // Assert
        assertEquals(new MemberResponse(4L, "Louise", "Nielsen", BeltGrade.KYU_6, 20, 235), result);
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
        when(feeApi.getMonthlyFee(10)).thenReturn(185);

        // Act
        MemberResponse result = memberService.getById(5L, "admin@example.dk", true);

        // Assert
        assertEquals(new MemberResponse(5L, "Nicklas", "Madsen", BeltGrade.KYU_10, 10, 185), result);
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
    void getMembersByAccountIds_returnsMembersForGivenAccounts() {
        Member mette = Member.create(10L, "Mette", "Hansen", LocalDate.of(2000, 1, 1),
                "Testvej 1", "2860", "Søborg", "000000-0000", BeltGrade.KYU_10);
        Member peter = Member.create(11L, "Peter", "Larsen", LocalDate.of(2001, 2, 2),
                "Testvej 2", "2860", "Søborg", "000000-0001", BeltGrade.KYU_10);

        when(memberRepository.findByAccountIdIn(List.of(10L, 11L)))
                .thenReturn(List.of(mette, peter));

        List<MemberInfo> result = memberService.getMembersByAccountIds(List.of(10L, 11L));

        assertThat(result).extracting(MemberInfo::firstName)
                .containsExactly("Mette", "Peter");
    }

    @Test
    void returnsEmptyListForUnknownAccounts() {
        when(memberRepository.findByAccountIdIn(List.of(999L))).thenReturn(List.of());

        List<MemberInfo> result = memberService.getMembersByAccountIds(List.of(999L));

        assertThat(result).isEmpty();
    }

    @Test
    void returnsEmptyListForEmptyInputWithoutQueryingTheDatabase() {
        List<MemberInfo> result = memberService.getMembersByAccountIds(List.of());

        assertThat(result).isEmpty();
        verifyNoInteractions(memberRepository);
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

    @Test
    void isOwnedByReturnsTrueForOwnAccount() {
        // Arrange
        Long memberId = 1L;
        Long accountId = 10L;

        Member member = mock(Member.class);

        when(member.getAccountId()).thenReturn(accountId);
        when(memberRepository.findById(memberId))
                .thenReturn(Optional.of(member));

        // Act
        boolean result = memberService.isOwnedBy(memberId, accountId);

        // Assert
        assertTrue(result);
    }

    @Test
    void isOwnedByReturnsFalseForDifferentAccount() {
        // Arrange
        Long memberId = 1L;
        Long ownerAccountId = 10L;
        Long otherAccountId = 20L;

        Member member = mock(Member.class);

        when(member.getAccountId()).thenReturn(ownerAccountId);
        when(memberRepository.findById(memberId))
                .thenReturn(Optional.of(member));

        // Act
        boolean result = memberService.isOwnedBy(memberId, otherAccountId);

        // Assert
        assertFalse(result);
    }

    @Test
    void isOwnedByThrowsExceptionWhenMemberNotFound() {
        // Arrange
        Long memberId = 99L;
        Long accountId = 10L;

        when(memberRepository.findById(memberId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () ->
                memberService.isOwnedBy(memberId, accountId));
    }

    @Test
    void createChildLinksChildToParentAccountAtKyu10() {
        //Arrange
        when(accountApi.getAccountId("parent@example.dk")).thenReturn(7L);
        when(memberRepository.save(any())).thenAnswer(b -> b.getArgument(0));

        //Act
        MemberResponse response = memberService.createChild("parent@example.dk", childRequest(null));

        //Assert
        ArgumentCaptor<Member> captor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(captor.capture());
        assertEquals(7L, captor.getValue().getAccountId());
        assertEquals(BeltGrade.KYU_10, captor.getValue().getBeltGrade());
        assertEquals(BeltGrade.KYU_10, response.beltGrade());
    }

    @Test
    void createChildThrowsWhenAccountIsUnknown() {
        //Arrange
        when(accountApi.getAccountId("parent@example.dk")).thenThrow(NotFoundException.class);

        //Act + Assert
        assertThrows(NotFoundException.class, () -> memberService.createChild("parent@example.dk", childRequest(null)));
        verify(memberRepository, never()).save(any());
    }

    @Test
    void createChildThrowsWhenCprIsInvalid() {
        //Arrange
        when(accountApi.getAccountId("parent@example.dk")).thenReturn(2L);

        //Act + Assert
        assertThrows(InvalidInputException.class, () -> memberService.createChild("parent@example.dk", childRequest("123")));
        verify(memberRepository, never()).save(any());

    }

    @Test
    void getChildrenReturnsMembersSortedByName() {
        //Arrange
        Member oliver = Member.create(7L, "Oliver", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.KYU_10);
        Member emma = Member.create(7L, "Emma", "Pedal", LocalDate.of(2010, 1, 1), "Testvej 1", "2500", "Valby", null, BeltGrade.KYU_10);
        when(accountApi.getAccountId("parent@example.dk")).thenReturn(7L);
        when(memberRepository.findByAccountId(7L)).thenReturn(List.of(oliver, emma));

        //Act
        List<MemberResponse> members = memberService.getChildren("parent@example.dk");

        //Assert
        assertThat(members).extracting(MemberResponse::firstName).containsExactly("Emma", "Oliver");
    }

    @Test
    void getChildrenReturnsEmptyListWhenAccountHasNoMembers() {
        //Arrange
        when(accountApi.getAccountId("parent@example.dk")).thenReturn(7L);
        when(memberRepository.findByAccountId(7L)).thenReturn(List.of());

        //Act
        List<MemberResponse> memberResponses = memberService.getChildren("parent@example.dk");

        //Assert
        assertThat(memberResponses).isEmpty();

    }

    private CreateChildRequest childRequest(String cpr) {
        return new CreateChildRequest("Emma", "Pedal", LocalDate.of(2016, 5, 1), "Testvej 1", "2500", "Valby", cpr);
    }
}
