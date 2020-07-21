package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import java.util.concurrent.ExecutionException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzDAO;
import pt.unl.fct.di.apdc.geotrails.daos.QuizzResultsDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.QuizzResultsDTO;
import pt.unl.fct.di.apdc.geotrails.services.QuizzService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.QUIZZ)
@Api(description = "Pedidos Rest relacionados com quizes.")
public class QuizzController extends AbstractController {

	@Autowired
	private QuizzService service;

	@PostMapping
	@ApiOperation(value = "Adiciona um quiz ao sistema.", response = Long.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O quiz foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 409, message = "O utilizador já tem um quiz com esse nome."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Long> createQuizz(@RequestBody QuizzDTO game, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.createQuizz(QuizzDAO.newInstance(game)));
	}

	@GetMapping("/{id}")
	@ApiOperation(value = "Vai buscar o quiz.", response = QuizzDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O quiz foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<QuizzDTO> getQuizz(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(QuizzDTO.newInstance(service.getQuizz(id).get()));
	}

	@DeleteMapping("/{id}")
	@ApiOperation(value = "Apaga um quiz.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O quiz foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteQuizz(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteQuizz(id));
	}

	@PostMapping("/result")
	@ApiOperation(value = "Adiciona um result.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O result foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> addResult(@RequestBody QuizzResultsDTO game, HttpServletRequest request,
			HttpServletResponse response) {
		//validate(request, response, END_USER);
		return asResponse(service.addResult(QuizzResultsDAO.newInstance(game)));
	}

	@GetMapping("/result/{id}")
	@ApiOperation(value = "Retorna um result.", response = QuizzResultsDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O result foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<QuizzResultsDTO> getResult(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(QuizzResultsDTO.newInstance(service.getResult(id).get()));
	}

	@DeleteMapping("/result/{id}")
	@ApiOperation(value = "Remove um result.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O result foi removido."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O result não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> rmvResult(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.rmvResult(id));
	}

	@GetMapping(path = "/pdf/{id}")
	@ApiOperation(value = "Retorna um pdf com resultados.", response = String.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O pdf foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header ou lang header.") })
	public ResponseEntity<String> pdfReport(@PathVariable Long id,
			@RequestParam(defaultValue = "true") boolean detailed,
			@RequestParam(defaultValue = "true") boolean frontPage, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		Object[] args = validate(request, response, END_USER);
		return asResponse(service.pdfReport(id, (String) args[0], detailed, frontPage, request).get());
	}

	@GetMapping(path = "/excel/{id}")
	@ApiOperation(value = "Retorna um excel com resultados.", response = byte[].class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O excel foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header ou lang header.") })
	public ResponseEntity<String> excelReport(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		Object[] args = validate(request, response, END_USER);
		return asResponse(service.excelReport(id, (String) args[0], request).get());
	}

	@GetMapping("/all")
	@ApiOperation(value = "Retorna os quizzes.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Os quizzes foram retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<QuizzDTO>> findQuizzes(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toQuizzDTO(service.findQuizzes(by, decode(value), page, size, order, orderDir).get()));
	}

	@GetMapping("/result/all")
	@ApiOperation(value = "Retorna os results.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Os results foram retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O quiz não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<QuizzResultsDTO>> findResults(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(
				Utils.toQuizzResultsDTO(service.findResults(by, decode(value), page, size, order, orderDir).get()));
	}
}