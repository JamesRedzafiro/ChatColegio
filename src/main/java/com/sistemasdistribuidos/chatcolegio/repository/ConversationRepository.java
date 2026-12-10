package com.sistemasdistribuidos.chatcolegio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sistemasdistribuidos.chatcolegio.entity.Conversation;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {

    List<Conversation> findByParticipante1IdOrParticipante2IdOrderByUpdateAtDesc(Long id1, Long id2);

    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.participante1.id = :user1Id AND c.participante2.id = :user2Id) OR " +
           "(c.participante1.id = :user2Id AND c.participante2.id = :user1Id)")
    Optional<Conversation> findConversacionDirecta(@Param("user1Id") Long user1Id, @Param("user2Id") Long user2Id);
}
