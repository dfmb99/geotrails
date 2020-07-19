package pt.unl.fct.di.apdc.geotrails.controllers;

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
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.daos.RatingDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CommentDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.RatingDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.services.PathService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.PATH)
@Api(description = "Pedidos Rest relacionados com trilhos.")
public class PathController extends AbstractController {

	@Autowired
	private PathService service;

	@PostMapping
	@ApiOperation(value = "Adiciona um trilho ao sistema.", response = PathDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O Path foi adicionado."),
			@ApiResponse(code = 401, message = "Token expirou."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<PathDTO> addPath(@RequestBody PathDTO path, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(PathDTO.newInstance(service.addPath(PathDAO.newInstance(path)).get()));
	}

	@PutMapping("/pic/{id}")
	@ApiOperation(value = "Adiciona fotos ao trilho.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As fotos foram adicionadas."),
			@ApiResponse(code = 401, message = "Token expirou"),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> setPathPics(@PathVariable Long id, @RequestParam("files") MultipartFile[] files,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.setPathPics(id, files));
	}

	@PutMapping("/picraw/{id}")
	@ApiOperation(value = "Adiciona fotos ao trilho. (android)", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "As fotos foram adicionadas."),
			@ApiResponse(code = 401, message = "Token expirou."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> setPathPics(@PathVariable Long id, @RequestBody byte[] file, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.setPathPicsRaw(id, file));
	}

	@GetMapping("/{id}")
	@ApiOperation(value = "Vai buscar o trilho.", response = PathDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O trilho foi retornado."),
			@ApiResponse(code = 401, message = "Token expirou."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<PathDTO> getPath(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		Object[] obj = validate(request, response, END_USER);
		return asResponse(PathDTO.newInstance(service.getPath(id, (String) obj[0])));
	}

	@GetMapping("/daily")
	@ApiOperation(value = "Vai buscar o trilho do dia.", response = PathDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O trilho foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<PathDTO> getPathOfTheDay(HttpServletRequest request, HttpServletResponse response) {
		return asResponse(PathDTO.newInstance(service.getPathOfTheDay()));
	}

	@PutMapping
	@ApiOperation(value = "Edita o trilho.", response = PathDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O trilho foi editado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<PathDTO> editPath(@RequestBody PathDTO path, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(PathDTO.newInstance(service.editPath(path).get()));
	}

	@DeleteMapping("/{id}")
	@ApiOperation(value = "Apaga o trilho.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O trilho foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deletePath(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deletePath(id));
	}

	@PostMapping("/comment")
	@ApiOperation(value = "Adiciona um comentário.", response = CommentDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O comentário foi adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "Faltou a dependência do user ou do trilho.") })
	public ResponseEntity<CommentDTO> addComment(@RequestBody CommentDTO comment, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(CommentDTO.newInstance(service.addComment(CommentDAO.newInstance(comment)).get()));
	}

	@GetMapping("/comment/{id}")
	@ApiOperation(value = "Vai buscar um comentário.", response = CommentDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O comentário foi retornado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O comment não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<CommentDTO> getComment(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(CommentDTO.newInstance(service.getComment(id)));
	}

	@DeleteMapping("/comment/{id}")
	@ApiOperation(value = "Apaga um comentário.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O comentário foi apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O comment não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteComment(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteComment(id));
	}

	@PostMapping("/rating")
	@ApiOperation(value = "Adiciona um rating.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O rating for adicionado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "Faltou a dependência do user ou do trilho.") })
	public ResponseEntity<Void> addRating(@RequestBody RatingDTO rating, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.addRating(RatingDAO.newInstance(rating)));
	}

	@DeleteMapping("/rating/{id}")
	@ApiOperation(value = "Apaga um rating.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O rating for apagado."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteRating(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteRating(id));
	}

	@GetMapping("/followers/{path}")
	@ApiOperation(value = "Seguidores dum trilho.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Seguidores dum trilho."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O trilho não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<UserDTO>> followers(@PathVariable Long path,
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toUserDTO(service.followers(path, page, size).get()));
	}

	@GetMapping("/all")
	@ApiOperation(value = "Vai buscar os paths.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Paths retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<PathDTO>> findPaths(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		Object[] args = validate(request, response, END_USER);
		return asResponse(Utils
				.toPathDTO(service.findPaths(by, decode(value), page, size, order, orderDir, (String) args[0]).get()));
	}

	@GetMapping("/closeby/{latitude}/{longitude}/{distance}")
	@ApiOperation(value = "Seguidores dum trilho.", response = PathDTO.class, responseContainer = "List")
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Seguidores dum trilho."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<List<PathDTO>> closeby(@PathVariable Double latitude, @PathVariable Double longitude,
			@PathVariable Integer distance, HttpServletRequest request, HttpServletResponse response)
			throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toPathDTO(service.findCloseby(latitude, longitude, distance).get()));
	}

	@GetMapping("/comment/all")
	@ApiOperation(value = "Vai buscar os comentários.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Comentários retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<CommentDTO>> findComments(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(
				Utils.toCommentDTO(service.findComments(by, decode(value), page, size, order, orderDir).get()));
	}

	@GetMapping("/ratings/all")
	@ApiOperation(value = "Vai buscar os ratings.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Ratings retornados."),
			@ApiResponse(code = 401, message = "Token has expired ou os dados não são suficientes."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<RatingDTO>> findRatings(@RequestParam(defaultValue = "id") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "id") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toRatingDTO(service.findRatings(by, decode(value), page, size, order, orderDir).get()));
	}
}