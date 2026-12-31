package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.model.WorkGoal
import kotlin.test.Test
import kotlin.test.assertEquals

class WorkGoalTest {

    @Test
    fun goal_is_8_12_for_a_single_entry() {
        assertEquals(492, WorkGoal.goalMinutes(1))
        assertEquals("8:12", WorkGoal.formatGoal(WorkGoal.goalMinutes(1)))
    }

    @Test
    fun goal_is_7_42_for_multiple_entries() {
        assertEquals(462, WorkGoal.goalMinutes(2))
        assertEquals(462, WorkGoal.goalMinutes(5))
        assertEquals("7:42", WorkGoal.formatGoal(WorkGoal.goalMinutes(2)))
    }

    @Test
    fun fraction_is_total_over_goal() {
        // 246 of 492 = 0.5
        assertEquals(0.5f, WorkGoal.fraction(246, 1))
        // 231 of 462 = 0.5
        assertEquals(0.5f, WorkGoal.fraction(231, 2))
    }

    @Test
    fun fraction_is_clamped_to_one_when_total_exceeds_goal() {
        assertEquals(1f, WorkGoal.fraction(600, 1))
        assertEquals(1f, WorkGoal.fraction(1000, 3))
    }

    @Test
    fun fraction_is_zero_for_no_worked_time() {
        assertEquals(0f, WorkGoal.fraction(0, 1))
    }
}
