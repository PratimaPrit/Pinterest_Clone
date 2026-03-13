package com.pinterest.user.repository;

import com.pinterest.user.entity.Invitation;
import com.pinterest.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {

    @Query("SELECT i FROM Invitation i WHERE i.receiver.id = :userId AND i.status = 'PENDING'")
    Page<Invitation> findPendingInvitationsByReceiverId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT i FROM Invitation i WHERE i.sender.id = :userId")
    Page<Invitation> findSentInvitationsByUserId(@Param("userId") Long userId, Pageable pageable);

    List<Invitation> findByReceiverAndStatus(User receiver, Invitation.InvitationStatus status);

    boolean existsBySenderAndReceiverAndTypeAndStatus(
            User sender, User receiver, 
            Invitation.InvitationType type, 
            Invitation.InvitationStatus status);
}
