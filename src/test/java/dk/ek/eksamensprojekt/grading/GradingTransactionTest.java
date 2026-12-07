package dk.ek.eksamensprojekt.grading;

import dk.ek.eksamensprojekt.member.BeltGrade;
import dk.ek.eksamensprojekt.member.MemberApi;
import dk.ek.eksamensprojekt.member.MemberInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@SpringBootTest
class GradingTransactionTest {

    @Autowired
    private GradingService gradingService;

    @Autowired
    private GradingRepository gradingRepository;

    @MockitoSpyBean
    private MemberApi memberApi;

    @Test
    void rollsBackGradingWhenBeltUpdateFails() {
        //Arrange
        MemberInfo memberInfo = memberApi.getAllMembers().stream()
                .filter(m -> m.firstName().equals("Petra")).findFirst().orElseThrow();
        long before = gradingRepository.count();
        doThrow(new RuntimeException("Fejl")).when(memberApi).updateBeltGrade(any(), any());
        CreateGradingRequest request = new CreateGradingRequest(BeltGrade.KYU_9, LocalDate.now(), GradingResult.PASSED, null);

        //Act & Assert
        assertThrows(RuntimeException.class, () -> gradingService.create(memberInfo.id(), request));
        assertEquals(before, gradingRepository.count());
        verify(memberApi).updateBeltGrade(memberInfo.id(), BeltGrade.KYU_9);
    }
}
