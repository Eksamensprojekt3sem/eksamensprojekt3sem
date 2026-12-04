package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.common.NotFoundException;
import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradingServiceTest {

    @Mock
    private GradingRepository gradingRepository;

    @Mock
    private MemberApi memberApi;

    @InjectMocks
    private GradingService gradingService;

    @Test
    void returnsGradingsInRepositoryOrder() {
        // Arrange
        Long memberId = 1L;

        Grading newest = mock(Grading.class);
        Grading oldest = mock(Grading.class);

        when(newest.getId()).thenReturn(2L);
        when(newest.getGrade()).thenReturn(BeltGrade.KYU_3);
        when(newest.getGradedOn()).thenReturn(LocalDate.of(2026, 8, 20));
        when(newest.getResult()).thenReturn(GradingResult.PASSED_KALI);
        when(newest.getComment()).thenReturn("Flot udvikling.");

        when(oldest.getId()).thenReturn(1L);
        when(oldest.getGrade()).thenReturn(BeltGrade.KYU_4);
        when(oldest.getGradedOn()).thenReturn(LocalDate.of(2026, 1, 10));
        when(oldest.getResult()).thenReturn(GradingResult.PASSED);
        when(oldest.getComment()).thenReturn(null);

        when(memberApi.getMember(memberId))
                .thenReturn(mock(MemberInfo.class));

        when(gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(memberId))
                .thenReturn(List.of(newest, oldest));

        List<GradingResponse> expected = List.of(
                new GradingResponse(
                        2L,
                        BeltGrade.KYU_3,
                        LocalDate.of(2026, 8, 20),
                        GradingResult.PASSED_KALI,
                        "Flot udvikling."
                ),
                new GradingResponse(
                        1L,
                        BeltGrade.KYU_4,
                        LocalDate.of(2026, 1, 10),
                        GradingResult.PASSED,
                        null
                )
        );

        // Act
        List<GradingResponse> result =
                gradingService.getByMember(memberId);

        // Assert
        assertEquals(expected, result);

        verify(memberApi).getMember(memberId);
        verify(gradingRepository)
                .findByMemberIdOrderByGradedOnDescIdDesc(memberId);
    }

    @Test
    void returnsEmptyListWhenMemberHasNoGradings() {
        // Arrange
        Long memberId = 1L;

        when(memberApi.getMember(memberId))
                .thenReturn(mock(MemberInfo.class));

        when(gradingRepository
                .findByMemberIdOrderByGradedOnDescIdDesc(memberId))
                .thenReturn(List.of());

        // Act
        List<GradingResponse> result =
                gradingService.getByMember(memberId);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void throwsNotFoundExceptionWhenMemberDoesNotExist() {
        // Arrange
        Long memberId = 99L;

        when(memberApi.getMember(memberId))
                .thenThrow(new NotFoundException(
                        "Medlemmet findes ikke."
                ));

        // Act & Assert
        assertThrows(NotFoundException.class, () ->
                gradingService.getByMember(memberId));

        verify(gradingRepository, never())
                .findByMemberIdOrderByGradedOnDescIdDesc(anyLong());
    }

    @Test
    void createSaveAndReturnsResponse() {
        //Arrange
        Long memberId = 1L;
        CreateGradingRequest request = new CreateGradingRequest(
                BeltGrade.KYU_5, LocalDate.of(2026, 11, 15), GradingResult.PASSED_KALI, "Flot præsentation");

        when(memberApi.getMember(memberId)).thenReturn(mock(MemberInfo.class));

        when(gradingRepository.save(any(Grading.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        GradingResponse result = gradingService.create(memberId, request);

        //Assert
        assertEquals(BeltGrade.KYU_5, result.grade());
        assertEquals(LocalDate.of(2026, 11, 15), result.gradedOn());
        assertEquals(GradingResult.PASSED_KALI, result.result());
        assertEquals("Flot præsentation", result.comment());

    }

    @Test
    void createStoresBlankCommentAsNull() {
        //Arrange
        Long memberId = 1L;
        CreateGradingRequest request = new CreateGradingRequest(
                BeltGrade.KYU_5, LocalDate.of(2026, 11, 15), GradingResult.PASSED_KALI, " ");

        when(memberApi.getMember(memberId)).thenReturn(mock(MemberInfo.class));

        when(gradingRepository.save(any(Grading.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //Act
        GradingResponse result = gradingService.create(memberId, request);

        //Assert
        assertEquals(BeltGrade.KYU_5, result.grade());
        assertEquals(LocalDate.of(2026, 11, 15), result.gradedOn());
        assertEquals(GradingResult.PASSED_KALI, result.result());
        assertNull(result.comment());
    }

    @Test
    void createThrowsNotFoundWhenMemberDoesNotExist() {
        //Arrange
        Long memberId = 99L;
        CreateGradingRequest request = new CreateGradingRequest(
                BeltGrade.KYU_5, LocalDate.of(2026, 11, 15), GradingResult.PASSED_KALI, "Flot præsentation");
        when(memberApi.getMember(memberId)).thenThrow(new NotFoundException("Medlemmet findes ikke"));

        //Act & Assert
        assertThrows(NotFoundException.class, () -> gradingService.create(memberId, request));

        verify(gradingRepository, never()).save(any());

    }
}
