package com.artcode.booking.app.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;




@Repository
public interface UserRepository extends JpaRepository<User, UUID>,PagingAndSortingRepository<User, UUID>,JpaSpecificationExecutor<User> {

	User findByEmailAndIsDeleted(String username, boolean b);

	User getByEmailAndTypeAndIsDeleted(String email, String type, boolean b);

	Optional<User> findByEmailAndTypeAndIsDeleted(String username, String role, boolean b);
	
	//boolean getByEmailAndTypeAndIsDeleted(String username, String role, boolean b);

	Optional<User> getByEmailAndIsDeleted(String email, boolean b);
	
	

	User getByIdAndIsDeleted(UUID id, boolean b);

	Optional<User> getByIsDeletedAndEmail(boolean b, String email);

//	User findByUserNameAndIsDeleted(String username, boolean b);

	

	

	List<User> findByTypeAndIsDeleted(String value, boolean b);

	Optional<User> findByGuestTokenAndIsDeleted(String token, boolean b);

	List<User> findByIsDeletedAndType(boolean b, String type);

	List<User> findByActiveStatusAndTypeAndIsDeleted(String activeStatus, String type, boolean isDeleted);

	Optional<User> getByIsDeletedAndType(boolean b, String value);

	

//	Optional<User> findByUserNameAndTypeAndIsDeleted(String username, String value, boolean b);



	

	

}
