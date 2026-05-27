package com.artcode.booking.app.games.document;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GamesDocumentRepository  extends JpaRepository<GamesDocument, UUID>{

	List<GamesDocument> findByGamesId(UUID gamesId);

}
