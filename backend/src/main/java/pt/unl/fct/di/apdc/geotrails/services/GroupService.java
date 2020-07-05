package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.alreadyExists;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.notFound;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.GROUP;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.created;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.deleted;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Success.got;

import java.util.Optional;
import java.util.concurrent.Future;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.GroupDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.Conflict409Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotFound404Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.GroupRepository;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Slf4j
@Service
public class GroupService {

	@Autowired
	private GroupRepository repo;
	
	@Transactional
	public Optional<Void> createGroup(GroupDAO group) {
		if(repo.existsByOwnerAndName(group.getOwner(), group.getName()))
			throw new Conflict409Exception(
					alreadyExists(GROUP, "owner and name", group.getOwner() + " " + group.getName()));
		repo.save(group);
		log.info(created(GROUP, group.getName()));
		return empty();
	}
	
	public GroupDAO getGroup(Long id) {
		Optional<GroupDAO> opt = repo.findById(id);
		if(!opt.isPresent())
			throw new NotFound404Exception(notFound(GROUP, id));
		log.info(got(GROUP, id));
		return opt.get();
	} 
	
	@Transactional
	public Optional<Void> deleteGroup(Long id) {
		GroupDAO group = getGroup(id);
		repo.delete(group);
		log.info(deleted(GROUP, id));
		return empty();
	}
	
	@Async
	public Future<Page<GroupDAO>> find(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.groupsPage(page, by, size, order, orderDir);
		switch(by) {
		case "id": 
			return new AsyncResult<Page<GroupDAO>>(repo.findAll(pageable));
		case "owner":
			return new AsyncResult<Page<GroupDAO>>(repo.findByOwner(value, pageable));
		case "name":
			return new AsyncResult<Page<GroupDAO>>(repo.findByName(value, pageable));
		}
		return null;
	}
}