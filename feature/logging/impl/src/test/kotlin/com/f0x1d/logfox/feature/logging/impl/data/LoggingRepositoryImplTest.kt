package com.f0x1d.logfox.feature.logging.impl.data

import com.f0x1d.logfox.feature.logging.api.data.LogLineParser
import com.f0x1d.logfox.feature.logging.api.model.LogLine
import com.f0x1d.logfox.feature.terminals.api.base.Terminal
import com.f0x1d.logfox.feature.terminals.api.base.TerminalType
import com.f0x1d.logfox.feature.terminals.api.model.TerminalProcess
import com.f0x1d.logfox.feature.terminals.api.model.TerminalResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class LoggingRepositoryImplTest {

    @Test
    fun `start time keeps leading zeros of milliseconds`() {
        assertEquals("1700000000.005", logcatStartTime(1_700_000_000_005))
        assertEquals("1700000000.050", logcatStartTime(1_700_000_000_050))
        assertEquals("1700000000.500", logcatStartTime(1_700_000_000_500))
    }

    private fun logcatStartTime(timeMillis: Long): String {
        var executed = emptyList<String>()
        val terminal = object : Terminal {
            override val type = TerminalType.Default
            override val title = 0

            override suspend fun isSupported() = true

            override suspend fun executeNow(vararg command: String): TerminalResult =
                error("Not used")

            // No process, so the flow stops right after the command is built
            override fun execute(vararg command: String): TerminalProcess? {
                executed = command.toList()
                return null
            }
        }
        val parser = object : LogLineParser {
            override fun parse(id: Long, line: String): LogLine? = null
        }

        runBlocking {
            runCatching {
                LoggingRepositoryImpl(parser, Dispatchers.Unconfined)
                    .startLogging(terminal, startLogsTime = timeMillis)
                    .collect()
            }
        }
        return executed[executed.indexOf("-T") + 1]
    }
}
