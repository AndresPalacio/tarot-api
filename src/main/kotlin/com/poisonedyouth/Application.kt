package com.poisonedyouth

import com.poisonedyouth.fortune.FortuneService
import com.poisonedyouth.fortune.configureRouting
import com.poisonedyouth.medication.MedicationRepository
import com.poisonedyouth.medication.MedicationService
import com.poisonedyouth.medication.configureMedicationRouting
import com.poisonedyouth.order.OrderRepository
import com.poisonedyouth.order.OrderService
import com.poisonedyouth.order.configureRouting
import com.poisonedyouth.plugins.*
import com.poisonedyouth.product.ProductRepository
import com.poisonedyouth.product.ProductService
import com.poisonedyouth.product.configureRouting
import com.poisonedyouth.user.UserRepository
import com.poisonedyouth.user.UserService
import com.poisonedyouth.user.configureRouting
import io.ktor.http.*
import io.ktor.server.application.*
import kotlinx.coroutines.runBlocking
import io.ktor.server.plugins.cors.routing.CORS

fun main(args: Array<String>): Unit = io.ktor.server.cio.EngineMain.main(args)

@Suppress("unused")
fun Application.module() = runBlocking {
    val dynamoDbClient = createDynamoDbClient()
    val dynamoDbEnhancedClient = createEnhancedDynamoDbClient(dynamoDbClient)
    createNecessaryTables(dynamoDbClient, dynamoDbEnhancedClient)

    configureSerialization()
    install(CORS) {
        anyHost() // Permite cualquier origen. Cambia esto en producción.
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
    }
    val productRepository = ProductRepository(dynamoDbEnhancedClient)
    val productService = ProductService(productRepository)
    configureRouting(productService)
    val orderRepository = OrderRepository(dynamoDbEnhancedClient)
    val orderService = OrderService(orderRepository)
    configureRouting(orderService)
    val userRepository = UserRepository(dynamoDbEnhancedClient)
    val userService = UserService(userRepository)
    configureRouting(userService)
    val medicationRepository = MedicationRepository(dynamoDbEnhancedClient)
    val medicationService = MedicationService(medicationRepository)
    configureMedicationRouting(medicationService)
    val fortuneService = FortuneService()
    configureRouting(fortuneService)
}
