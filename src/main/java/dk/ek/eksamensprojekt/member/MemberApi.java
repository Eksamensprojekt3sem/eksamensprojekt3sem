package dk.ek.eksamensprojekt.member;

import java.util.Collection;
import java.util.List;

public interface MemberApi {


    MemberInfo getMember(Long id);

    List<MemberInfo> getMembers(Collection<Long> ids);

    List<MemberInfo> getAllMembers();

    Long createMember(Long accountId, NewMember member);

    List<MemberInfo> getMembersByAccountIds(Collection<Long> accountIds);

    /**
     * Kontrollerer, om medlemmet er tilknyttet den angivne konto.
     *
     * @param memberId id på medlemmet
     * @param accountId id på kontoen
     * @return true hvis medlemmet tilhører kontoen, ellers false
     * @throws dk.ek.eksamensprojekt.common.NotFoundException hvis medlemmet ikke findes
     */
    boolean isOwnedBy(Long memberId, Long accountId);

    /**
     *
     * @param memberId id på medlemmet
     * @param beltGrade den nye bæltegrad
     * @throws dk.ek.eksamensprojekt.common.NotFoundException hvis medlemmet ikke findes
     * @throws dk.ek.eksamensprojekt.common.InvalidInputException hvis beltGrade er null
    */
    void updateBeltGrade(Long memberId, BeltGrade beltGrade);
}
