package org.example.splitshare.repository;

import org.example.splitshare.model.SharedGroup;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SharedGroupRepository extends JpaRepository<SharedGroup, Long> {

    @Query("""
            select g from SharedGroup g
            where lower(g.name) like lower(concat('%', :term, '%'))
               or lower(g.description) like lower(concat('%', :term, '%'))
            """)
    List<SharedGroup> search(@Param("term") String term, Sort sort);
}
