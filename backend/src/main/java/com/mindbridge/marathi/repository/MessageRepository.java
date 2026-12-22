package com.mindbridge.marathi.repository;

import com.mindbridge.marathi.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findByUserIdAndSessionIdOrderByCreatedAtAsc(UUID userId, UUID sessionId);

    @Query("SELECT m FROM Message m WHERE m.user.id = :userId ORDER BY m.createdAt DESC LIMIT :limit")
    List<Message> findRecentByUserId(@Param("userId") UUID userId, @Param("limit") int limit);

    @Query("SELECT m FROM Message m WHERE m.user.id = :userId AND m.sessionId = :sessionId ORDER BY m.createdAt DESC LIMIT :limit")
    List<Message> findRecentByUserIdAndSessionId(
            @Param("userId") UUID userId,
            @Param("sessionId") UUID sessionId,
            @Param("limit") int limit);
}
