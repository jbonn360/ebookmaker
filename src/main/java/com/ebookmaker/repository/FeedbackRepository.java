package com.ebookmaker.repository;

import org.springframework.data.repository.CrudRepository;

import com.ebookmaker.model.FeedbackSubmission;

public interface FeedbackRepository extends CrudRepository<FeedbackSubmission, Integer>{

}
