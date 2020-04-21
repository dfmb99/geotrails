@file:JvmName("Exceptions")

package pt.unl.fct.di.apdc.geotrails.utils

class BadRequestException(message: String) : RuntimeException(message)

class ConflictException(message: String) : RuntimeException(message)

class FailedDependencyException(message: String) : RuntimeException(message)

class ForbiddenException(message: String) : RuntimeException(message)

class InternalServerException(message: String) : RuntimeException(message)

class LockedException(message: String) : RuntimeException(message)

class NotAcceptableException(message: String) : RuntimeException(message)

class NotFoundException(message: String) : RuntimeException(message)

class UnauthorizedException(message: String) : RuntimeException(message)

class UnprocessableEntityException(message: String) : RuntimeException(message)