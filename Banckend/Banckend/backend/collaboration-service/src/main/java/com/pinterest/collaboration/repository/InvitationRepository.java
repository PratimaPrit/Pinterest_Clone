package com.pinterest.collaboration.repository;

import com.pinterest.collaboration.entity.Invitation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {

        @Query("SELECT i FROM Invitation i WHERE i.receiverId = :userId AND i.status = 'PENDING' ORDER BY i.createdAt DESC")
        Page<Invitation> findPendingInvitationsByReceiverId(@Param("userId") Long userId, Pageable pageable);

        @Query("SELECT i FROM Invitation i WHERE i.senderId = :userId ORDER BY i.createdAt DESC")
        Page<Invitation> findSentInvitationsByUserId(@Param("userId") Long userId, Pageable pageable);

        List<Invitation> findByReceiverIdAndStatus(Long receiverId, Invitation.InvitationStatus status);

        boolean existsBySenderIdAndReceiverIdAndTypeAndStatus(
                        Long senderId, Long receiverId,
                        Invitation.InvitationType type,
                        Invitation.InvitationStatus status);

        boolean existsBySenderIdAndReceiverIdAndTypeAndBoardIdAndStatus(
                        Long senderId, Long receiverId,
                        Invitation.InvitationType type,
                        Long boardId,
                        Invitation.InvitationStatus status);

        @Query("SELECT i FROM Invitation i WHERE i.boardId = :boardId AND i.type = 'BOARD_COLLABORATION' AND i.status = 'PENDING'")
        List<Invitation> findPendingBoardInvitations(@Param("boardId") Long boardId);

        @Query("SELECT i FROM Invitation i WHERE i.receiverId = :userId AND i.type = :type AND i.status = 'PENDING'")
        Page<Invitation> findPendingInvitationsByReceiverIdAndType(
                        @Param("userId") Long userId,
                        @Param("type") Invitation.InvitationType type,
                        Pageable pageable);
}
