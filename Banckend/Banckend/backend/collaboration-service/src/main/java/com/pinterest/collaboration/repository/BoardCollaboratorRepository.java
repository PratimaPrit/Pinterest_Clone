package com.pinterest.collaboration.repository;

import com.pinterest.collaboration.entity.BoardCollaborator;
import com.pinterest.collaboration.entity.CollaboratorRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoardCollaboratorRepository extends JpaRepository<BoardCollaborator, Long> {

    List<BoardCollaborator> findByBoardId(Long boardId);

    Optional<BoardCollaborator> findByBoardIdAndUserId(Long boardId, Long userId);

    boolean existsByBoardIdAndUserId(Long boardId, Long userId);

    void deleteByBoardIdAndUserId(Long boardId, Long userId);

    @Query("SELECT bc FROM BoardCollaborator bc WHERE bc.boardId = :boardId AND bc.role = :role")
    List<BoardCollaborator> findByBoardIdAndRole(@Param("boardId") Long boardId, @Param("role") CollaboratorRole role);

    @Query("SELECT bc.boardId FROM BoardCollaborator bc WHERE bc.userId = :userId")
    List<Long> findBoardIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT bc.boardId FROM BoardCollaborator bc WHERE bc.userId = :userId AND bc.role != 'OWNER'")
    List<Long> findCollaboratingBoardIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(bc) FROM BoardCollaborator bc WHERE bc.boardId = :boardId")
    long countByBoardId(@Param("boardId") Long boardId);
}
