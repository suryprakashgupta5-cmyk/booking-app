package com.artcode.booking.app.terms.and.condition;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TermsAndConditionRepository extends JpaRepository<TermsAndCondition, UUID> {

}
