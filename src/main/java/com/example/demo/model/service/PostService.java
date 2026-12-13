package com.example.demo.model.service;

import java.nio.charset.StandardCharsets;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.example.demo.model.repository.EnrollmentRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.dto.PostForm;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

@Service // 게시판 서비스
public class PostService {
    @Autowired
    private PostRepository postRepository;
    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private FileStore fileStore; // [11주차] 포스터 저장

    public List<Post> findAll() { // 전체 목록 (최신 글이 위로)
        return postRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // [연습②] 내가 쓴 글 (최신 글이 위로) + [10주차 연습①] 10개씩
    public Page<Post> findMine(String username, int page) {
        return postRepository.findByAuthor_Username(username, pageRequest(page));
    }

    public Post write(PostForm form, String username) { // 글쓰기 (작성자 = 로그인한 회원)
        validate(form);
        Member author = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다."));
        Post post = new Post();
        post.setTitle(form.getTitle().trim());
        post.setContent(form.getContent());
        post.setAuthor(author); // 작성자는 화면이 아니라 서버가 정한다
        post.setCreatedAt(LocalDateTime.now());
        post.setCapacity(form.getCapacity()); // [11주차] null 이면 일반 글
        post.setPosterFile(fileStore.save(form.getPoster())); // [11주차] 파일이 없으면 null
        return postRepository.save(post); // INSERT
    }

    private void validate(PostForm form) { // 입력 검사
        if (form.getCapacity() != null && (form.getCapacity() < 1 || form.getCapacity() > 100)) {
            throw new IllegalArgumentException("모집 인원은 1~100명으로 입력하세요.");
        }
        if (form.getTitle() == null || form.getTitle().isBlank()
                || form.getContent() == null || form.getContent().isBlank()) {
            throw new IllegalArgumentException("제목과 내용을 모두 입력하세요.");
        }
        if (form.getContent().getBytes(StandardCharsets.UTF_8).length > 65535) {
            throw new IllegalArgumentException("내용이 너무 깁니다. (한글 약 2만 자까지)");
        }
        if (form.getTitle().trim().length() > 100) {
            throw new IllegalArgumentException("제목은 100자까지 입력할 수 있습니다.");
        }
    }

    public static final int PAGE_SIZE = 10; // 한 페이지에 보여 줄 글 수

    // [10주차] 페이지 목록 + 검색 (검색어가 없으면 전체)
    public Page<Post> findPage(String keyword, String type, int page) {
        PageRequest pageable = pageRequest(page);
        if (keyword == null || keyword.isBlank()) { // 앞이 true면 뒤를 실행하지 않음
            return postRepository.findAll(pageable);
        }
        if ("writer".equals(type)) { // [10주차 연습②] 작성자 검색
            return postRepository.searchByWriter(keyword.trim(), pageable);
        }
        return postRepository.search(keyword.trim(), pageable); // 검색 결과도 10개씩
    }

    private PageRequest pageRequest(int page) { // 최신 글부터 10개씩
        return PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "id"));
    }

    // [11주차] 단계 3 : 바구니에 담긴 글들 (번호 목록으로 한 번에)
    public List<Post> findAllById(Collection<Long> ids) {
        return postRepository.findAllById(ids); // SELECT ... WHERE id IN (?, ?, ?)
    }

    public Post findById(Long id) { // 글 1개 (없으면 404 → templates/error/404.html)
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "글이 존재하지 않습니다."));
    }

    @Transactional
    public Post read(Long id) { // [연습①] 상세 보기용 : 조회수 1 증가 + 글 1개
        postRepository.increaseViewCount(id); // 먼저 올리고
        return findById(id); // 올라간 값을 읽는다 (없으면 404)
    }

    public Post findForEdit(Long id) { // 수정 화면에 보여 줄 글
        Post post = findById(id);
        checkWriter(post);
        return post;
    }

    public Post edit(Long id, PostForm form) { // 글 수정
        Post post = findForEdit(id);
        validate(form);
        post.setTitle(form.getTitle().trim());
        post.setContent(form.getContent());
        post.setUpdatedAt(LocalDateTime.now()); // 수정 시간 기록
        return postRepository.save(post); // id 가 있으니 UPDATE
    }

    @Transactional
    public void delete(Long id) { // 글 삭제
        // 잠그고 읽는다 : 삭제 중에는 신청·댓글이 끼어들지 못한다
        Post post = postRepository.findByIdForUpdate(id).orElse(null);
        if (post == null) {
            return; // 이미 삭제됨 (버튼 연타)
        }
        if (!isAdmin())
            checkWriter(post); // 관리자는 누구 글이든 삭제 가능
        if (enrollmentRepository.existsByPost(post)) { // [11주차 연습②] 신청자가 있으면 삭제 막기
            throw new IllegalStateException("신청자가 있는 모집글은 삭제할 수 없습니다.");
        }
        postRepository.delete(post); // DELETE
        String poster = post.getPosterFile();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                fileStore.delete(poster); // [11주차 연습②] DB 삭제가 확정된 뒤에 파일 삭제
            }
        });
    }

    private void checkWriter(Post post) { // 로그인한 사람이 글쓴이인지 → 아니면 403
        String loginUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!post.getAuthor().getUsername().equals(loginUsername)) {
            throw new AccessDeniedException("본인이 쓴 글만 수정·삭제할 수 있습니다.");
        }
    }

    private boolean isAdmin() { // 로그인한 사람이 관리자(ROLE_ADMIN)인지
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}