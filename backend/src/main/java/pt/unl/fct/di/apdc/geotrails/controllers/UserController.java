package pt.unl.fct.di.apdc.geotrails.controllers;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.decode;
import static pt.unl.fct.di.apdc.geotrails.utils.Utils.validate;
import java.util.Map;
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
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.CredentialsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.EmailChangeDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.NotificationDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PasswordChangeDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.PathDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.UserDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.services.UserService;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@RestController
@RequestMapping(Constants.Rest.USERS)
@Api(description = "Pedidos Rest relacionados com utilizadores.")
public class UserController extends AbstractController {

	@Autowired
	private UserService service;

	@PostMapping
	@ApiOperation(value = "Regista o utilizador dado.", response = Void.class)
	@ApiImplicitParams({
			@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class),
			@ApiImplicitParam(name = "Accept-Language", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class) })
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador foi registado."),
			@ApiResponse(code = 400, message = "Os dados não estão bem preenchidos."),
			@ApiResponse(code = 406, message = "Faltou o header User-Agent ou Accept-Language."),
			@ApiResponse(code = 409, message = "O utilizador já existe. (nome ou email repetidos).") })
	public ResponseEntity<Void> register(@RequestBody UserDTO user, HttpServletRequest request) {
		return asResponse(service.register(UserDAO.newInstance(user), request));
	}

	@PostMapping("/with")
	@ApiOperation(value = "Regista o utilizador dado a partir da rede social.", response = String.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador foi registado."),
			@ApiResponse(code = 400, message = "Os dados não estão bem preenchidos."),
			@ApiResponse(code = 406, message = "Faltou o header User-Agent ou Accept-Language.") })
	public ResponseEntity<String> registerWith(@RequestBody Map<String, String> data, HttpServletRequest request,
			HttpServletResponse response) {
		return asResponse(service.with(data, request, response));
	}

	@PutMapping
	@ApiOperation(value = "Faz o login do user ao sistema.", response = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador foi loggado."),
			@ApiResponse(code = 400, message = "Os dados não estão bem preenchidos."),
			@ApiResponse(code = 403, message = "A password está incorreta."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o header User-Agent ou Accept-Language."),
			@ApiResponse(code = 418, message = "A conta foi banida"),
			@ApiResponse(code = 423, message = "O utilizador não está confirmado."),
			@ApiResponse(code = 426, message = "O utilizador está bloqueado.") })
	public ResponseEntity<String> login(@RequestBody CredentialsDTO credentials, HttpServletRequest request,
			HttpServletResponse response) {
		return asResponse(service.login(credentials, request, response));
	}

	@DeleteMapping
	@ApiOperation(value = "Faz o logout do user ao sistema.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token has expired."),
			@ApiResponse(code = 403, message = "A password está incorreta."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o Authorization header.") })
	public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.logout(request, response));
	}

	@GetMapping("/{username}")
	@ApiOperation(value = "Vai buscar um user ao sistema.", response = UserDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token has expired."),
			@ApiResponse(code = 403, message = "O token ou a assinatura não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<UserDTO> getUser(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(UserDTO.newInstance(service.getUser(decode(username))));
	}

	@GetMapping("/valid/{username}")
	@ApiOperation(value = "Vê se o utilizador está válido.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 403, message = "O token ou a assinatura não corresponde."),
			@ApiResponse(code = 404, message = "O token ou a assinatura não corresponde."),
			@ApiResponse(code = 418, message = "A conta foi banida"),
			@ApiResponse(code = 423, message = "O utilizador não está confirmado."),
			@ApiResponse(code = 426, message = "O utilizador está bloqueado.") })
	public ResponseEntity<Void> checkValid(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.checkValid(decode(username)));
	}

	@PutMapping("/update")
	@ApiOperation(value = "Atualiza os dados do utilizador", response = UserDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token has expired."),
			@ApiResponse(code = 403, message = "O token ou a assinatura não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<UserDTO> updateUser(@RequestBody UserDTO update, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(UserDTO.newInstance(service.update(update).get()));
	}

	@PutMapping("/password/update")
	@ApiOperation(value = "Atualiza a password do utilizador", response = UserDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token has expired."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<UserDTO> updatePassword(@RequestBody PasswordChangeDTO change, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(UserDTO.newInstance(service.updatePassword(change).get()));
	}

	@PutMapping("/password/reset/{username}")
	@ApiOperation(value = "Começa o reset à password do utilizador", response = Void.class)
	@ApiImplicitParam(name = "Accept-Language", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token has expired."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o lang header.") })
	public ResponseEntity<Void> resetPassword(@PathVariable String username, HttpServletRequest request) {
		String lang = request.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		return asResponse(service.resetPassword(decode(username), lang));
	}

	@PutMapping("/password/reset/{token}/{pwd}")
	@ApiOperation(value = "Faz reset à password do utilizador", response = Void.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> doResetPasswrod(@PathVariable String token, @PathVariable String pwd) {
		return asResponse(service.doResetPassword(token, decode(pwd)));
	}

	@PutMapping("/email")
	@ApiOperation(value = "Começa o reset ao email do utilizador", response = UserDTO.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O processo de reset foi começado."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<UserDTO> updateEmail(@RequestBody EmailChangeDTO change, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(UserDTO.newInstance(service.updateEmail(change, request).get()));
	}

	@PutMapping("/email/{username}")
	@ApiOperation(value = "Faz reset ao email do utilizador", response = Void.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O email foi re enviado."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> resetEmail(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		return asResponse(service.resendEmail(decode(username), request));
	}

	@DeleteMapping("/{username}")
	@ApiOperation(value = "Apaga um utilizador.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador foi apadado."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> delete(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteUser(decode(username)));
	}

	@PutMapping("/confirm/{username}")
	@ApiOperation(value = "Confirma o email dum utilizador.", response = Void.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador foi confirmado.") })
	public ResponseEntity<Void> confirmEmail(@PathVariable String username) {
		return asResponse(service.confirmEmail(decode(username)));
	}

	@PutMapping("/promote/{username}/{role}")
	@ApiOperation(value = "Promove um utilizador.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador foi promovido."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> promote(@PathVariable String username, @PathVariable Integer role,
			HttpServletRequest request, HttpServletResponse response) {
		return asResponse(
				service.promote((String) validate(request, response, BACK_OFFICE)[0], decode(username), role));
	}

	@DeleteMapping("/pic/{username}")
	@ApiOperation(value = "Apaga a foto dum utilizador.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "A foto do utilizador foi apagada."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deletePic(@PathVariable String username, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deletePic(decode(username)));
	}

	@PostMapping("/pic/{username}")
	@ApiOperation(value = "Atribui uma foto ao utilizador.", response = String.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "A foto foi definida."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<String> profilePic(@PathVariable String username, @RequestParam("file") MultipartFile file,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(service.profilePic(decode(username), file).get());
	}

	@PostMapping("/picraw/{username}")
	@ApiOperation(value = "Atribui uma foto ao utilizador. (android)", response = String.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "A foto foi definida."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<String> profilePicRaw(@PathVariable String username, @RequestBody byte[] photo,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(service.profilePicRaw(decode(username), photo).get());
	}

	
	@GetMapping("/preferences/{username}")
	@ApiOperation(value = "Retorna as preferências aos utilizadores.", response = boolean[].class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Retornadas as preferências."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<boolean[]> getPreferences(@PathVariable String username, HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.getPreferences(decode(username)));
	}
	
	@PutMapping("/preferences/{username}")
	@ApiOperation(value = "Reatribuir as preferências aos utilizadores.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador redefiniu as preferências."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> setPreferences(@PathVariable String username, @RequestBody boolean[] preferences,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.setPreferences(username, preferences));
	}

	@PutMapping("/favourite/{username}/{path}")
	@ApiOperation(value = "Faz o utilizador seguir o path.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Void> followPath(@PathVariable String username, @PathVariable Long path,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.followPath(decode(username), path));
	}

	@DeleteMapping("/favourite/{username}/{path}")
	@ApiOperation(value = "Faz o utilizador parar de seguir o path.", response = Void.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 404, message = "O utilizador não existe."),
			@ApiResponse(code = 406, message = "Faltou o auth header."),
			@ApiResponse(code = 424, message = "As dependências não foram cumpridas.") })
	public ResponseEntity<Void> unfollowPath(@PathVariable String username, @PathVariable Long path,
			HttpServletRequest request, HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.unfollowPath(decode(username), path));
	}

	@GetMapping("/favourite/{username}")
	@ApiResponse(code = 424, message = "As dependências não foram cumpridas.")
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Retorna os seguidores."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<PathDTO>> followed(@PathVariable String username,
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toPathDTO(service.followed(decode(username), page, size).get()));
	}

	@GetMapping("/notifications/{username}")
	@ApiOperation(value = "Vai buscar as notificações dum utilizador.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Notificações foram retornadas."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<NotificationDTO>> myNotifs(@PathVariable String username,
			@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size,
			HttpServletRequest request, HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toNotificationDTO(service.myNotifs(decode(username), page, size).get()));
	}

	@DeleteMapping("/notifications/{id}")
	@ApiOperation(value = "Apaga a notificação dum utilizador.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "Notificação foi apagada."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Void> deleteNotif(@PathVariable Long id, HttpServletRequest request,
			HttpServletResponse response) {
		validate(request, response, END_USER);
		return asResponse(service.deleteNotif(id));
	}

	@GetMapping("/all")
	@ApiOperation(value = "Vai buscar os utilizadores.", response = Page.class)
	@ApiImplicitParam(name = "Authorization", required = true, allowEmptyValue = false, paramType = "header", dataTypeClass = String.class)
	@ApiResponses(value = { @ApiResponse(code = 200, message = "O utilizador fez log out."),
			@ApiResponse(code = 401, message = "Token expirou ou o user não tem role alto o suficiente para a operação."),
			@ApiResponse(code = 403, message = "O token não corresponde."),
			@ApiResponse(code = 406, message = "Faltou o auth header.") })
	public ResponseEntity<Page<UserDTO>> find(@RequestParam(defaultValue = "username") String by,
			@RequestParam(defaultValue = "") String value, @RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size, @RequestParam(defaultValue = "username") String order,
			@RequestParam(defaultValue = "ASC") String orderDir, HttpServletRequest request,
			HttpServletResponse response) throws InterruptedException, ExecutionException {
		validate(request, response, END_USER);
		return asResponse(Utils.toUserDTO(service.find(by, decode(value), page, size, order, orderDir).get()));
	}
}