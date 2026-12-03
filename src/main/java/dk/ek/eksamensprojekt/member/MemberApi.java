package dk.ek.eksamensprojekt.member;

import java.util.Collection;
import java.util.List;

public interface MemberApi {


    MemberInfo getMember(Long id);

    List<MemberInfo> getMembers(Collection<Long> ids);

    List<MemberInfo> getAllMembers();

    Long createMember(Long accountId, NewMember member);

    List<MemberInfo> getMembersByAccountIds(Collection<Long> accountIds);
}
