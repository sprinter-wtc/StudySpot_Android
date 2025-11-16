package com.sprinter.studyspot.timer.viewmodel

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertNull
import org.junit.Before
import org.junit.Test

/**
 * ViewModel의 기록 데이터 로직 테스트
 * addRecordForTest(), getRecordById(), records 상태 변화 확인
 */
class TimerViewModelRecordTest {

    private lateinit var viewModel: TimerViewModel

    @Before
    fun setup() {
        viewModel = TimerViewModel()
    }

    @Test
    fun `기록 ID로 올바른 레코드를 조회한다`() {
        val record = viewModel.getRecordById("1")

        assertNotNull(record)
        assertEquals("자바스크립트", record?.title)
    }

    @Test
    fun `존재하지 않는 기록 ID 조회 시 null 반환`() {
        val record = viewModel.getRecordById("999")

        assertNull(record)
    }

    @Test
    fun `요일별 집중시간 Map이 올바르게 매핑되어 있다`() {
        val record = viewModel.getRecordById("2")

        assertEquals(1, record?.dayCounts?.get(1))
        assertEquals(1, record?.dayCounts?.get(3))
        assertEquals(1, record?.dayCounts?.get(4))
    }
}
