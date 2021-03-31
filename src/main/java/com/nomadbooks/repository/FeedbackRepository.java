package com.nomadbooks.repository;

import org.springframework.data.repository.CrudRepository;

import com.nomadbooks.model.FeedbackSubmission;

public interface FeedbackRepository extends CrudRepository<FeedbackSubmission, Integer>{

}
