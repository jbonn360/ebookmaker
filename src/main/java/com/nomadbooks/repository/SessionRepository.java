package com.nomadbooks.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.nomadbooks.model.Session;

@Repository
public interface SessionRepository extends CrudRepository<Session, Integer> {
//	Session findById(int id);
//	
//	int addSession(Session session);
}
