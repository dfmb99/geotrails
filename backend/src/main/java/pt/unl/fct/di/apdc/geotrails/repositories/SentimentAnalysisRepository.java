package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.Optional;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.stereotype.Repository;

import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;

@Repository
public interface SentimentAnalysisRepository extends DatastoreRepository<SentimentAnalysisDAO, Long> {

	Optional<SentimentAnalysisDAO> findByOwner(String owner);
}