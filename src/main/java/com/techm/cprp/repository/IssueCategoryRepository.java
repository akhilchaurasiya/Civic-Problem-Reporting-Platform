package com.techm.cprp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.techm.cprp.entity.IssueCategory;

@Repository
public interface IssueCategoryRepository extends JpaRepository<IssueCategory, Long> {
}
