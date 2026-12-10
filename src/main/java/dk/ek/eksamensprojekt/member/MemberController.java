package dk.ek.eksamensprojekt.member;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/{id}")
    ResponseEntity<MemberResponse> getMember(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        boolean staff = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_INSTRUCTOR") || role.equals("ROLE_ADMIN"));

        MemberResponse member = memberService.getById(id, email, staff);

        return ResponseEntity.ok(member);
    }

    @GetMapping("/mine")
    ResponseEntity<MemberResponse> getMine(Authentication authentication) {
        String email = authentication.getName();

        MemberResponse member = memberService.getMine(email);
        return ResponseEntity.ok(member);
    }

    @PostMapping("/children")
    ResponseEntity<MemberResponse> createChild(Authentication authentication, @Valid @RequestBody CreateChildRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.createChild(authentication.getName(), request));
    }

    @GetMapping("/children")
    ResponseEntity<List<MemberResponse>> getAllChildMembers(Authentication authentication) {
        return ResponseEntity.ok(memberService.getChildren(authentication.getName()));
    }
}
