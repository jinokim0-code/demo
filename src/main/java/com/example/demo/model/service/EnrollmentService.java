package com.example.demo.model.service;

import java.util.Set;
import java.util.TreeSet;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import com.example.demo.model.dto.Notification;
import com.example.demo.model.dto.SeatMessage;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.domain.Enrollment;
import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.repository.EnrollmentRepository;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

@Service // [11주차] 단계 4 : 신청 서비스
public class EnrollmentService {
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private MemberRepository memberRepository;

    @Autowired // [12주차] 이벤트 발행 (보내기는 커밋 뒤에 RealtimeNotifier 가)
    private ApplicationEventPublisher eventPublisher;

    // 내 신청 내역
    public List<Enrollment> findMine(String username) {
        return enrollmentRepository.findByMember_UsernameOrderByIdDesc(username);
    }

    // 단계 4 : 바구니의 모집글을 한 번에 신청 확정
    @Transactional // 단계 5 : 하나라도 실패하면 모두 취소 (롤백)
    public int confirm(String username, Collection<Long> postIds) {
        if (postIds.isEmpty()) {
            throw new IllegalStateException("바구니가 비어 있습니다.");
        }
        Member member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("회원이 존재하지 않습니다."));
        // [13주차 연습] 항상 번호 순서대로 잠근다 → 교착 상태 방지 (중복 번호도 제거)
        Set<Long> ordered = new TreeSet<>(postIds);
        for (Long postId : ordered) {
            // ① 검사
            Post post = postRepository.findByIdForUpdate(postId) // [13주차] 잠그고 읽는다
                    .orElseThrow(() -> new IllegalStateException("삭제된 모집글이 바구니에 있습니다."));
            if (!post.isRecruit()) { // [13주차] API 는 화면을 거치지 않는다 → 서버에서 다시 검사
                throw new IllegalStateException("모집글이 아닙니다 : " + post.getTitle());
            }
            if (enrollmentRepository.existsByMemberAndPost(member, post)) {
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            if (post.isFull()) { // 담을 때는 자리가 있었지만, 그사이 마감됐을 수 있다
                throw new IllegalStateException("정원이 마감되었습니다 : " + post.getTitle());
            }
            // ② 저장
            Enrollment enrollment = new Enrollment();
            enrollment.setMember(member);
            enrollment.setPost(post);
            enrollment.setCreatedAt(LocalDateTime.now());
            try {
                enrollmentRepository.save(enrollment); // INSERT 신청 내역
            } catch (DataIntegrityViolationException e) { // [13주차] UNIQUE 위반 = 같은 신청이 동시에 들어왔다
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            // ③ 차감
            post.setAppliedCount(post.getAppliedCount() + 1);
            postRepository.save(post); // UPDATE 신청 인원 + 1 (남은 자리 - 1)

            // [12주차] 남은 자리 + 글쓴이 알림
            eventPublisher.publishEvent(SeatMessage.from(post));
            notifyWriter(post, member, " 에 신청했습니다. (" + post.getAppliedCount() + "/" + post.getCapacity() + ")");
        }
        return ordered.size();
    }

    // [11주차 연습①] 신청 취소 : 본인 것만, 삭제 + 인원 감소를 한 트랜잭션으로
    @Transactional
    public boolean cancel(Long enrollmentId, String username) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId).orElse(null);
        if (enrollment == null) {
            return false; // 이미 취소됨
        }
        if (!enrollment.getMember().getUsername().equals(username)) {
            throw new AccessDeniedException("본인의 신청만 취소할 수 있습니다."); // 403
        }
        // 신청과 같은 잠금을 잡아야 인원 수가 덮어써지지 않는다
        Post post = postRepository.findByIdForUpdate(enrollment.getPost().getId()).orElseThrow();
        if (enrollmentRepository.deleteIfExists(enrollmentId) == 0) {
            return false; // 동시에 들어온 다른 요청이 먼저 취소했다 → 인원은 줄이지 않는다
        }
        post.setAppliedCount(post.getAppliedCount() - 1); // save() 없이 변경 감지

        // [12주차 연습①] 취소도 실시간으로
        eventPublisher.publishEvent(SeatMessage.from(post));
        notifyWriter(post, enrollment.getMember(), " 신청을 취소했습니다.");
        return true;
    }

    // 모집글 쓴 사람에게 알림 (본인 글이면 생략)
    private void notifyWriter(Post post, Member member, String action) {
        String writer = post.getAuthor().getUsername();
        if (!writer.equals(member.getUsername())) {
            eventPublisher.publishEvent(new Notification(writer,
                    member.getName() + "님이 '" + post.getTitle() + "'" + action, post.getId()));
        }
    }
}