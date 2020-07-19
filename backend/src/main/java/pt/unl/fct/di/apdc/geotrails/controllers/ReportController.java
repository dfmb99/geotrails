package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.ReportDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.ReportDTO;
import pt.unl.fct.di.apdc.geotrails.services.ReportService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.REPORT)
@Api(description = "Pedidos Rest relacionados com reports.")
public class ReportController extends AbstractController {

	@Autowired
	private ReportService service;

	@PostMapping
	@ApiOperation(value = "Adiciona um report ao sistema.", response = Long.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O report foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Long> addReport(@RequestBody ReportDTO report, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.createReport(ReportDAO.newInstance(report), request));
	}

	@PutMapping("/pic/{id}")
	@ApiOperation(value = "Adiciona fotos ao report.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As fotos foram adicionadas."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O report não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> setReportPhotos(@PathVariable Long id, @RequestParam("files") MultipartFile[] files,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addPhotos(id, files));
	}

	@GetMapping("/{id}")
	@ApiOperation(value = "Vai buscar o report.", response = ReportDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O report foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<ReportDTO> getReport(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(ReportDTO.newInstance(service.getReport(id).get()));
	}

	@DeleteMapping("/{id}")
	@ApiOperation(value = "Apaga o report.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O report foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O report não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteReport(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteReport(id));
	}

	@PutMapping
	@ApiOperation(value = "Edita o report.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O report foi editado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O report não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> changeStatus(@RequestBody ReportDTO report, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.changeStatus(report, request));
	}

	@GetMapping("/all")
	@ApiOperation(value = "Vai buscar os reports.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Reports retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O report não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<ReportDTO>> find(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toReportDTO(service.find(by, value, page, size, order, orderDir).get()));
	}
}