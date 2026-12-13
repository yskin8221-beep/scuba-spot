package com.diveatlas.app

import com.diveatlas.app.data.DiveData
import com.diveatlas.app.data.DiveRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiveDataTest {

    @Test
    fun spotsAreCompleteAndUnique() {
        val spots = DiveData.spots
        assertTrue("스팟 수가 너무 적음: ${spots.size}", spots.size >= 30)
        assertEquals("중복 id 존재", spots.size, spots.map { it.id }.distinct().size)
        for (spot in spots) {
            assertTrue("${spot.id}: nameKo 비어있음", spot.nameKo.isNotBlank())
            assertTrue("${spot.id}: nameEn 비어있음", spot.nameEn.isNotBlank())
            assertTrue("${spot.id}: country 비어있음", spot.country.isNotBlank())
            assertTrue("${spot.id}: description 비어있음", spot.description.isNotBlank())
            assertTrue("${spot.id}: highlights 비어있음", spot.highlights.isNotEmpty())
            assertTrue("${spot.id}: marineLife 비어있음", spot.marineLife.isNotEmpty())
            assertTrue("${spot.id}: bestMonths 비어있음", spot.bestMonths.isNotEmpty())
            assertTrue("${spot.id}: peakNote 비어있음", spot.peakNote.isNotBlank())
            assertTrue("${spot.id}: offSeasonNote 비어있음", spot.offSeasonNote.isNotBlank())
            assertTrue("${spot.id}: tip 비어있음", spot.tip.isNotBlank())
            assertTrue("${spot.id}: rating 범위", spot.rating in 1.0..5.0)
            assertTrue("${spot.id}: priceLevel 범위", spot.priceLevel in 1..3)
            assertTrue("${spot.id}: 수온 범위", spot.waterTempMin <= spot.waterTempMax)
            assertTrue("${spot.id}: 시야 범위", spot.visibilityMin <= spot.visibilityMax)
            assertTrue("${spot.id}: 위도 범위", spot.lat in -90.0..90.0)
            assertTrue("${spot.id}: 경도 범위", spot.lng in -180.0..180.0)
            assertTrue("${spot.id}: bestMonths 1~12", spot.bestMonths.all { it in 1..12 })
            assertTrue("${spot.id}: avoidMonths 1~12", spot.avoidMonths.all { it in 1..12 })
            assertTrue("${spot.id}: 성수기/비수기 겹침", spot.bestMonths.intersect(spot.avoidMonths.toSet()).isEmpty())
            // 월별 수온 모델: 범위 안에 들어와야 한다.
            for (m in 1..12) {
                val t = spot.tempForMonth(m)
                assertTrue("${spot.id} ${m}월 수온=$t 범위 이탈", t in spot.waterTempMin..spot.waterTempMax)
            }
        }
    }

    @Test
    fun everyRegionIsRepresented() {
        for (region in DiveRegion.entries) {
            assertTrue("$region 스팟 없음", DiveData.spotsIn(region).isNotEmpty())
        }
    }

    @Test
    fun searchFindsByNameCountryAndMarineLife() {
        assertTrue(DiveData.search("라자암팟").any { it.id == "raja-ampat" })
        assertTrue(DiveData.search("몰디브").any { it.id == "maldives" })
        assertTrue(DiveData.search("만타").any { it.id == "raja-ampat" || it.id == "maldives" })
        assertTrue(DiveData.search("").size == DiveData.spots.size)
    }

    @Test
    fun seasonLogicSplitsHemispheres() {
        // 북반구 스팟은 8월, 남반구 스팟은 2월에 수온이 가장 높아야 한다.
        val north = DiveData.spot("jeju")!!
        val south = DiveData.spot("great-barrier-reef")!!
        // 반올림 동률(인접 월 동일 정수 수온)을 허용하고 피크 월의 수온이 최대인지 확인한다.
        assertTrue("북반구 8월 피크 아님", (1..12).all { north.tempForMonth(8) >= north.tempForMonth(it) })
        assertTrue("남반구 2월 피크 아님", (1..12).all { south.tempForMonth(2) >= south.tempForMonth(it) })
    }
}
