package dk.ek.eksamensprojekt.member;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/members")
class MemberController {

    private final MemberService memberService;

    MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    ResponseEntity<List<MemberResponse>> getAll(@RequestParam(required = false) String name) {

       List<MemberResponse> memberList = memberService.getAll(name);

        return ResponseEntity.ok(memberList);
    }


}
