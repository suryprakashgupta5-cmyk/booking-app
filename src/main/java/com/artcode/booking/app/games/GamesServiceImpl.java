package com.artcode.booking.app.games;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.artcode.booking.app.activity.Activity;
import com.artcode.booking.app.admin.notification.AdminNotification;
import com.artcode.booking.app.admin.notification.AdminNotificationRepository;
import com.artcode.booking.app.constant.StatusConstant;
import com.artcode.booking.app.fcm.FirebaseMessagingServices;
import com.artcode.booking.app.fcm.Notification;
import com.artcode.booking.app.fcm.NotificationRepository;
import com.artcode.booking.app.games.booking.GameBooking;
import com.artcode.booking.app.games.booking.GameBookingRepository;
import com.artcode.booking.app.games.document.GamesDocument;
import com.artcode.booking.app.games.document.GamesDocumentRepository;
import com.artcode.booking.app.games.document.GamesDocumentResponse;
import com.artcode.booking.app.location.Location;
import com.artcode.booking.app.occurance.Occurance;
import com.artcode.booking.app.occurance.OccuranceRepository;
import com.artcode.booking.app.user.User;
import com.artcode.booking.app.utils.JsonUtils;
import com.artcode.booking.app.utils.UploadFile;
import com.google.firebase.messaging.FirebaseMessagingException;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GamesServiceImpl  implements GamesService{
	
	public final static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

	
	
	private final GamesRepository repository;
	private final GameBookingRepository gameBookingRepository;
	private final OccuranceRepository occuranceRepository;
	private final GamesDocumentRepository gamesDocumentRepository;
	private final FirebaseMessagingServices firebaseMessagingServices;
	private final AdminNotificationRepository adminNotificationRepository;
	private final NotificationRepository notificationRepository;
	private final UploadFile uploadFile;
	private final JsonUtils utils;
	
	@Transactional(rollbackOn = Exception.class)
	@Override
	public String saveAndUpdate(GamesRequest request, MultipartFile thumbnail, MultipartFile[] images)
	        throws IOException, FirebaseMessagingException {

	    boolean isUpdate = (request.getId() != null);
	    UUID currentGameId = isUpdate ? request.getId() : null;

	    // Check overlapping games (excluding current one on update)
	    boolean isOverlapping = repository.findByStartDateAndEndDateAndActivityIdAndIsDeletedAndStartTimeAndEndTime(
	                request.getStartDate(), request.getEndDate(), request.getActivityId(), false,request.getStartTime(),request.getEndTime())
	            .stream()
	            .anyMatch(game -> !game.getId().equals(currentGameId) &&
	                    isTimeOverlapping(
	                        game.getStartTime(),
	                        game.getEndTime(),
	                        game.getLocation().getId(),
	                        request.getStartTime(),
	                        request.getEndTime(),
	                        request.getLocationId()
	                    ));

	    if (isOverlapping) {
	        return utils.objectMapperError("Already scheduled activity. Please change the time.");
	    }

	    // Fetch or create game
	    Games games = isUpdate
	            ? this.repository.findById(request.getId()).orElse(new Games())
	            : new Games();

	    mapRequestToEntity(request, games, thumbnail);

	    this.repository.save(games);
	    saveGameImages(images, games);

	    // Manage occurances
	    manageOccurances(request, games, isUpdate);

	    return utils.objectMapperSuccess(isUpdate ? "Games updated successfully" : "Games saved successfully");
	}

	/**
	 * Maps request fields to Games entity
	 */
	private void mapRequestToEntity(GamesRequest request, Games games, MultipartFile thumbnail) throws IOException {
	    games.setDescription(request.getDescription());
	    games.setEndDate(request.getEndDate());
	    games.setStartDate(request.getStartDate());
	    games.setStartTime(request.getStartTime());
	    games.setEndTime(request.getEndTime());
	    games.setActivity(new Activity(request.getActivityId()));
	    games.setNoOfSlot(request.getNoOfSlot());
	    games.setStatus(StatusConstant.SCHEDULED.value());
	    games.setWeekDays(request.getWeekDays().toString());
	    games.setLocation(request.getLocationId() != null ? new Location(request.getLocationId()) : null);

	    if (thumbnail != null) {
	        games.setThumbnail(uploadFile.uploadFile(thumbnail, "thumbnail"));
	    } else {
	        games.setThumbnail(request.getThumbnail());
	    }
	}

	/**
	 * Handles saving of occurrences (delete old if update, insert new)
	 */
	private void manageOccurances(GamesRequest request, Games games, boolean isUpdate) {
	    LocalDate startDate = request.getStartDate();
	    LocalDate endDate = request.getEndDate();

	    if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
	        return;
	    }

	    if (isUpdate  ) {
	        
	        this.occuranceRepository.deleteAllByGamesId(games.getId());
	    }

	    List<Occurance> occurances = request.getWeekDays().isEmpty()
	            ? getDailyOccurances(startDate, endDate, games)
	            : getWeekDaysSchedule(startDate, endDate, request.getWeekDays(), games);

	    this.occuranceRepository.saveAll(occurances);
	}

	/**
	 * Generates daily occurrences
	 */
	private List<Occurance> getDailyOccurances(LocalDate start, LocalDate end, Games games) {
	    List<Occurance> occurances = new ArrayList<>();
	    LocalDate date = start;

	    while (!date.isAfter(end)) {
	        occurances.add(new Occurance(date, games, StatusConstant.SCHEDULED.value()));
	        date = date.plusDays(1);
	    }

	    return occurances;
	}

	/**
	 * Generates weekday-specific occurrences
	 */
	private List<Occurance> getWeekDaysSchedule(LocalDate start, LocalDate end, List<String> weekDays, Games games) {
	    List<Occurance> occurances = new ArrayList<>();
	    LocalDate date = start;

	    while (!date.isAfter(end)) {
	        String day = date.getDayOfWeek().toString().substring(0, 3); // MON, TUE, etc.
	        if (weekDays.contains(day)) {
	            occurances.add(new Occurance(date, games, StatusConstant.SCHEDULED.value()));
	        }
	        date = date.plusDays(1);
	    }

	    return occurances;
	}

	/**
	 * Time overlap check
	 */
	private boolean isTimeOverlapping(LocalTime gameStart, LocalTime gameEnd, UUID locationId,
	                                  LocalTime requestStart, LocalTime requestEnd, UUID requestLocationId) {
	    // Ensure location is same before comparing
	    if (!locationId.equals(requestLocationId)) return false;
	    return !(requestEnd.isBefore(gameStart) || requestStart.isAfter(gameEnd));
	}



	private void saveGameImages(MultipartFile[] documents, Games games) throws IOException {
	    if (documents == null || documents.length == 0) {
	        return;
	    }
	    
	    List<GamesDocument> images = Arrays.stream(documents)
	        .filter(Objects::nonNull)
	        .map(file -> {
	        	GamesDocument gameImage = new GamesDocument();
	            try {
	                gameImage.setImage(uploadFile.uploadFile(file, "gamesImages"));
	            } catch (IOException e) {
	                throw new RuntimeException("Image upload failed", e);
	            }
	            gameImage.setGames(games);
	            return gameImage;
	        })
	        .collect(Collectors.toList());

	    gamesDocumentRepository.saveAll(images);
	}
	
	
	@Override
	public String updateBookedGames(BookedGamesRequest request,MultipartFile thumbnailImage) throws IOException {
		Optional<Games> optional = this.repository.findById(request.getId());
		if(optional.isPresent()) {
			Games games = optional.get();
			games.setDescription(request.getDescription());
			 if (thumbnailImage != null) {
			        games.setThumbnail(uploadFile.uploadFile(thumbnailImage, "thumbnail"));
			    } else {
			        games.setThumbnail(request.getThumbnail());
			    }
			 this.repository.save(games);
			 return utils.objectMapperSuccess(games, "games updated successfully");
			}
		
		return utils.objectMapperError("Record not found");
	}

	
	
	@Override
	public String findById(UUID id) {
		// TODO Auto-generated method stub
		
		Optional<Games> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Games games = optional.get();
			GamesResponse response = getGameResponse(games);
			response.setNoOfBooking(getAllBookingNoGameId(games.getId()));
			
			List<GamesDocument> gamesDocuments = this.gamesDocumentRepository.findByGamesId(id);
			List<GamesDocumentResponse> documentResponses = gamesDocuments.stream().map(document -> {
				GamesDocumentResponse documentResponse = new GamesDocumentResponse();
				documentResponse.setId(document.getId());
				documentResponse.setImage(document.getImage());
				return documentResponse;
			}).collect(Collectors.toList());
			
			response.setGamesDocumentResponses(documentResponses);
			
			return utils.objectMapperSuccess(response, "Games data get sucessfully");
		}
		
		return utils.objectMapperError("Record not found");
	}
	
	
	public GamesResponse getGameResponse(Games games) {
		GamesResponse response = new GamesResponse();
		response.setId(games.getId());
		response.setLocationId(games.getLocation() != null ? games.getLocation().getId() : null);
		response.setLocation(games.getLocation() !=null ? games.getLocation().getLocation() : "");
		response.setActivityId(games.getActivity() != null ? games.getActivity().getId() : null);
		response.setNameOfActivity(games.getActivity() != null ? games.getActivity().getActivity() : "");
		
		 LocalTime startTime = games.getStartTime();
		 LocalTime endTime = games.getEndTime();
         DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

         String formattedStartTime = startTime.format(formatter).toLowerCase();
         String formattedEnTime = endTime.format(formatter).toLowerCase();
         response.setWeekDays(games.getWeekDays() != null ? games.getWeekDays() : null);
		response.setEndTime(formattedEnTime);
		response.setStartDate(games.getStartDate());
		response.setEndDate(games.getEndDate());
		response.setThumbnail(games.getThumbnail());
		response.setNoOfSlot(games.getNoOfSlot());
		response.setDescription(games.getDescription());
		response.setStatus(games.getStatus());
		response.setStartTime(formattedStartTime);
		return response;
	}


	@Override
	public String delete(UUID id) {
		// TODO Auto-generated method stub
		Optional<Games> optional = this.repository.findById(id);
		if(optional.isPresent()) {
			Games games = optional.get();
			games.setDeleted(true);
			this.repository.save(games);
			
			List<GamesDocument> gamesDocuments = this.gamesDocumentRepository.findByGamesId(games.getId());
			gamesDocumentRepository.deleteAll(gamesDocuments);
			
			
			List<Occurance> occurances = this.occuranceRepository.findBygamesId(id);
			occurances.forEach(r -> r.setDeleted(true));
			this.occuranceRepository.saveAll(occurances);
			
			return utils.objectMapperSuccess("Games deleted successfully");
		}
		
		return utils.objectMapperError("Record not found");
	}

	@Override
	public String getAll(int pageNo, int pageSize, String sortBy, String sortOrder,  String status,
			 LocalDate fromDate, LocalDate toDate,String searchTerm) {
		// TODO Auto-generated method stub
		Specification<Games>specification = searchSpecification(status,fromDate,toDate,searchTerm);
		Pageable pageable = PageRequest.of(pageNo, pageSize, Direction.fromString(sortOrder), sortBy);
		Page<Games>  page = this.repository.findAll(specification, pageable);
		List<GamesResponse> gamesResponses = page.getContent().stream().map(game->{
			GamesResponse gamesResponse = getGameResponse(game);
			gamesResponse.setUpdatable(getActivityUpdatableOrNot(game.getId()));
			gamesResponse.setNoOfBooking(getAllBookingNoGameId(game.getId()));
			return gamesResponse;
		}).toList(); 
		PageImpl<GamesResponse> impl = new PageImpl<>(gamesResponses, pageable, page.getTotalElements());
		return utils.objectMapperSuccess(impl, "get all activity list");
	}
	
	
	public long getAllBookingNoGameId(UUID gameId) {
		// TODO Auto-generated method stub
		List<Occurance> occurances = this.occuranceRepository.findBygamesIdOrderByDateAsc(gameId);
		List<UUID> occuranceIds = occurances.stream()
			    .filter(r -> r.getStatus().equals(StatusConstant.SCHEDULED.value())) // keep only scheduled
			    .map(Occurance::getId)  // extract ID
			    .collect(Collectors.toList());

		
		long count = this.gameBookingRepository.findByOccuranceIdIn(occuranceIds)
			    .stream()
			    .filter(r -> r.getStatus().equals(StatusConstant.CONFIRMED.value()))
			    .count();

	return count;
	}
	
	
	boolean getActivityUpdatableOrNot(UUID gameId) {
	    List<Occurance> occurances = this.occuranceRepository.findBygamesId(gameId);
	    List<UUID> occuranceIds = occurances.stream().map(Occurance::getId).collect(Collectors.toList());
	    
	    boolean exists = gameBookingRepository.existsByOccuranceIdIn(occuranceIds);
	    return !exists;
	}
	
	public String checkGameAvaibalityStatus(UUID id) {
	    Optional<Occurance> optional = this.occuranceRepository.findById(id);
	    if (optional.isPresent()) {
	        Occurance occurance = optional.get();
	        int teamSize = occurance.getGames().getNoOfSlot();
	       List<String> status = new ArrayList<>();
	       status.add(StatusConstant.CONFIRMED.value());
	       status.add(StatusConstant.WAITING.value());
	        List<GameBooking> bookings = this.gameBookingRepository.findByOccuranceIdAndStatusIn(occurance.getId(),status);
	        int count = bookings.size();

	        int remaining = teamSize - count;

	        if (remaining <= 0) {
	            return StatusConstant.WAITING.value();  // all slots booked
	        } else {
	            return StatusConstant.AVAILABLE.value();  // slots are available
	        }
	    }

	    return null; // or you could return a default status or throw exception if occurance not found
	}
	
	Specification<Games>searchSpecification( String status,LocalDate fromDate,LocalDate toDate,String searchTerm){
		Specification<Games>specification = new Specification<Games>() {
			
			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
			public Predicate toPredicate(Root<Games> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
				List<Predicate>predicates = new ArrayList<>();
				
				Join<Games, Activity> managerJoin = root.join("activity");
				Join<Games, Location> locationJoin = root.join("location");

			        // Filter by status
			        if (!StringUtils.isEmpty(status)) {
			            Predicate gameStatus = criteriaBuilder.equal(root.get("status"), status);
			            predicates.add(gameStatus);
			        }
			       

			      
			        
			        if (fromDate != null && toDate != null) {
			            Predicate fromPredicate = criteriaBuilder.lessThanOrEqualTo(root.get("startDate"), toDate);
			            Predicate toPredicate = criteriaBuilder.greaterThanOrEqualTo(root.get("endDate"), fromDate);
			            predicates.add(criteriaBuilder.and(fromPredicate, toPredicate));
			        }
			        
			        if (!StringUtils.isBlank(searchTerm)) {
			            String searchPattern = "%" + searchTerm.toLowerCase() + "%";

			            Predicate[] searchPredicates = {
			                criteriaBuilder.like(
			                    criteriaBuilder.lower(managerJoin.get("activity")),
			                    searchPattern
			                ),
			                criteriaBuilder.like(
			                    criteriaBuilder.lower(locationJoin.get("location")),
			                    searchPattern
			                )
			            };

			            predicates.add(criteriaBuilder.or(searchPredicates));
			        }


			        // Exclude deleted records
			        predicates.add(criteriaBuilder.equal(root.get("isDeleted"), false));
				query.where(criteriaBuilder.and(predicates.toArray(new Predicate[] {}))/* .IN(INCLAUSE) */)
				.orderBy(criteriaBuilder.desc(root.get("createdAt")));
				return query.getRestriction();
			}
		};
		return specification;
	}

	@Override
	public String deleteGamesImage(List<UUID> ids) {
		for(UUID id : ids) {
			gamesDocumentRepository.deleteById(id);
		}
		
	return utils.objectMapperSuccess("Games Image Delete Successfully");
	}

	@Override
	public String getAllOccuranceByGameId(UUID gameId) {
		// TODO Auto-generated method stub
		List<Occurance> occurances = this.occuranceRepository.findBygamesIdOrderByDateAsc(gameId);
		List<OccuranceDateResponse> dateResponses = occurances.stream()
				.map(r->{
					OccuranceDateResponse response = new OccuranceDateResponse();
					response.setId(r.getId());
					response.setDate(r.getDate());
					response.setStatus(r.getStatus());
					return response;
				}).collect(Collectors.toList());
		
		return utils.objectMapperSuccess(dateResponses, "get all occurance by gameId");
	}


	@Override
	public String cancelOccuranceByIds(List<UUID> occuranceIds) {
	    if (occuranceIds == null || occuranceIds.isEmpty()) {
	        return utils.objectMapperError("No occuranceIds provided.");
	    }

	    List<String> notFoundIds = new ArrayList<>();

	    for (UUID occuranceId : occuranceIds) {
	        Optional<Occurance> optional = this.occuranceRepository.findById(occuranceId);

	        if (optional.isPresent()) {
	            Occurance occurance = optional.get();
	            occurance.setStatus(StatusConstant.CANCELED.value());
	            this.occuranceRepository.save(occurance);

	            List<GameBooking> bookings = this.gameBookingRepository.findByOccuranceIdAndStatus(
	                occurance.getId(), StatusConstant.CONFIRMED.value()
	            );

	            LocalTime time = occurance.getGames().getStartTime();
	          //  DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
	            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
	            String formattedTime = time.format(formatter).toLowerCase();

	         //   String title = "Cancel Activity";
	            String title = "Aktivität storniert";

	            String formattedDate = dateFormatter.format(occurance.getDate());
//	            String msg = "We’re sorry! The " + occurance.getGames().getActivity().getActivity() +
//	                         " scheduled for " + formattedDate + " & " + formattedTime + " has been cancelled.";
	            String msg = "Es tut uns leid! Das " + occurance.getGames().getActivity().getActivity() +
                        " geplant für den " + formattedDate + " um " + formattedTime + " Uhr, wurde abgesagt.";
	            
	            // 🔄 Run notification sending in a new thread
	            new Thread(() -> {
	                for (GameBooking booking : bookings) {
	                    if (booking.getUser().getFirebaseToken() != null) {
	                        try {
	                            firebaseMessagingServices.sendNotification(title, msg, booking.getUser().getFirebaseToken(), null);
	                            saveNotification(title, msg, booking.getUser().getId());
	                        } catch (Exception e) {
	                            System.err.println("Notification error: " + e.getMessage());
	                        }
	                    }
	                }
	            }).start();

	        } else {
	            notFoundIds.add(occuranceId.toString());
	        }
	    }

	    if (!notFoundIds.isEmpty()) {
	        return utils.objectMapperError("Some occurances not found: " + String.join(", ", notFoundIds));
	    }

	    return utils.objectMapperSuccess("All activity statuses updated. Notifications are being sent in background.");
	}
	
	void saveNotification(String title,String message,UUID userId) {
		
		AdminNotification adminNotification = new AdminNotification();
		adminNotification.setTitle(title);
		adminNotification.setDescription(message);
		this.adminNotificationRepository.save(adminNotification);
		
		Notification notification = new Notification();
    	notification.setAdminNotification(adminNotification);
    	notification.setUser(new User(userId));
    	this.notificationRepository.save(notification);
	}

	

}
