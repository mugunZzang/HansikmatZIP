package com.spring.app.mypage.kth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.spring.app.member.kth.domain.CustomUserDetails_kth;
import com.spring.app.member.kth.domain.MemberDTO_kth;
import com.spring.app.mypage.kth.service.MypageService_kth;
import com.spring.app.index.kth.service.IndexService_kth;

@Component
public class MypageSidebar_kth {

    @Autowired
    private MypageService_kth service;

    @Autowired
    private IndexService_kth indexService;


    // 일반 회원 마이페이지 사이드바 정보 조회
    public void setSidebarInfo(
            Authentication authentication, Model model) {

        model.addAttribute("activeEvents",
                indexService.getActiveEvents());

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                        instanceof CustomUserDetails_kth)) {
            return;
        }

        CustomUserDetails_kth principal =
                (CustomUserDetails_kth) authentication.getPrincipal();

        long userseq = principal.getUserseq();

        setMemberInfo(userseq, principal.getNickname(), model);
    }


    // 관리자 회원 활동 조회용 사이드바
    public void setSidebarInfo(
            long userseq, Authentication authentication, Model model) {

        // 관리자 권한 확인
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getAuthorities().stream()
                    .noneMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {

            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        // 조회 대상 회원 정보
        MemberDTO_kth member = service.getProfile(userseq);

        if (member == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        model.addAttribute("activeEvents",
                indexService.getActiveEvents());

        setMemberInfo(userseq, member.getNickname(), model);
    }


    // 공통 회원 정보 조회
    private void setMemberInfo(
            long userseq, String nickname, Model model) {

        model.addAttribute("nickname", nickname);

        model.addAttribute("profileFilename",
                service.getProfileFilename(userseq));

        model.addAttribute("summary",
                service.getSummary(userseq));

        model.addAttribute("recipeCount",
                service.getRecipeCount(userseq));

        model.addAttribute("followerCount",
                service.getFollowerCount(userseq));

        model.addAttribute("followingCount",
                service.getFollowingCount(userseq));
    }

}