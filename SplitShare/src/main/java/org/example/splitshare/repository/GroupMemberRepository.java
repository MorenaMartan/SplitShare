package org.example.splitshare.repository;

import org.example.splitshare.model.GroupMember;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    @EntityGraph(attributePaths = "user")
    List<GroupMember> findByGroupIdOrderByUserLastNameAscUserFirstNameAsc(Long groupId);

    boolean existsByGroupIdAndUserId(Long groupId, Long userId);
}
