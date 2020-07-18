package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import java.util.List;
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
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.GeoPointDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CoordinatesDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.GeoPointDTO;
import pt.unl.fct.di.apdc.geotrails.services.GeoPointService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.GEOPOINT)
@Api(description = "Pedidos Rest relacionados com pontos de interesse geológico.")
public class GeoPointController extends AbstractController {

	@Autowired
	private GeoPointService service;

	@PostMapping
	@ApiOperation(value = "Adiciona um ponto de interesse geológico ao sistema.", response = Void.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O ponto foi adicionado."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Long> addPoint(@RequestBody GeoPointDTO point, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.createPoint(GeoPointDAO.newInstance(point)));
	}

	@PutMapping("/pics/{id}")
	public ResponseEntity<Void> setPointPics(@PathVariable Long id, @RequestParam("files") MultipartFile[] files,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.setPointPics(id, files));
	}

	@GetMapping("/{id}")
	@ApiOperation(value = "Vai buscar um ponto de interesse geológico ao sistema.", response = GeoPointDTO.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O ponto foi adicionado."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O ponto não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<GeoPointDTO> getPoint(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(GeoPointDTO.newInstance(service.getPoint(id)));
	}

	@DeleteMapping("/{id}")
	@ApiOperation(value = "Apaga um ponto de interesse geológico ao sistema.", response = GeoPointDTO.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O ponto foi adicionado."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O ponto não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Void> deletePoint(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, BACK_OFFICE);
		return asResponse(service.deletePoint(id));
	}

	@GetMapping("/all/closeby")
	@ApiOperation(value = "Vai buscar os ratings.", response = Page.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Pontos retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<List<GeoPointDTO>> findCloseby(@RequestBody CoordinatesDTO coords, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toPointDTO(service.findCloseby(coords.getSouthwest(), coords.getNortheast()).get()));
	}

	@GetMapping("/all")
	public ResponseEntity<Page<GeoPointDTO>> find(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request, HttpServletResponse response)
			throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toPointDTO(service.find(by, decode(value), page, size, order, orderDir).get()));
	}
}