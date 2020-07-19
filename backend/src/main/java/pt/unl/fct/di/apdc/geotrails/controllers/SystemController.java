package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.ROOT;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.SentimentAnalysisDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.StatsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.WarningDTO;
import pt.unl.fct.di.apdc.geotrails.services.SystemService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.SYSTEM)
@Api(description = "Pedidos Rest relacionados com o sistema.")
public class SystemController extends AbstractController {

	@Autowired
	private SystemService service;

	@GetMapping("/logs")
	@ApiOperation(value = "Retorna os logs.", response = LogDAO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Os logs foram retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<LogDAO>> findLogs(@RequestParam(defaultValue = "key") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "key") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.findLogs(by, decode(value), page, size, order, orderDir).get());
	}

	@GetMapping("/metrics/{filter}")
	@ApiOperation(value = "Vai buscar métricas da datastore do sistema", response = Object.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Métricas retornadas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Object> getMetrics(@PathVariable String filter, @RequestParam(defaultValue = "10") Long start,
			@RequestParam(defaultValue = "1") Long merge, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.metrics(start, filter, merge));
	}

	@GetMapping("/metrics")
	@ApiOperation(value = "Vai buscar métricas do sistema", response = StatsDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Métricas retornadas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<StatsDTO> getMetrics(HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.simpleStats());
	}

	@GetMapping(path = "/oldLogs")
	@ApiOperation(value = "Retorna os logs.", response = String.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Os logs foram retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<String> oldLogs(HttpServletRequest request, HttpServletResponse response)
			throws InterruptedException, ExecutionException {
		validate(request, response, ROOT);
		return asResponse(service.oldLogs(request).get());
	}

	@GetMapping(path = "/properties")
	@ApiOperation(value = "Retorna as propriedades do sistema.", response = Map.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As propriedades foram retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Map<String, Map<String, Object>>> getProperties(HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.getProperties());
	}

	@PutMapping(path = "/properties")
	@ApiOperation(value = "Redefine as propriedades do sistema.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As propriedades foram redefinidas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> setProperties(@RequestBody Map<String, Map<String, Object>> map,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.setProperties(map));
	}

	@GetMapping(path = "/sentiments")
	@ApiOperation(value = "Vai buscar os bad sentiments dum user.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As propriedades foram redefinidas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<SentimentAnalysisDTO>> sentiments(@RequestParam Integer page,
			@RequestParam(defaultValue = "10") Integer size, HttpServletRequest request, HttpServletResponse response)
			throws InterruptedException, ExecutionException {
		validate(request, response, ROOT);
		return asResponse(Utils.toSentimentDTO(service.sentiments(page, size).get()));
	}

	@PutMapping(path = "/sentiments/warn")
	@ApiOperation(value = "Vai buscar os bad sentiments dum user.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As propriedades foram redefinidas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> warn(@RequestBody WarningDTO warning, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, ROOT);
		return asResponse(service.warn(warning.getUsername(), warning.getCause(), warning.getDecision(), request));

	}

	@GetMapping(path = "/sentiments/reasons/{username}")
	@ApiOperation(value = "Vai buscar as razões da ban.", response = SentimentAnalysisDTO.class, responseContainer = "List")
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As propriedades foram redefinidas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<List<SentimentAnalysisDTO>> reasons(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		return asResponse(Utils.toSentimentDTO(service.reasons(decode(username)).get()));
	}
}