package logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.encoder.PatternLayoutEncoder
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.ConsoleAppender
import org.slf4j.LoggerFactory

fun setupLogback() {
    val context = LoggerFactory.getILoggerFactory() as LoggerContext
    context.reset() // Clear default configuration

    // 1. Configure Encoder (Format)
    val encoder = PatternLayoutEncoder()
    encoder.setContext(context)
//    encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n")
    encoder.start()

    // 2. Configure Console Appender
    val consoleAppender = ConsoleAppender<ILoggingEvent?>()
    consoleAppender.setContext(context)
    consoleAppender.setName("CONSOLE")
    consoleAppender.setEncoder(encoder)
    consoleAppender.start()

    // 3. Configure Root Logger
    val rootLogger: Logger = context.getLogger(Logger.ROOT_LOGGER_NAME)
    rootLogger.setLevel(Level.INFO)
    rootLogger.addAppender(consoleAppender)

    // 4. Set Specific Logger Levels (Package or Class name)
//    context.getLogger("com.yourapp.service").setLevel(Level.DEBUG)
//    context.getLogger("org.hibernate.SQL").setLevel(Level.WARN)
//    context.getLogger("org.springframework").setLevel(Level.ERROR)
}