package com.sprinter.studyspot.timer.viewmodel

import androidx.compose.ui.graphics.Color
import com.sprinter.studyspot.timer.ui.component.TimerItemData
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * 타이머 추가/삭제/수정 로직 검증
 * 타이머 전체 시간 계산 기능 테스트
 * selectedTab 상태 유지 여부 확인
 */
class TimerViewModelTest {
    private lateinit var viewModel: TimerViewModel

    @Before
    fun setup() {
        viewModel = TimerViewModel()
    }

    @Test
    fun `타이머 추가 시 리스트에 정상적으로 포함된다`() {
        val timer =
            TimerItemData(
                id = "test",
                title = "테스트 타이머",
                color = Color(0xFFFF0000),
                hour = 1,
                minute = 10,
                second = 5,
            )

        viewModel.addTimer(timer)

        assertTrue(viewModel.timers.contains(timer))
    }

    @Test
    fun `타이머 삭제 시 리스트에서 제거된다`() {
        val timer =
            TimerItemData(
                id = "delete-test",
                title = "삭제용 타이머",
                color = Color(0xFFFF0000),
                hour = 0,
                minute = 30,
                second = 0,
            )

        viewModel.addTimer(timer)
        viewModel.deleteTimer("delete-test")

        assertFalse(viewModel.timers.contains(timer))
    }

    @Test
    fun `기록 ID로 레코드를 정상적으로 조회한다`() {
        val record = viewModel.getRecordById("1")
        assertEquals("자바스크립트", record?.title)
    }

    @Test
    fun `타이머 수정 시 기존 값이 업데이트된다`() {
        val timer =
            TimerItemData(
                id = "update-test",
                title = "Old",
                color = Color(0xFFFF0000),
                hour = 0,
                minute = 30,
                second = 0,
            )

        viewModel.addTimer(timer)

        val updated =
            TimerItemData(
                id = "update-test",
                title = "New",
                color = Color(0xFF00FF00),
                hour = 1,
                minute = 0,
                second = 0,
            )

        viewModel.updateTimer(updated)

        assertEquals("New", viewModel.timers.first { it.id == "update-test" }.title)
    }

    @Test
    fun `존재하지 않는 ID 삭제 시 오류 없이 유지된다`() {
        val initialSize = viewModel.timers.size
        viewModel.deleteTimer("not-found")
        assertEquals(initialSize, viewModel.timers.size)
    }

    @Test
    fun `타이머 수정 시 리스트 크기는 유지된다`() {
        val timer =
            TimerItemData(
                id = "size-test",
                title = "원본",
                color = Color(0xFFFF0000),
                hour = 0,
                minute = 10,
                second = 0,
            )

        viewModel.addTimer(timer)
        val sizeBefore = viewModel.timers.size

        val updated =
            timer.copy(
                title = "수정된 타이머",
                minute = 20,
            )
        viewModel.updateTimer(updated)

        val sizeAfter = viewModel.timers.size
        assertEquals(sizeBefore, sizeAfter)
    }

    @Test
    fun `여러 타이머 추가 후 일부 삭제 시 남은 타이머 수가 예상과 같다`() {
        val t1 = TimerItemData("t1", "타이머1", Color(0xFFFF0000), 0, 10, 0)
        val t2 = TimerItemData("t2", "타이머2", Color(0xFFFF0000), 0, 20, 0)
        val t3 = TimerItemData("t3", "타이머3", Color(0xFFFF0000), 0, 30, 0)

        viewModel.addTimer(t1)
        viewModel.addTimer(t2)
        viewModel.addTimer(t3)

        viewModel.deleteTimer("t2")

        assertEquals(2, viewModel.timers.size)
        assertTrue(viewModel.timers.any { it.id == "t1" })
        assertTrue(viewModel.timers.any { it.id == "t3" })
        assertFalse(viewModel.timers.any { it.id == "t2" })
    }
}
