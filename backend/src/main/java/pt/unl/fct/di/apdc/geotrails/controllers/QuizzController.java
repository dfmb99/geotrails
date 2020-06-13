package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import java.util.concurrent.ExecutionException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzResultsDTO;
import pt.unl.fct.di.apdc.geotrails.services.QuizzService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.QUIZZ)
public class QuizzController extends AbstractController {

	@Autowired
	private QuizzService service;

	@PostMapping
	public ResponseEntity<Long> createQuizz(@RequestBody QuizzDTO game, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.createQuizz(QuizzDAO.newInstance(game)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<QuizzDTO> getQuizz(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(QuizzDTO.newInstance(service.getQuizz(id).get()));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteQuizz(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteQuizz(id));
	}

	@PostMapping("/result")
	public ResponseEntity<Void> addResult(@RequestBody QuizzResultsDTO game, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addResult(QuizzResultsDAO.newInstance(game)));
	}

	@GetMapping("/result/{id}")
	public ResponseEntity<QuizzResultsDTO> getResult(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(QuizzResultsDTO.newInstance(service.getResult(id).get()));
	}

	@DeleteMapping("/result/{id}")
	public ResponseEntity<Void> rmvResult(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.rmvResult(id));
	}

	@GetMapping(path = "/pdf/{id}", produces = MediaType.APPLICATION_PDF_VALUE)
	public ResponseEntity<byte[]> pdfReport(@PathVariable Long id,
			@RequestParam(defaultValue = "true") boolean detailed,
			@RequestParam(defaultValue = "true") boolean frontPage, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		Object[] args = validate(request, response, END_USER);
		return asResponse(service.pdfReport(id, (String) args[0], detailed, frontPage, request).get());
	}
	
	@GetMapping(path = "/excel/{id}", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
	public ResponseEntity<byte[]> excelReport(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		Object[] args = validate(request, response, END_USER);
		return asResponse(service.excelReport(id, (String) args[0], request).get());
	}
	
	@GetMapping("/all")
	public ResponseEntity<Page<QuizzDTO>> findQuizzes(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toQuizzDTO(service.findQuizzes(by, decode(value), page, size, order, orderDir).get()));
	}
	
	@GetMapping("/result/all")
	public ResponseEntity<Page<QuizzResultsDTO>> findResults(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toQuizzResultsDTO(service.findResults(by, decode(value), page, size, order, orderDir).get()));
	}
}