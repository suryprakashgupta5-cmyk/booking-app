package com.artcode.booking.app.occurance;

import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;


import com.artcode.booking.app.games.Games;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;

import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "occurance")
public class Occurance {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@JdbcTypeCode(Types.VARCHAR)
	@Column(length = 36)
	private UUID id;
	
	@ManyToOne
	@JoinColumn(name ="games_id")
	private Games games;
	
	@Column(name = "is_deleted")
	private boolean isDeleted = false;
	
	@Column(name = "status")
	private String status;
	
	@JsonDeserialize(using = LocalDateDeserializer.class)
	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonFormat(shape = Shape.STRING ,pattern = "dd-MM-yyyy")
	@JoinColumn(name = "date")
	private LocalDate date;
	
	@JsonIgnore
	@CreationTimestamp
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonFormat(shape = Shape.STRING, pattern = "dd-MM-yyyy HH:mm")
	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@JsonIgnore
	@UpdateTimestamp
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@JsonFormat(shape = Shape.STRING, pattern = "dd-MM-yyyy HH:mm")
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	public Occurance(UUID id) {
		super();
		this.id = id;
	}

	public Occurance(LocalDate date2, Games games2, String value) {
		// TODO Auto-generated constructor stub
		this.date = date2;
		this.games = games2;
		this.status = value;
	}
	
	

}
