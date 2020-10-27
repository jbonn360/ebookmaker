package com.nomadbooks.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.nomadbooks.model.SessionData;

@Repository
public interface SessionDataRepository extends CrudRepository<SessionData, Integer> {
	/* SessionData findById(int id); */
	
	/* int addSessionData(SessionData data); */
}
