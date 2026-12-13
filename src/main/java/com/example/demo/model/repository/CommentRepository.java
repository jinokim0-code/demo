package com.example.demo.model.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.demo.model.domain.Comment;
import com.example.demo.model.domain.Post;
import com.example.demo.model.domain.Member;

@Repository // 댓글 리포지토리
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostOrderByIdAsc(Post post); // 이 글의 댓글 (오래된 순)

    boolean existsByAuthor(Member author); // 이 회원이 쓴 댓글이 있는지

    // 지운 줄 수를 돌려준다 : 이미 지워졌으면 0 (버튼 연타에도 오류가 나지 않는다)
    @Modifying
    @Query("DELETE FROM Comment x WHERE x.id = :id")
    int deleteIfExists(@Param("id") Long id);
}
