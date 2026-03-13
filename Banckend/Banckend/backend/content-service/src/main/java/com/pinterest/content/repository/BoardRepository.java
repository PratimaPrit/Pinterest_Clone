package com.pinterest.content.repository;

import com.pinterest.content.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    Page<Board> findByUserIdOrderByDisplayOrderAsc(Long userId, Pageable pageable);

    List<Board> findByUserIdAndIsPrivateFalseOrderByDisplayOrderAsc(Long userId);

    Optional<Board> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT b FROM Board b WHERE b.userId = :userId OR b.isPrivate = false")
    Page<Board> findAccessibleBoards(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT MAX(b.displayOrder) FROM Board b WHERE b.userId = :userId")
    Integer findMaxDisplayOrderByUserId(@Param("userId") Long userId);

    boolean existsByUserIdAndName(Long userId, String name);

    @Query("SELECT b FROM Board b WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :query, '%')) AND b.isPrivate = false")
    Page<Board> searchPublicBoards(@Param("query") String query, Pageable pageable);
}
