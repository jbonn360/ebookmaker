package com.ebookmaker.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.ebookmaker.model.Session;

@Repository
public interface SessionRepository extends CrudRepository<Session, Integer> {
//	Session findById(int id);
//	
//	int addSession(Session session);
}
