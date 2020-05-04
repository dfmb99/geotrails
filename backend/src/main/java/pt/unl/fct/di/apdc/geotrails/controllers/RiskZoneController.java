package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.asResponse;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import pt.unl.fct.di.apdc.geotrails.daos.RiskZoneDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.RiskZoneDTO;
import pt.unl.fct.di.apdc.geotrails.services.RiskZoneService;
import org.springframework.web.bind.annotation.RestController;

import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@RestController
@RequestMapping(Constants.Rest.RISK)
public class RiskZoneController {

	@Autowired
	private RiskZoneService service;
	
	@PostMapping
	public ResponseEntity<Void> addRisk(@RequestBody RiskZoneDTO risk, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addRiskZone(RiskZoneDAO.newInstance(risk)));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<RiskZoneDTO> getRisk(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(new RiskZoneDTO(service.getRiskZone(id)));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteRisk(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteRiskZone(id));
	}
}