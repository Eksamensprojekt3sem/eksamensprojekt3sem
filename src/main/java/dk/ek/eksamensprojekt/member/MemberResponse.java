package dk.ek.eksamensprojekt.member;

record MemberResponse(Long id, String firstName, String lastName, BeltGrade beltGrade) {

    static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getBeltGrade());
    }
}