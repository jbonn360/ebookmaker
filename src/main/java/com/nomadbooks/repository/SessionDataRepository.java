package com.nomadbooks.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.nomadbooks.model.SessionData;

@Repository
public interface SessionDataRepository extends CrudRepository<SessionData, Integer> {
	/* SessionData findById(int id); */

	/* int addSessionData(SessionData data); */

	@Query(value = "SELECT device_standard_id\n"
			+ "FROM session_data\n"
			+ "GROUP BY device_standard_id\n"
			+ "ORDER BY COUNT(device_standard_id) DESC\n"
			+ "LIMIT 1", nativeQuery = true)
	public Optional<Integer> findMostPopularStandardDeviceId();
}
