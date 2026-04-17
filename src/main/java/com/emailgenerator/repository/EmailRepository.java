package com.emailgenerator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


import com.emailgenerator.entity.Email;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {
	
	List<Email> findAllByOrderByCreatedAtDesc();
}
