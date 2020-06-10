package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.StatsDTO;
import pt.unl.fct.di.apdc.geotrails.services.QuizzService;
import pt.unl.fct.di.apdc.geotrails.services.SystemService;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@RestController
@RequestMapping(Constants.Rest.SYSTEM)
public class SystemController extends AbstractController {

	@Autowired
	private SystemService service;
	
	@Autowired
	private QuizzService quizzes;
	
	@GetMapping("/logs")
	public ResponseEntity<Page<LogDAO>> findLogs(@RequestParam(defaultValue = "key") String by,
			@RequestParam(defaultValue = "") String value, Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "key") String order,
			@RequestParam(defaultValue = "ASC") String orderDir,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.findLogs(by, decode(value), page, size, order, orderDir).get());
	}

	@GetMapping("/docs/{type}")
	public ResponseEntity<String> docs(@PathVariable String type) {
		return asResponse(new String(CloudStorage.getPrivate(type + ".json", CloudStorageFolder.SYSTEM_DOCS),
				StandardCharsets.UTF_8));
	}

	@GetMapping("/metrics/{filter}")
	public ResponseEntity<Object> getMetrics(@PathVariable String filter, @RequestParam(defaultValue = "10") Long start,
			@RequestParam(defaultValue = "1") Long merge, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.metrics(start, filter, merge));
	}

	@GetMapping("/metrics")
	public ResponseEntity<StatsDTO> getMetrics(HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.simpleStats());
	}
	
	@GetMapping(path = "/try", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
	public ResponseEntity<byte[]> trystuff() throws InterruptedException, ExecutionException {
		byte[] res = quizzes.excelReport(4793875000459264L, "Gonçalo Condeço").get();
		System.out.println(res.length);
		return ResponseEntity.ok(res);
	}
}