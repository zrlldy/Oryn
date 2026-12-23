package com.example.oryn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginTest {

    private val ana = Employee("Ana Cruz", "1234")
    private val ben = Employee("Ben", "5678")
    private val all = listOf(ana, ben)

    @Test fun usernameIgnoresCaseAndOuterSpaces() = assertEquals(ana, Login.find(all, " ana cruz ", "1234"))

    @Test fun pinMustBelongToTheUsername() = assertNull(Login.find(all, "Ana Cruz", "5678"))

    @Test fun employeesMayShareAPin() {
        val cara = Employee("Cara", "1234")
        assertEquals(cara, Login.find(all + cara, "Cara", "1234"))
    }

    @Test fun unknownOrEmptyUsernameFails() {
        assertNull(Login.find(all, "Cara", "1234"))
        assertNull(Login.find(all, "", "1234"))
    }

    @Test fun newEmployeesGetACharacterThatNobodyHas() {
        assertEquals(0, freeFace(emptyList()))
        assertEquals(2, freeFace(listOf(ana.copy(face = 0), ben.copy(face = 1))))
        assertEquals("the one of someone who left", 0, freeFace(listOf(ben.copy(face = 1), ana.copy(face = 2))))
    }

    @Test fun idleTimeRunsOutAfter60Seconds() {
        assertEquals(60_000L, Login.idleLeft(1_000, 1_000))
        assertEquals(1L, Login.idleLeft(0, 59_999))
        assertEquals(0L, Login.idleLeft(0, 500_000))
    }
}
