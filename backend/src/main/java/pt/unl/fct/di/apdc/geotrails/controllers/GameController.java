package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.services.GameService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@RestController
@RequestMapping(Constants.Rest.GAME)
@Api(description = "Pedidos Rest relacionados com jogos.")
public class GameController extends AbstractController {

	@Autowired
	private GameService service;

	@GetMapping("/{total}")
	@ApiOperation(value = "Vai buscar o jogo.", response = Long.class, responseContainer = "List")
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O jogo foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<List<Long>> getGame(@PathVariable int total, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.getGame(total));
	}

	@PutMapping("/{username}/{total}")
	@ApiOperation(value = "Conclui o jogo.", response = Integer.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O jogo foi concluido."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Integer> finishGame(@PathVariable String username, @PathVariable int total,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.finishGame(decode(username), total));
	}
}