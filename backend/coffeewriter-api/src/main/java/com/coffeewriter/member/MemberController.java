package com.coffeewriter.member;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/members")

public class MemberController {   

    private final MemberService memberService;

    @PostMapping("/register")
    public ResponseEntity<Void> signup(
    	    @Valid@RequestBody SignupRequestDTO request){
        memberService.signup(request);
       
        return ResponseEntity.ok().build();
        
    }
}