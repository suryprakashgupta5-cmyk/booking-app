package com.artcode.booking.app.fcm;

import java.sql.Types;
import java.time.LocalDateTime;
import java.util.UUID;



import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;

import com.artcode.booking.app.admin.notification.AdminNotification;
import com.artcode.booking.app.user.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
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
@Table(name = "notification")
public class Notification {
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@JdbcTypeCode(Types.VARCHAR)
	@Column(length = 36)
	private UUID id;
	
	@Column(name = "title" , length = 50000)
	private String title;
	
	@Column(name = "description" ,length = 1000)
	private String description;
	
	@Column(name = "status")
	private Boolean status = false;
	
	@ManyToOne
	@JoinColumn(name = "admin_notification_id")
	private AdminNotification adminNotification;
	
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User  user;
	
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

}
