package com.example.demo.model.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.domain.Enrollment;
import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;

@Repository // [11주차] 단계 4 : 신청 내역 리포지토리
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    // 이미 신청했는지 : SELECT ... WHERE member_id = ? AND post_id = ?
    boolean existsByMemberAndPost(Member member, Post post);

    // [11주차 연습②] 삭제 막기 : 신청자가 있는 모집글 / 신청 내역이 있는 회원
    boolean existsByPost(Post post);

    boolean existsByMember(Member member);

    // 내 신청 내역 (최근 신청이 위로) : member → username 으로 찾기
    List<Enrollment> findByMember_UsernameOrderByIdDesc(String username);

    // 지운 줄 수를 돌려준다 : 이미 지워졌으면 0 (버튼 연타에도 오류가 나지 않는다)
    @Modifying
    @Query("DELETE FROM Enrollment x WHERE x.id = :id")
    int deleteIfExists(@Param("id") Long id);
}
