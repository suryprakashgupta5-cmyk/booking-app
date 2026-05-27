package com.artcode.booking.app.terms.and.condition;

import java.sql.Types;

import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "terms_and_condition")
public class TermsAndCondition {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@JdbcTypeCode(Types.VARCHAR)
	@Column(length = 36)
	private UUID id;
	
	@Column(name = "terms_and_condition",columnDefinition = "LONGTEXT") 
	private String termsAndCondition;
	
}
