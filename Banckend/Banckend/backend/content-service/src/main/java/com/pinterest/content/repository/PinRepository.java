package com.pinterest.content.repository;

import com.pinterest.content.entity.Pin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PinRepository extends JpaRepository<Pin, Long> {

       Page<Pin> findByUserIdAndIsDraftFalse(Long userId, Pageable pageable);

       Page<Pin> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

       Page<Pin> findByBoardIdAndIsDraftFalse(Long boardId, Pageable pageable);

       List<Pin> findByUserIdAndIsDraftTrue(Long userId);

       Optional<Pin> findByIdAndUserId(Long id, Long userId);

       @Query("SELECT p FROM Pin p WHERE p.isDraft = false AND p.isPrivate = false AND p.board.isPrivate = false ORDER BY p.createdAt DESC")
       Page<Pin> findPublicPins(Pageable pageable);

       @Query("SELECT p FROM Pin p WHERE p.isDraft = false AND p.isSponsored = true")
       Page<Pin> findSponsoredPins(Pageable pageable);

       @Query("SELECT DISTINCT p FROM Pin p LEFT JOIN p.keywords k WHERE " +
                     "(LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(k) LIKE LOWER(CONCAT('%', :query, '%'))) " +
                     "AND p.isDraft = false AND p.isPrivate = false AND p.board.isPrivate = false")
       Page<Pin> searchPins(@Param("query") String query, Pageable pageable);

       @Query("SELECT p FROM Pin p JOIN p.keywords k WHERE LOWER(k) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                     "AND p.isDraft = false AND p.isPrivate = false AND p.board.isPrivate = false")
       Page<Pin> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

       @Query("SELECT p FROM Pin p WHERE p.isDraft = false AND p.isPrivate = false AND p.board.isPrivate = false " +
                     "AND p.createdAt >= :fromDate ORDER BY p.likesCount DESC")
       Page<Pin> findPopularPins(@Param("fromDate") LocalDateTime fromDate, Pageable pageable);

       @Query("SELECT COUNT(p) FROM Pin p WHERE p.board.id = :boardId AND p.isDraft = false")
       int countByBoardId(@Param("boardId") Long boardId);
}
