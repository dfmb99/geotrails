@file:JvmName("Utils")

package pt.unl.fct.di.apdc.geotrails.utils

import pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.*
import pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.*
import pt.unl.fct.di.apdc.geotrails.utils.Constants.JWT.*
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.servlet.http.HttpServletRequest
import io.jsonwebtoken.Jwts
import java.util.Date
import io.jsonwebtoken.SignatureAlgorithm
import java.util.Base64
import javax.servlet.http.HttpServletResponse
import org.apache.http.auth.AUTH
import io.jsonwebtoken.Claims

private val DURATION: Int = 1000 * 60 * 60 * 15
private val SUBJECT: String = "Json Web Token for APDC Project"

fun toString(date: LocalDateTime): String {
	return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(date)
}

fun buildToken(user: UserDAO, uuid: String, request: HttpServletRequest): String {
	return Jwts.builder().claim(ROLE, user.getRole()).claim(NAME, user.getUsername()).claim(TYPE, "").claim(ID, uuid)
		.setIssuedAt(Date(System.currentTimeMillis()))
		.setExpiration(Date(System.currentTimeMillis() + DURATION)).setSubject(SUBJECT)
		.signWith(
			SignatureAlgorithm.HS512,
			Base64.getEncoder().encodeToString((request.getRemoteAddr() + user.getSalt()).toByteArray())
		)
		.compact()
}

fun handleHeaders(token: String, response: HttpServletResponse): Unit {
	if (response.containsHeader(AUTH))
		response.setHeader(AUTH, token)
	else
		response.addHeader(AUTH, token)
}

fun validate(request: HttpServletRequest, response: HttpServletResponse, role: Int): Unit {
	var auth: String? = request.getHeader(AUTH)
	if(auth == null)
		throw NotAcceptableException(noHeader(AUTH))
	auth = auth.substring(7)
	val ip: String = Base64.getEncoder().encodeToString(request.getRemoteAddr().toByteArray())
	var claims: Claims = Jwts.parser().setSigningKey(ip).parseClaimsJws(auth).getBody()
	val theRole: Int = claims.get(ROLE) as Int
	if(theRole < role)
			throw UnauthorizedException(UNAUTHORIZED)
	if(claims.getExpiration().getTime() < System.currentTimeMillis())
			throw UnauthorizedException(EXPIRED)
	val type: String = claims.get(TYPE) as String
	if(type != request.getHeader(OS))
			throw ForbiddenException(JWT_TYPE)
	claims.setExpiration(Date(System.currentTimeMillis() + DURATION));
	auth = Jwts.builder().setClaims(claims).setSubject(SUBJECT).signWith(SignatureAlgorithm.HS512, ip).compact()
	handleHeaders(auth, response)
}