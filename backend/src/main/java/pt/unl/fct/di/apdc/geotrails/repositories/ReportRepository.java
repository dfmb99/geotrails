package pt.unl.fct.di.apdc.geotrails.repositories;

import org.springframework.cloud.gcp.data.datastore.repository.DatastoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pt.unl.fct.di.apdc.geotrails.daos.ReportDAO;

public interface ReportRepository extends DatastoreRepository<ReportDAO, Long> {

	Page<ReportDAO> findByOwner(String owner, Pageable page);
	
	Page<ReportDAO> findByType(String type, Pageable page);
	
	Page<ReportDAO> findByStatus(Integer status, Pageable page);
}