package pt.unl.fct.di.apdc.geotrails.controllers;

import java.io.UnsupportedEncodingException;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.unl.fct.di.apdc.geotrails.services.CronService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@RestController
@RequestMapping(Constants.Rest.CRON)
public class CronController extends AbstractController {

	@Autowired
	private CronService service;
	
	@GetMapping("/log")
	public ResponseEntity<Void> handleLogs(HttpServletRequest request) throws UnsupportedEncodingException {
		return asResponse(service.handleLogs());
	}
	
	@GetMapping("/dailyPath")
	public ResponseEntity<Void> handleDailyPath() {
		return asResponse(service.dailyPath());
	}
}