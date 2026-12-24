package io.github.angeldragon999.gymplatform.member.api;

import io.github.angeldragon999.gymplatform.member.api.dto.CreateMemberRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    @PostMapping
    public CreateMemberRequest createMember(@RequestBody @Valid CreateMemberRequest request) {
        return request;
    }
}
