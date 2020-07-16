package pt.unl.fct.di.apdc.geotrails.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;

@Repository
public interface PathRepository extends DatastoreRepository<PathDAO, Long> {

	Page<PathDAO> findByOwner(String owner, Pageable page);
	
	Page<PathDAO> findByTitle(String title, Pageable page);
	
	Page<PathDAO> findByDiff(int diff, Pageable page);
	
	Page<PathDAO> findByEuclidean(double euclidean, Pageable page);
	
	boolean existsByTitleAndOwner(String title, String owner);
	
	long countByDiff(int diff);
	
	Optional<PathDAO> findByIsOfTheDay(boolean isOfTheDay);
	
	List<PathDAO> deleteByOwner(String owner);
}