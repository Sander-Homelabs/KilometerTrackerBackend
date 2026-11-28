package app

import ActivateUserUseCase
import AddGroupUserUseCase
import AdminCreateGroupUseCase
import DeleteTripUseCase
import LoginUseCase
import RefreshAccessTokenUseCase
import RegisterTankRefillUseCase
import RegisterTripUseCase
import RegisterUserUseCase
import authRoutes
import database.di.databaseModule
import di.emailModule
import di.groupServiceModule
import di.securityModule
import di.tripServiceModule
import di.userServiceModule
import groupRoutes
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.respond
import io.ktor.server.routing.*
import org.koin.ktor.ext.get
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger
import plugins.configureErrorHandling
import tripRoutes
import userRoutes

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    configureErrorHandling()

    install(Koin) {
        slf4jLogger()
        modules(databaseModule, emailModule, securityModule, userServiceModule, groupServiceModule, tripServiceModule)
    }

    install(ContentNegotiation) {
        json()
    }

    routing {
        get("/health") { call.respond(HttpStatusCode.OK) }

        userRoutes(register = get<RegisterUserUseCase>(), activate = get<ActivateUserUseCase>())
        authRoutes(login = get<LoginUseCase>(), refresh = get<RefreshAccessTokenUseCase>())
        groupRoutes(adminCreate = get<AdminCreateGroupUseCase>(), addGroupUser = get<AddGroupUserUseCase>())
        tripRoutes(registerTrip = get<RegisterTripUseCase>(), registerTankRefill = get<RegisterTankRefillUseCase>(), deleteTrip = get<DeleteTripUseCase>())
    }
}