package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Utils.asResponse;

import java.util.concurrent.ExecutionException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.services.SystemService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.DocumentationGenerator;

@RestController
@RequestMapping(Constants.Rest.SYSTEM)
public class SystemController {

	@Autowired
	private SystemService service;

	@GetMapping("/logs")
	public ResponseEntity<Page<LogDAO>> getLogs(@RequestParam Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "key") String order,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		return asResponse(service.getAll(page, size, order).get());
	}

	@GetMapping("/logs/{username}")
	public ResponseEntity<Page<LogDAO>> findByUsername(@PathVariable String username, @RequestParam Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "username") String order,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		return asResponse(service.findByName(username, page, size, order).get());
	}
	
	@GetMapping("/docs")
	public void trystuff() {
		new DocumentationGenerator().test(getClass());
	}
}