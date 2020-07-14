package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;

@Repository
public interface SentimentAnalysisRepository extends DatastoreRepository<SentimentAnalysisDAO, Long> {

	Optional<SentimentAnalysisDAO> findByOwner(String owner);
	
	Page<SentimentAnalysisDAO> findAllByOwner(String owner, Pageable page);
	
	List<SentimentAnalysisDAO> findAllByOwner(String owner);
}