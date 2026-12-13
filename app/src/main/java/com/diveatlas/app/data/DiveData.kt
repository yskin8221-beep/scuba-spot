package com.diveatlas.app.data

import kotlin.math.cos
import kotlin.math.roundToInt

enum class DiveRegion(val label: String, val emoji: String) {
    ASIA("아시아", "🌏"),
    OCEANIA("오세아니아", "🦘"),
    EUROPE("유럽", "🏰"),
    AFRICA("아프리카", "🌍"),
    AMERICAS("아메리카", "🌎")
}

enum class Difficulty(val label: String) {
    BEGINNER("입문"),
    INTERMEDIATE("중급"),
    ADVANCED("고급")
}

/**
 * 전 세계 다이빙 스팟 1곳.
 * 수온/시야/수심은 계절 평균 가이드값이며 실제 컨디션은 현지 샵 브리핑으로 확인한다.
 */
data class DiveSpot(
    val id: String,
    val nameKo: String,
    val nameEn: String,
    val country: String,
    val region: DiveRegion,
    val lat: Double,
    val lng: Double,
    val emoji: String,
    val description: String,
    val highlights: List<String>,
    val marineLife: List<String>,
    val bestMonths: List<Int>,
    val avoidMonths: List<Int>,
    val peakNote: String,
    val offSeasonNote: String,
    val waterTempMin: Int,
    val waterTempMax: Int,
    val visibilityMin: Int,
    val visibilityMax: Int,
    val depthMax: Int,
    val difficulty: Difficulty,
    val entryType: String,
    val priceLevel: Int,
    val rating: Double,
    val certNote: String,
    val tip: String
) {
    fun isBestMonth(month: Int): Boolean = month in bestMonths
    fun isAvoidMonth(month: Int): Boolean = month in avoidMonths

    /** 남반구는 수온 피크가 2월, 북반구는 8월인 단순 계절 모델. */
    fun tempForMonth(month: Int): Int {
        val peakMonth = if (lat >= 0) 8 else 2
        val mid = (waterTempMin + waterTempMax) / 2.0
        val amp = (waterTempMax - waterTempMin) / 2.0
        val phase = 2.0 * Math.PI * (month - peakMonth) / 12.0
        return (mid + amp * cos(phase)).roundToInt()
    }

    fun visibilityForMonth(month: Int): Int = when {
        isBestMonth(month) -> ((visibilityMin + visibilityMax) / 2.0).roundToInt()
        isAvoidMonth(month) -> visibilityMin
        else -> ((visibilityMin + visibilityMax) / 2.0).roundToInt().coerceAtLeast(visibilityMin)
    }

    fun seasonLabelFor(month: Int): String = when {
        isBestMonth(month) -> "성수기"
        isAvoidMonth(month) -> "비수기"
        else -> "평수기"
    }
}

object DiveData {

    val spots: List<DiveSpot> = listOf(

        // ---------------------------------------------------------------- ASIA
        DiveSpot(
            id = "raja-ampat", nameKo = "라자암팟", nameEn = "Raja Ampat", country = "인도네시아",
            region = DiveRegion.ASIA, lat = -0.5, lng = 130.5, emoji = "🪸",
            description = "인도네시아 파푸아 인근 수천 개 섬이 흩어진 군도. 지구에서 산호 다양성이 가장 높은 바다로 꼽힌다.",
            highlights = listOf("형형색색 소프트코랄 정원 드리프트", "피그미 해마와 희귀한 웜지(누디브랜치) 매크로", "섬 사이 수로에서 만나는 만타와 리프샤크", "석회암 카르스트섬 위로 파이오니어 보트 투어"),
            marineLife = listOf("만타레이", "피그미 해마", "리프샤크", "혹등고래(시즌)"),
            bestMonths = listOf(10, 11, 12, 1, 2, 3, 4), avoidMonths = listOf(6, 7, 8),
            peakNote = "10~4월이 바람과 파도가 잔잔한 성수기입니다.", offSeasonNote = "6~8월은 바람이 세고 우기가 섞여 보트 이동이 힘들어집니다.",
            waterTempMin = 27, waterTempMax = 30, visibilityMin = 15, visibilityMax = 30, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리브어보드/리조트 보트", priceLevel = 3, rating = 4.9,
            certNote = "어드밴스드 권장 · 강한 조류 대처 능력 필요", tip = "리모트 지역이라 이동 시간이 깁니다. 항공+국내선+보트 일정을 하루 여유 있게 잡으세요."
        ),
        DiveSpot(
            id = "komodo", nameKo = "코모도", nameEn = "Komodo", country = "인도네시아",
            region = DiveRegion.ASIA, lat = -8.6, lng = 119.4, emoji = "🐉",
            description = "코모도 드래곤의 섬 코모도와 플로레스섬 사이 해역. 조류가 빚어낸 온화한 물살과 역동적인 다이빙으로 유명하다.",
            highlights = listOf("조류를 타고 도는 채널 드리프트 다이빙", "육상 코모도 드래곤 트레킹", "핑크 비치와 화산섬 풍경", "만타 포인트에서의 청소소 관찰"),
            marineLife = listOf("만타레이", "거북", "리프샤크", "참치 떼"),
            bestMonths = listOf(4, 5, 6, 9, 10, 11), avoidMonths = listOf(1, 2, 3),
            peakNote = "4~6월, 9~11전이 물이 맑고 바람이 적은 성수기입니다.", offSeasonNote = "1~3월 우기에는 파도와 탁한 물이 잦습니다.",
            waterTempMin = 26, waterTempMax = 29, visibilityMin = 10, visibilityMax = 25, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리브어보드/리조트 보트", priceLevel = 3, rating = 4.8,
            certNote = "어드밴스드 필수 권장 · 조류 다이빙 경험 필요", tip = "남부 코모도는 수온 차가 크니 후드 슈트를 챙기고, 드래곤 트레킹 신발을 따로 가져가세요."
        ),
        DiveSpot(
            id = "tubbataha", nameKo = "투바타하", nameEn = "Tubbataha Reefs", country = "필리핀",
            region = DiveRegion.ASIA, lat = 10.5, lng = 119.5, emoji = "🏝️",
            description = "팔라완 서쪽 술루해 한복판의 해양보호구. 3~6월 단기간만 열리는 유네스코급 리모트 리프다.",
            highlights = listOf("수직 드롭오프 월과 깨끗한 산호초", "상어와 참치 떼가 도는 외해 리프", "거대 해초밭과 희귀 산호 군락", "리브어보드에서만 닿는 완전한 원시 바다"),
            marineLife = listOf("그레이 리프샤크", "참치", "거북", "나폴레옹 피시"),
            bestMonths = listOf(3, 4, 5), avoidMonths = listOf(7, 8, 9, 10, 11, 12, 1, 2),
            peakNote = "3~5월이 투바타하의 유일한 시즌입니다. 이 외에는 공원 자체가 닫힙니다.", offSeasonNote = "6~2월은 출입이 금지되어 비수기가 아니라 '시즌 오프'입니다.",
            waterTempMin = 27, waterTempMax = 29, visibilityMin = 25, visibilityMax = 40, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리브어보드 전용", priceLevel = 3, rating = 4.9,
            certNote = "어드밴스드 + 리브어보드 경험 권장", tip = "시즌이 짧아 예약 경쟁이 치열합니다. 최소 6개월 전 예약하고, 멀미약을 챙기세요."
        ),
        DiveSpot(
            id = "anilao", nameKo = "아니라우", nameEn = "Anilao", country = "필리핀",
            region = DiveRegion.ASIA, lat = 13.7, lng = 121.0, emoji = "🦀",
            description = "마닐라에서 차로 2~3시간인 바탄가스주의 매크로 다이빙 성지. 작은 생물을 가까이에서 찍는 재미가 크다.",
            highlights = listOf("누디브랜치·피그미 해마 매크로 천국", "블랙샌드 지형의 독특한 풍경", "초보자도 쉽게 배우는 비치 엔트리 코스", "카메라 다이버를 위한 스팟이 풍부함"),
            marineLife = listOf("누디브랜치", "피그미 해마", "오징어", "블루링 문어"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5), avoidMonths = listOf(6, 7, 8, 9),
            peakNote = "마른 계절인 11~5월이 성수기입니다.", offSeasonNote = "6~9월 몬순(하바갓)에는 파도가 세고 시야가 떨어집니다.",
            waterTempMin = 27, waterTempMax = 30, visibilityMin = 8, visibilityMax = 20, depthMax = 30,
            difficulty = Difficulty.INTERMEDIATE, entryType = "해안(비치)·보트 믹스", priceLevel = 1, rating = 4.5,
            certNote = "오픈워터부터 가능 · 매크로 촬영 시 추가 교육 추천", tip = "블랙샌드는 부력과 중성부력 연습에 최적입니다. 릴(reel) 사용법을 배우면 더 깊이 들어갈 수 있어요."
        ),
        DiveSpot(
            id = "similan", nameKo = "시밀란 제도", nameEn = "Similan Islands", country = "태국",
            region = DiveRegion.ASIA, lat = 8.65, lng = 97.65, emoji = "🪨",
            description = "안다만해의 화강암 봉우리와 백사장 섬들. 거대한 바위 지형과 흰산호초가 공존하는 태국 대표 다이빙 지역이다.",
            highlights = listOf("화강암 볼더 사이를 통과하는 스윔스루", "고래상어 시즌(1~4월) 조우 기회", "리슐리우 록의 소프트코랄 정원", "섬 위 백사장과 스노클링"),
            marineLife = listOf("고래상어", "레오파드 샤크", "거북", "참치 떼"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4), avoidMonths = listOf(5, 6, 7, 8, 9, 10),
            peakNote = "11~4월 건기에 공원이 열리고 성수기가 시작됩니다.", offSeasonNote = "5~10월은 국립공원 폐쇄 + 몬순 시즌이라 다이빙이 중단됩니다.",
            waterTempMin = 28, waterTempMax = 30, visibilityMin = 20, visibilityMax = 35, depthMax = 40,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리브어보드/스피드보트", priceLevel = 2, rating = 4.7,
            certNote = "어드밴스드 권장", tip = "공원 입장료와 환경세가 따로 있습니다. 현지 샵 패키지에 포함 여부 확인하세요."
        ),
        DiveSpot(
            id = "sipadan", nameKo = "시파단", nameEn = "Sipadan", country = "말레이시아",
            region = DiveRegion.ASIA, lat = 4.1, lng = 118.6, emoji = "🐢",
            description = "보르네오 동쪽 외해의 오션섬. 하루 방문객 수가 제한되는 세계 최고 수준의 드롭오프 다이빙 포인트다.",
            highlights = listOf("Barracuda Point의 바라쿠다 토네이도", "거북과 상어가 도는 수직 벽 드리프트", "섬 주변을 도는 거북 떼와 잔잔한 라군", "허가제로 지켜지는 원시 생태계"),
            marineLife = listOf("바다거북", "바라쿠다 떼", "화이트팁 리프샤크", "혹코리 상어"),
            bestMonths = listOf(3, 4, 5, 6, 7, 8), avoidMonths = listOf(11, 12, 1),
            peakNote = "3~8월 동북몬순이 끝난 뒤가 성수기입니다.", offSeasonNote = "11~1월 동북몬순에는 파도가 높고 허가 운항이 불안정합니다.",
            waterTempMin = 27, waterTempMax = 29, visibilityMin = 20, visibilityMax = 35, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리조트 보트 (허가 필수)", priceLevel = 2, rating = 4.9,
            certNote = "어드밴스드 + 딥·드리프트 경험 권장 · 일일 허가 인원 제한", tip = "시파단 허가는 리조트 몫이 정해져 있어 조기 마감됩니다. 숙박과 함께 묶어서 예약하세요."
        ),
        DiveSpot(
            id = "maldives", nameKo = "몰디브 아톨 채널", nameEn = "Maldives Atoll Channels", country = "몰디브",
            region = DiveRegion.ASIA, lat = 4.2, lng = 73.5, emoji = "🦈",
            description = "인도양의 산호 아톨 사이에 조류가 오가는 채널들. 몬순 방향에 따라 달라지는 다이빙 포인트가 매력이다.",
            highlights = listOf("채널 조류를 타는 스릴 있는 드리프트", "청소소에서 몰려드는 샤크 떼", "만타 만남의 청소소 다이빙", "리조트·리브어보드에서 즐기는 라군 다이빙"),
            marineLife = listOf("그레이 리프샤크", "만타레이", "거북", "타이거 샤크(시즌)"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4), avoidMonths = listOf(5, 6, 7, 8, 9),
            peakNote = "마른 계절 11~4월이 북동몬순 성수기입니다.", offSeasonNote = "5~9월 남서몬순에는 비바람이 잦고 시야가 변동됩니다.",
            waterTempMin = 28, waterTempMax = 30, visibilityMin = 20, visibilityMax = 35, depthMax = 40,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 다이빙 센터/리브어보드", priceLevel = 3, rating = 4.8,
            certNote = "어드밴스드 권장 · 리프 후크 사용법 숙지", tip = "채널 다이빙은 조류 읽기 교육이 필수입니다. 현지 가이드의 리프 후크를 이용해 벽에 고정해 보세요."
        ),
        DiveSpot(
            id = "okinawa-kerama", nameKo = "오키나와 게라마", nameEn = "Kerama Islands, Okinawa", country = "일본",
            region = DiveRegion.ASIA, lat = 26.2, lng = 127.3, emoji = "🐠",
            description = "오키나와 나하에서 배로 30~50분인 게라마 제도. 에메랄드빛 라군과 산호초, 일본어 안내가 장점이다.",
            highlights = listOf("케라마 블루라 불리는 투명한 바다", "바다거북과 산호초 스노클링/다이빙", "작은 섬들을 도는 보트 다이빙", "일본 본토에서 항공으로 당일 이동 가능"),
            marineLife = listOf("바다거북", "쥐치·열대어 떼", "산호초 물고기", "만타(우연히)"),
            bestMonths = listOf(4, 5, 6, 7, 8, 9, 10), avoidMonths = listOf(1, 2),
            peakNote = "4~10월 수온이 오르고 바다가 잔잔한 성수기입니다.", offSeasonNote = "12~2월은 수온이 떨어지고 북풍으로 결항이 잦습니다.",
            waterTempMin = 21, waterTempMax = 28, visibilityMin = 15, visibilityMax = 30, depthMax = 30,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트", priceLevel = 1, rating = 4.4,
            certNote = "체험 다이빙부터 가능", tip = "여름 장마와 태풍 시즌(7~9월)에는 일정에 하루 여유를 두세요."
        ),
        DiveSpot(
            id = "jeju", nameKo = "제주도", nameEn = "Jeju Island", country = "한국",
            region = DiveRegion.ASIA, lat = 33.4, lng = 126.6, emoji = "🌋",
            description = "국내에서 가장 접근성 좋은 다이빙 섬. 여름철 해녀 문화권의 바다와 제주 연안 리프를 만날 수 있다.",
            highlights = listOf("국내 당일/주말 다이빙 여행 가능", "연안 리프와 해조류 숲", "여름철 따뜻한 수온과 스노클링", "해녀 체험과 연계한 육상 일정"),
            marineLife = listOf("쏨뱅이·볼락", "성게", "해삼", "놀래기"),
            bestMonths = listOf(6, 7, 8, 9), avoidMonths = listOf(12, 1, 2),
            peakNote = "6~9월 수온이 가장 높고 햇살 좋은 여름이 성수기입니다.", offSeasonNote = "겨울철은 북서풍과 낮은 수온으로 다이빙이 힘듭니다. 드라이슈트/체험 중심 일정으로 전환하세요.",
            waterTempMin = 14, waterTempMax = 25, visibilityMin = 8, visibilityMax = 20, depthMax = 25,
            difficulty = Difficulty.BEGINNER, entryType = "해안(비치)·보트", priceLevel = 1, rating = 3.9,
            certNote = "체험 다이빙부터 가능 · 겨울은 드라이슈트 권장", tip = "시야는 날씨 변동이 큽니다. 강풍 예보가 있으면 문섬/범섬 등 포인트를 샵과 조정하세요."
        ),
        DiveSpot(
            id = "palau", nameKo = "팔라우", nameEn = "Palau", country = "팔라우",
            region = DiveRegion.ASIA, lat = 7.5, lng = 134.5, emoji = "🌀",
            description = "태평양의 섬나라 팔라우. 강한 조류의 블루 코너와 세계적 드롭오프, 해파리 호수로 유명하다.",
            highlights = listOf("Blue Corner에서 리프 후크로 벽에 버티는 다이빙", "German Channel의 만타 청소소", "Ulong Channel의 드리프트", "해파리 호수 스노클링(특수 허가)"),
            marineLife = listOf("그레이 리프샤크", "만타", "바라쿠다", "나폴레옹 피시"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5), avoidMonths = listOf(7, 8, 9),
            peakNote = "11~5월 건기에 시야가 가장 좋습니다.", offSeasonNote = "7~9월은 우기와 태풍 영향으로 이동이 불안정할 수 있습니다.",
            waterTempMin = 27, waterTempMax = 29, visibilityMin = 20, visibilityMax = 35, depthMax = 35,
            difficulty = Difficulty.ADVANCED, entryType = "리조트 보트", priceLevel = 3, rating = 4.8,
            certNote = "어드밴스드 + 리프 후크 경험 필수", tip = "팔라우는 산호 보호 규제가 엄격합니다. 선크림 성분과 플라스틱 사용 제한을 꼭 확인하세요."
        ),
        DiveSpot(
            id = "coron", nameKo = "코론", nameEn = "Coron", country = "필리핀",
            region = DiveRegion.ASIA, lat = 12.0, lng = 120.2, emoji = "🚢",
            description = "팔라완 북부 코론만에 가라앉은 제2차대전 일본군 난파선 10여 척이 모인 난파선 다이빙의 성지다.",
            highlights = listOf("보는 순간 압도적인 대형 난파선 내부 침투", "Kayangan Lake와 Twin Lagoon 라군 풍경", "Barracuda Lake의 담수·해수 층(할로클라인)", "초보자도 볼 수 있는 얕은 난파선"),
            marineLife = listOf("스윗립 떼", "그루퍼", "바라쿠다", "갑각류"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5), avoidMonths = listOf(6, 7, 8, 9, 10),
            peakNote = "마른 계절 11~5월이 성수기입니다.", offSeasonNote = "6~10월 몬순/태풍 시즌에는 결항과 탁한 물이 잦습니다.",
            waterTempMin = 27, waterTempMax = 29, visibilityMin = 10, visibilityMax = 25, depthMax = 40,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 1, rating = 4.6,
            certNote = "난파선 침투는 어드밴스드+난파선 특강 권장", tip = "난파선 내부는 날카롭고 어둡습니다. 랜턴과 릴/라인을 다루는 교육을 먼저 받으세요."
        ),

        // ---------------------------------------------------------------- OCEANIA
        DiveSpot(
            id = "great-barrier-reef", nameKo = "그레이트 배리어 리프", nameEn = "Great Barrier Reef", country = "오스트레일리아",
            region = DiveRegion.OCEANIA, lat = -18.3, lng = 147.7, emoji = "🪸",
            description = "세계 최대의 산호초 시스템. 케언즈와 포트더글러스에서 출발하는 보트 다이빙이 중심이다.",
            highlights = listOf("광활한 산호초 가든과 스노클링", "외해 리본 리프의 드롭오프", "초보자 코스부터 어드밴스드 리브어보드까지", "겨울철 혹등고래 시즌 조우"),
            marineLife = listOf("바다거북", "리프샤크", "나폴레옹 피시", "혹등고래(겨울)"),
            bestMonths = listOf(5, 6, 7, 8, 9, 10, 11), avoidMonths = listOf(1, 2, 3),
            peakNote = "5~11월 남반구 겨울~봄이 건조하고 시야가 좋습니다.", offSeasonNote = "1~3월 여름은 사이클론·해파리(스팅어) 시즌이라 주의가 필요합니다.",
            waterTempMin = 22, waterTempMax = 28, visibilityMin = 15, visibilityMax = 30, depthMax = 35,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트/리브어보드", priceLevel = 2, rating = 4.6,
            certNote = "체험 다이빙부터 가능", tip = "여름철 스팅어 슈트(전신 래시가드)를 착용하는 것이 관례입니다. 현지 샵에서 대여하세요."
        ),
        DiveSpot(
            id = "ningaloo", nameKo = "닝갈루 리프", nameEn = "Ningaloo Reef", country = "오스트레일리아",
            region = DiveRegion.OCEANIA, lat = -21.8, lng = 113.9, emoji = "🐋",
            description = "서호주 해안과 붙은 거대한 프린징 리프. 매년 3~8월 고래상어가 몰려오는 것으로 유명하다.",
            highlights = listOf("고래상어와 함께 수영하는 스노클링", "해안에서 바로 들어가는 라군 다이빙", "만타와 거북이 지나는 산호초", "엑스마우스/코럴베이 마을 여행"),
            marineLife = listOf("고래상어", "만타레이", "바다거북", "함메르샤크(우연히)"),
            bestMonths = listOf(3, 4, 5, 6, 7, 8, 9), avoidMonths = listOf(12, 1, 2),
            peakNote = "3~9월 고래상어 시즌이자 쾌적한 날씨의 성수기입니다.", offSeasonNote = "12~2월 여름은 폭염과 사이클론 위험이 있습니다.",
            waterTempMin = 22, waterTempMax = 27, visibilityMin = 15, visibilityMax = 30, depthMax = 30,
            difficulty = Difficulty.BEGINNER, entryType = "해안·보트 믹스", priceLevel = 2, rating = 4.7,
            certNote = "스노클링 중심 · 다이빙은 오픈워터부터", tip = "고래상어 투어는 엄격한 거리 규정이 있습니다. 가이드 지시를 지켜 스트레스를 주지 마세요."
        ),
        DiveSpot(
            id = "poor-knights", nameKo = "푸어 나이츠 제도", nameEn = "Poor Knights Islands", country = "뉴질랜드",
            region = DiveRegion.OCEANIA, lat = -35.5, lng = 174.8, emoji = "🐟",
            description = "뉴질랜드 북섬 동쪽 외해의 화산섬군. 터널과 아치, 해조숲이 아름다운 온대 다이빙 명소다.",
            highlights = listOf("Rikoriko Cave 등 대형 터널 탐험", "거대한 해조숲과 스냅퍼 떼", "난파선 선상 다이빙", "겨울에도 따뜻한 쿠로시오 해류"),
            marineLife = listOf("스냅퍼", "존 도리", "가오리", "바다표범 농장(시즌)"),
            bestMonths = listOf(1, 2, 3, 4), avoidMonths = listOf(6, 7, 8),
            peakNote = "남반구 여름인 1~4월이 수온·일조 모두 좋은 성수기입니다.", offSeasonNote = "6~8월 겨울은 파도가 높고 일조량이 적습니다.",
            waterTempMin = 17, waterTempMax = 23, visibilityMin = 15, visibilityMax = 30, depthMax = 35,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 2, rating = 4.5,
            certNote = "어드밴스드 권장 · 터널은 가이드와 함께", tip = "화산섬이라 발이 험합니다. 보트 승하차 시 안전에 유의하세요."
        ),
        DiveSpot(
            id = "beqa-fiji", nameKo = "베카 라군", nameEn = "Beqa Lagoon", country = "피지",
            region = DiveRegion.OCEANIA, lat = -18.1, lng = 178.4, emoji = "🦈",
            description = "피지 본섬 남쪽 라군. 훈련된 가이드가 피딩하는 상어 다이빙으로 세계적인 명성을 얻었다.",
            highlights = listOf("황소상어·레몬상어 피딩 다이빙", "형형색색 소프트코랄 월", "얕고 따뜻한 라군 스노클링", "피지안 문화 마을 투어 연계"),
            marineLife = listOf("황소상어", "레몬상어", "화이트팁 리프", "타이거 샤크(시즌)"),
            bestMonths = listOf(5, 6, 7, 8, 9, 10), avoidMonths = listOf(12, 1, 2, 3),
            peakNote = "5~10월 건조한 남반구 겨울이 성수기입니다.", offSeasonNote = "12~3월은 우기와 사이클론 시즌입니다.",
            waterTempMin = 25, waterTempMax = 29, visibilityMin = 15, visibilityMax = 30, depthMax = 25,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 2, rating = 4.6,
            certNote = "어드밴스드 권장 · 가이드 지시 엄수", tip = "상어 피딩은 지정된 위치에서만 움직입니다. 카메라 플래시 규칙도 미리 확인하세요."
        ),
        DiveSpot(
            id = "rangiroa", nameKo = "랑이로아", nameEn = "Rangiroa", country = "프랑스령 폴리네시아",
            region = DiveRegion.OCEANIA, lat = -15.1, lng = -147.6, emoji = "🐬",
            description = "세계 최대급 아톨 중 하나. 두 개의 좁은 채널로 조수가 드나드는 강렬한 패스 다이빙이 유명하다.",
            highlights = listOf("Tiputa Pass의 돌고래와 상어 떼 드리프트", "블루홀과 산호 정원", "아톨 라군의 청정 민물·바닷물 혼합 지대", "프랑스령 섬마을의 여유로운 일정"),
            marineLife = listOf("돌고래", "그레이 리프샤크", "거북", "나폴레옹 피시"),
            bestMonths = listOf(5, 6, 7, 8, 9, 10, 11), avoidMonths = listOf(1, 2, 3, 4),
            peakNote = "5~11월 건조 시즌이 성수기입니다.", offSeasonNote = "1~4월 우기·사이클론 시즌에는 항공과 바다가 불안정합니다.",
            waterTempMin = 26, waterTempMax = 29, visibilityMin = 20, visibilityMax = 40, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리조트 보트", priceLevel = 3, rating = 4.8,
            certNote = "어드밴스드 필수 · 패스 다이빙 경험 권장", tip = "패스 조류는 방향이 시간에 따라 바뀝니다. 현지 조석표에 맞춰 다이빙 시간을 잡으세요."
        ),

        // ---------------------------------------------------------------- EUROPE
        DiveSpot(
            id = "malta", nameKo = "몰타", nameEn = "Malta", country = "몰타",
            region = DiveRegion.EUROPE, lat = 35.9, lng = 14.4, emoji = "🚢",
            description = "지중해 중앙의 섬나라. 난파선과 동굴, 크리스털빛 바다가 모인 유럽 다이빙의 중심지다.",
            highlights = listOf("제2차대전·페리 난파선 침투", "Gozo Blue Hole과 내륙바다 동굴", "초보자도 타는 얕은 암초 코스", "다이빙 후 이어지는 지중해 섬 여행"),
            marineLife = listOf("사자고기", "옥토퍼스", "그루퍼", "참치 떼(시즌)"),
            bestMonths = listOf(5, 6, 7, 8, 9, 10), avoidMonths = listOf(12, 1, 2),
            peakNote = "5~10월 지중해 여름이 성수기입니다.", offSeasonNote = "12~2월 겨울풍으로 결항이 잦고 수온이 낮습니다.",
            waterTempMin = 16, waterTempMax = 26, visibilityMin = 15, visibilityMax = 35, depthMax = 45,
            difficulty = Difficulty.BEGINNER, entryType = "보트·해안 믹스", priceLevel = 1, rating = 4.5,
            certNote = "체험부터 가능 · 깊은 난파선은 테크니컬 별도", tip = "Gozo Blue Hole은 풍랑에 약합니다. 날씨 예보를 보고 일정을 앞당기세요."
        ),
        DiveSpot(
            id = "vis-croatia", nameKo = "비스섬", nameEn = "Vis Island", country = "크로아티아",
            region = DiveRegion.EUROPE, lat = 43.05, lng = 16.2, emoji = "⚓",
            description = "크로아티아 아드리아해의 외딴 섬. 제2차대전 폭격기 난파선과 청동동굴로 유명한 투명도 최고급 스팟이다.",
            highlights = listOf("해저에 가라앉은 B-17 폭격기 난파선", "Medvedina Cave 동굴 탐험", "맑은 아드리아해의 수직 벽", "고요한 섬마을에서의 느린 여행"),
            marineLife = listOf("랍스터", "옥토퍼스", "스콜피온피시", "참돔"),
            bestMonths = listOf(6, 7, 8, 9), avoidMonths = listOf(11, 12, 1, 2, 3),
            peakNote = "6~9월 여름이 수온·시야 모두 좋은 성수기입니다.", offSeasonNote = "겨울철 보라(Bora) 강풍으로 보트 운항이 어렵습니다.",
            waterTempMin = 18, waterTempMax = 25, visibilityMin = 20, visibilityMax = 40, depthMax = 40,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 1, rating = 4.4,
            certNote = "어드밴스드 권장 · 동굴은 가이드 동반", tip = "섬에 진입하려면 스플리트에서 페리를 타야 합니다. 여름 성수기 페리는 조기 예약이 안전합니다."
        ),
        DiveSpot(
            id = "zakynthos", nameKo = "자킨토스", nameEn = "Zakynthos", country = "그리스",
            region = DiveRegion.EUROPE, lat = 37.8, lng = 20.7, emoji = "🐢",
            description = "그리스 이오니아해의 섬. 바다거북 산란 해변과 카메오섬 일대 동굴 다이빙으로 가족 여행객에게도 인기다.",
            highlights = listOf("Keri Caves 동굴과 아치 탐험", "바다거북 서식 해변 스노클링", "얕고 따뜻한 초보자 코스", "그리스 섬 특유의 여유로운 일정"),
            marineLife = listOf("바다거북", "옥토퍼스", "참돔", "해마"),
            bestMonths = listOf(6, 7, 8, 9), avoidMonths = listOf(11, 12, 1, 2, 3),
            peakNote = "6~9월 따뜻한 여름이 성수기입니다.", offSeasonNote = "겨울철 바람이 세고 상점·보트 운항이 줄어듭니다.",
            waterTempMin = 19, waterTempMax = 25, visibilityMin = 15, visibilityMax = 30, depthMax = 30,
            difficulty = Difficulty.BEGINNER, entryType = "보트·해안 믹스", priceLevel = 1, rating = 4.2,
            certNote = "체험 다이빙부터 가능", tip = "거북 산란 해변은 보호구역이라 접근이 제한될 수 있습니다. 현지 안내 표지를 확인하세요."
        ),
        DiveSpot(
            id = "silfra", nameKo = "실프라", nameEn = "Silfra", country = "아이슬란드",
            region = DiveRegion.EUROPE, lat = 64.25, lng = -21.12, emoji = "🧊",
            description = "유네스코 세계유산 싱벨리어 국립공원의 틈새. 북미판과 유라시아판 사이에 빙하 여과수가 가득 찬 세계 최고 투명도 스팟이다.",
            highlights = listOf("두 대륙판 사이 협곡 수영", "100m 이상 보이는 빙하 여과수", "물고기 없는 순수한 바위 협곡의 미니멀 풍경", "드라이슈트 다이빙의 색다른 경험"),
            marineLife = listOf("거의 없음 (민물 협곡)", "작은 수초", "석회암 지형"),
            bestMonths = listOf(6, 7, 8, 9), avoidMonths = listOf(12, 1),
            peakNote = "6~9월 백야로 가장 오래 잠수할 수 있는 성수기입니다.", offSeasonNote = "12월은 극야라 낮 시간이 극히 짧아 사실상 비수기입니다.",
            waterTempMin = 2, waterTempMax = 4, visibilityMin = 80, visibilityMax = 120, depthMax = 18,
            difficulty = Difficulty.ADVANCED, entryType = "해안 엔트리 (드라이슈트 필수)", priceLevel = 2, rating = 4.8,
            certNote = "드라이슈트 자격 필수 · 찬물 적응 교육 필요", tip = "수온 2°C입니다. 손이 시려 장비 조작이 어렵기 때문에 사전 드라이슈트 연습이 필수입니다."
        ),
        DiveSpot(
            id = "saltstraumen", nameKo = "솔트스트라우멘", nameEn = "Saltstraumen", country = "노르웨이",
            region = DiveRegion.EUROPE, lat = 67.23, lng = 14.61, emoji = "🌪️",
            description = "세계에서 가장 강한 조류 갭 중 하나. 북극권 피오르의 거센 물살에 대구 떼가 모이는 다이빙이다.",
            highlights = listOf("세계 최강 조류 속 드리프트 다이빙", "대구와 폴록의 거대한 떼", "해조숲과 북극권 풍경", "로포텐 여행과 연계한 캠핑/피오르 투어"),
            marineLife = listOf("대구", "폴록", "해조류", "미역무리"),
            bestMonths = listOf(5, 6, 7, 8, 9), avoidMonths = listOf(11, 12, 1, 2),
            peakNote = "5~9월 백야와 온화한 날씨가 성수기입니다.", offSeasonNote = "11~2월 극야와 겨울 폭풍으로 사실상 오프시즌입니다.",
            waterTempMin = 6, waterTempMax = 14, visibilityMin = 8, visibilityMax = 20, depthMax = 30,
            difficulty = Difficulty.ADVANCED, entryType = "보트 드리프트", priceLevel = 2, rating = 4.4,
            certNote = "어드밴스드 + 드리프트 경험 필수 · 드라이슈트 권장", tip = "조류 방향이 시간에 따라 바뀌므로 현지 가이드가 잡는 시간표에 정확히 맞춰야 합니다."
        ),

        // ---------------------------------------------------------------- AFRICA
        DiveSpot(
            id = "dahab-blue-hole", nameKo = "다합 블루홀", nameEn = "Dahab Blue Hole", country = "이집트",
            region = DiveRegion.AFRICA, lat = 28.57, lng = 34.54, emoji = "🪨",
            description = "홍해 연안 다합의 거대한 침수 싱크홀. 입구의 아치(56m)를 통과하는 테크니컬 다이버들의 성지이자 경외의 장소다.",
            highlights = listOf("깊이 130m에 이르는 거대 블루홀 하강", "입구의 아치를 향한 벽 다이빙", "Canyon 지형의 스윔스루", "베두인 마을 해변에서의 여유로운 휴식"),
            marineLife = listOf("나폴레옹 피시", "리프샤크", "거북", "산호초 물고기"),
            bestMonths = listOf(9, 10, 11, 3, 4, 5), avoidMonths = listOf(7, 8),
            peakNote = "봄·가을(9~11월, 3~5월)이 더위와 바람 모두 적당한 성수기입니다.", offSeasonNote = "6~8월 한여름은 극심한 더위로 낮 다이빙이 힘듭니다.",
            waterTempMin = 24, waterTempMax = 28, visibilityMin = 25, visibilityMax = 40, depthMax = 56,
            difficulty = Difficulty.ADVANCED, entryType = "해안(비치) 엔트리", priceLevel = 1, rating = 4.5,
            certNote = "아치는 테크니컬·케이브 교육 필수 · 레크리에이션은 아치 밖에서", tip = "블루홀 아치는 초보자 접근 금지구역입니다. 반드시 가이드와 허용 수심 안에서만 다이빙하세요."
        ),
        DiveSpot(
            id = "mnemba", nameKo = "음넴바섬", nameEn = "Mnemba Island", country = "탄자니아",
            region = DiveRegion.AFRICA, lat = -6.0, lng = 39.42, emoji = "🐢",
            description = "잔지바르 동쪽의 개인섬 보호구역. 거북 산란지와 깨끗한 산호초로 유명한 인도양의 보석이다.",
            highlights = listOf("거북 산란·부화 시즌 관찰(가이드 동반)", "돌고래 무리와 함께 수영", "얕은 산호 정원 스노클링", "낙원섬 리조트에서의 다이빙+휴양"),
            marineLife = listOf("바다거북", "돌고래", "리프샤크", "산호초 물고기"),
            bestMonths = listOf(6, 7, 8, 9, 10, 1, 2), avoidMonths = listOf(4, 5),
            peakNote = "6~10월, 1~2월이 건조한 성수기입니다.", offSeasonNote = "4~5월 긴 우기(마수카)에는 바다 상태가 좋지 않습니다.",
            waterTempMin = 25, waterTempMax = 29, visibilityMin = 15, visibilityMax = 30, depthMax = 30,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트", priceLevel = 2, rating = 4.4,
            certNote = "체험 다이빙부터 가능", tip = "보호구역이라 보트 이동 시간과 규칙이 엄격합니다. 현지 브리핑을 꼭 들으세요."
        ),
        DiveSpot(
            id = "aliwal-shoal", nameKo = "알리왈 숄", nameEn = "Aliwal Shoal", country = "남아프리카공화국",
            region = DiveRegion.AFRICA, lat = -30.24, lng = 30.82, emoji = "🦈",
            description = "콰줄루나탈 연안의 이질적인 침수 리프. 겨울 래그드투스 샤크와 사르딘 런의 현장이다.",
            highlights = listOf("겨울철 래그드투스 샤크 집합지 관찰", "6~7월 사르딘 런(정어리 떼) 목격 기회", "Protea Banks의 타이거 샤크 시즌 다이빙", "남아공 동해안의 와일드한 바다"),
            marineLife = listOf("래그드투스 샤크", "타이거 샤크", "거북", "가오리"),
            bestMonths = listOf(6, 7, 8, 9), avoidMonths = listOf(12, 1, 2, 3),
            peakNote = "6~9월 겨울철이 샤크 시즌으로 성수기입니다.", offSeasonNote = "12~3월 여름은 탁한 물과 높은 파도가 잦습니다.",
            waterTempMin = 17, waterTempMax = 24, visibilityMin = 10, visibilityMax = 25, depthMax = 30,
            difficulty = Difficulty.ADVANCED, entryType = "리조트 보트", priceLevel = 2, rating = 4.6,
            certNote = "어드밴스드 권장 · 샤크 가이드 동반 필수", tip = "샤크 다이빙은 피딩이 아닌 자연 관찰이 원칙입니다. 현지 가이드의 위치 지시를 엄수하세요."
        ),
        DiveSpot(
            id = "mauritius", nameKo = "모리셔스 플릭앙플락", nameEn = "Flic en Flac, Mauritius", country = "모리셔스",
            region = DiveRegion.AFRICA, lat = -20.27, lng = 57.37, emoji = "🌴",
            description = "인도양의 휴양 섬. 서해안 플릭앙플락의 산호초와 난파선, 돌고래 투어가 인기다.",
            highlights = listOf("얕은 산호초와 난파선 포인트", "아침 돌고래 스노클링 투어", "Le Morne 카이트 해변의 풍경", "리조트 휴양과 다이빙을 한 번에"),
            marineLife = listOf("돌고래", "거북", "리프샤크", "산호초 물고기"),
            bestMonths = listOf(5, 6, 7, 8, 9, 10, 11), avoidMonths = listOf(1, 2, 3),
            peakNote = "5~11월 건조한 겨울~봄이 성수기입니다.", offSeasonNote = "1~3월 사이클론 시즌에는 바다 상태가 나빠집니다.",
            waterTempMin = 23, waterTempMax = 28, visibilityMin = 15, visibilityMax = 30, depthMax = 35,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트", priceLevel = 2, rating = 4.3,
            certNote = "체험 다이빙부터 가능", tip = "돌고래 투어는 해뜰 무렵이 최적입니다. 다이빙 일정과 겹치지 않게 아침 일정을 나눠 잡으세요."
        ),
        DiveSpot(
            id = "seychelles", nameKo = "세이셸 마헤", nameEn = "Mahé, Seychelles", country = "세이셸",
            region = DiveRegion.AFRICA, lat = -4.65, lng = 55.49, emoji = "🐠",
            description = "인도양의 화강암 섬나라. 거대한 바위 사이 산호초와 해양공원 다이빙으로 유명하다.",
            highlights = listOf("화강암 볼더와 산호가 섞인 풍경", "해양공원 보호구역 다이빙", "거북과 리프샤크가 흔한 얕은 바다", "섬 hopping 여행과 결합한 일정"),
            marineLife = listOf("바다거북", "리프샤크", "그루퍼", "나폴레옹 피시"),
            bestMonths = listOf(4, 5, 10, 11), avoidMonths = listOf(1, 2, 7, 8),
            peakNote = "몬순이 바뀌는 4~5월, 10~11월이 가장 잔잔한 성수기입니다.", offSeasonNote = "1~2월 북서몬순과 7~8월 남동몬순 강풍 시기에는 파도가 높습니다.",
            waterTempMin = 26, waterTempMax = 29, visibilityMin = 12, visibilityMax = 30, depthMax = 30,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 3, rating = 4.4,
            certNote = "오픈워터부터 가능", tip = "섬마다 이동 보트편이 드뭅니다. 다이빙 샵의 픽업 가능 해변을 미리 확인하세요."
        ),

        // ---------------------------------------------------------------- AMERICAS
        DiveSpot(
            id = "belize-blue-hole", nameKo = "그레이트 블루홀", nameEn = "Great Blue Hole", country = "벨리즈",
            region = DiveRegion.AMERICAS, lat = 17.32, lng = -87.53, emoji = "🔵",
            description = "카리브해 산호초 한가운데 벌어진 직경 300m의 싱크홀. 우주에서 보이는 거대한 원형 구멍이다.",
            highlights = listOf("종유석이 늘어선 싱크홀 내부 벽 하강", "입구에서 만나는 카리브 리프샤크", "하늘에서 본 완벽한 원형 블루홀 스노클링", "Turneffe Atoll 리프 투어 연계"),
            marineLife = listOf("카리브 리프샤크", "거북", "그루퍼", "산호초 물고기"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5), avoidMonths = listOf(6, 7, 8, 9, 10),
            peakNote = "11~5월 건기가 성수기입니다.", offSeasonNote = "6~10월 우기·허리케인 시즌에는 이동 보트가 자주 결항됩니다.",
            waterTempMin = 26, waterTempMax = 29, visibilityMin = 30, visibilityMax = 50, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리조트 보트 (원거리 이동)", priceLevel = 2, rating = 4.6,
            certNote = "어드밴스드 권장 · 싱크홀 하강은 가이드 동반", tip = "본토에서 보트로 2시간 이상 이동합니다. 일정에 이동일을 따로 잡으세요."
        ),
        DiveSpot(
            id = "cozumel", nameKo = "코수멜", nameEn = "Cozumel", country = "멕시코",
            region = DiveRegion.AMERICAS, lat = 20.42, lng = -86.92, emoji = "🐢",
            description = "유카탄반도 앞 카리브해의 드리프트 다이빙 섬. 따뜻한 해류가 맑은 물과 산호벽을 만들어낸다.",
            highlights = listOf("해류를 타는 끝없는 드리프트 다이빙", "산호 벽과 스윔스루 협곡", "거북과 가오리가 흔한 얕은 리프", "섬 일주와 해변 휴양 결합"),
            marineLife = listOf("바다거북", "남가오리", "산호초 물고기", "랍스터"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5, 6), avoidMonths = listOf(8, 9, 10),
            peakNote = "11~6월이 허리케인 없는 성수기입니다.", offSeasonNote = "8~10월 허리케인 시즌에는 강풍·결항이 잦습니다.",
            waterTempMin = 26, waterTempMax = 29, visibilityMin = 20, visibilityMax = 35, depthMax = 30,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트 드리프트", priceLevel = 1, rating = 4.5,
            certNote = "체험부터 가능 · 드리프트는 어드밴스드 권장", tip = "드리프트가 기본이라 SMB(표면신호부이) 사용법을 숙지하면 더 즐길 수 있습니다."
        ),
        DiveSpot(
            id = "cenotes", nameKo = "유카탄 세노떼", nameEn = "Cenotes of Yucatán", country = "멕시코",
            region = DiveRegion.AMERICAS, lat = 20.5, lng = -87.6, emoji = "💧",
            description = "유카탄반도 석회암에 뚫린 천연 싱크홀 호수들. 햇살 기둥이 물속으로 쏟아지는 담수 동굴 다이빙의 세계다.",
            highlights = listOf("빛 기둥이 떨어지는 동굴 수영/다이빙", "담수와 해수가 만나는 할로클라인 층", "마야 문명과 얽힌 신비로운 풍경", "스노클링만으로도 즐기는 세노떼 투어"),
            marineLife = listOf("담수어(모하라)", "박쥐(입구)", "수중 식물", "거의 없음 (담수)"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5), avoidMonths = listOf(9, 10),
            peakNote = "마른 계절 11~5월에 물이 맑고 빛이 강합니다.", offSeasonNote = "9~10월 우기에는 수위가 오르고 탁해집니다.",
            waterTempMin = 23, waterTempMax = 25, visibilityMin = 30, visibilityMax = 60, depthMax = 30,
            difficulty = Difficulty.ADVANCED, entryType = "해안 엔트리 (동굴 입구)", priceLevel = 2, rating = 4.7,
            certNote = "캐번 다이빙은 어드밴스드+캐번 특강 필수 · 케이브는 별도 자격", tip = "입구를 벗어나는 케이브 다이빙은 자격 없이 절대 진입하지 마세요. 가이드와 캐번 구역만 이용하세요."
        ),
        DiveSpot(
            id = "galapagos", nameKo = "갈라파고스", nameEn = "Galápagos", country = "에콰도르",
            region = DiveRegion.AMERICAS, lat = -0.74, lng = -90.9, emoji = "🦎",
            description = "적도 태평양의 화산 군도. 망치상어 무리와 바다이구아나 등 지구 어디에도 없는 생태계가 기다린다.",
            highlights = listOf("망치상어 학교와 다이빙", "바다이구아나와 함께 헤엄치기", "바다사자와 아기 상어 놀이", "다윈 연구기지 섬 투어"),
            marineLife = listOf("망치상어", "바다이구아나", "바다사자", "가오리"),
            bestMonths = listOf(6, 7, 8, 9, 10, 11, 12), avoidMonths = listOf(3, 4),
            peakNote = "6~12월 가루아(차가운) 시즌에 고래상어와 망치상어가 몰립니다.", offSeasonNote = "3~4월 따뜻한 비시즌에는 시야가 떨어지고 이동이 힘듭니다.",
            waterTempMin = 18, waterTempMax = 26, visibilityMin = 10, visibilityMax = 25, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리브어보드 전용", priceLevel = 3, rating = 4.9,
            certNote = "어드밴스드 필수 · 강한 조류·차가운 수온 대비 후드 슈트", tip = "수온 차가 커서 5mm 이상 슈트와 후드를 챙기세요. 고산 일정은 현기증 예방도 중요합니다."
        ),
        DiveSpot(
            id = "channel-islands", nameKo = "채널아일랜즈", nameEn = "Channel Islands", country = "미국 캘리포니아",
            region = DiveRegion.AMERICAS, lat = 33.95, lng = -119.92, emoji = "🌿",
            description = "로스앤젤레스 앞 태평양의 섬들. 거대한 자이언트 켈프 숲이 춤추는 미국 서해안 대표 다이빙이다.",
            highlights = listOf("햇살 아래 흔들리는 켈프 숲 사이 수영", "캘리포니아 주립물고기 가리발디", "해안 절벽과 동굴 라인", "캘리포니아 와인·해변 여행과 결합"),
            marineLife = listOf("가리발디", "바다사자", "쏨뱅이류", "거북(우연히)"),
            bestMonths = listOf(8, 9, 10), avoidMonths = listOf(1, 2, 3),
            peakNote = "8~10월 늦여름·가을이 수온이 가장 높고 켈프가 무성한 성수기입니다.", offSeasonNote = "1~3월 겨울 폭풍과 낮은 수온으로 다이빙이 어렵습니다.",
            waterTempMin = 14, waterTempMax = 20, visibilityMin = 8, visibilityMax = 20, depthMax = 25,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 1, rating = 4.4,
            certNote = "어드밴스드 권장 · 7mm 슈트/드라이슈트 추천", tip = "켈프가 장비에 얽히기 쉽습니다. 현지 샵에서 켈프 다이빙 브리핑을 꼭 들으세요."
        ),
        DiveSpot(
            id = "florida-keys", nameKo = "플로리다키스", nameEn = "Florida Keys", country = "미국 플로리다",
            region = DiveRegion.AMERICAS, lat = 24.65, lng = -81.35, emoji = "🌴",
            description = "미국 본토에서 쿠바를 향해 뻗은 산호섬 체인. 산호 복원 현장과 대형 난파선 다이빙으로 유명하다.",
            highlights = listOf("산호 복원 묘목장 다이빙(자원활동)", "Spiegel Grove 등 대형 난파선", "얕고 따뜻한 산호초 스노클링", "키웨스트 섬마을 여행"),
            marineLife = listOf("바다거북", "간호사 상어", "산호초 물고기", "가오리"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5), avoidMonths = listOf(8, 9, 10),
            peakNote = "11~5월 허리케인 없는 겨울~봄이 성수기입니다.", offSeasonNote = "8~10월 허리케인 시즌에는 결항과 비행 제한이 잦습니다.",
            waterTempMin = 24, waterTempMax = 29, visibilityMin = 10, visibilityMax = 20, depthMax = 25,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트", priceLevel = 1, rating = 4.2,
            certNote = "체험 다이빙부터 가능", tip = "여름철 천둥번개가 잦습니다. 오후 뇌우를 피한 아침 다이빙을 추천합니다."
        ),
        DiveSpot(
            id = "bonaire", nameKo = "보네르섬", nameEn = "Bonaire", country = "보네르섬",
            region = DiveRegion.AMERICAS, lat = 12.15, lng = -68.28, emoji = "🐚",
            description = "ABC섬 중 보네르. 섬 전체가 해양공원이라 탱크를 빌려 차로 이동하며 해안 다이빙을 즐기는 '탱크 앤 고'의 원조다.",
            highlights = listOf("차에서 바로 뛰어드는 숏 다이빙(비치 엔트리)", "보호구역의 깨끗한 산호초", "염전과 플라밍고가 있는 육상 풍경", "초보자도 쉽게 따라가는 완만한 릴리프"),
            marineLife = listOf("거북", "산호초 물고기", "가오리", "랍스터"),
            bestMonths = listOf(12, 1, 2, 3, 4, 5, 6, 7), avoidMonths = listOf(9, 10),
            peakNote = "12~7월이 바람이 적은 건기 성수기입니다.", offSeasonNote = "9~10월 늦허리케인 시즌에만 주의하면 됩니다.",
            waterTempMin = 26, waterTempMax = 29, visibilityMin = 20, visibilityMax = 35, depthMax = 35,
            difficulty = Difficulty.BEGINNER, entryType = "해안 숏 다이빙 (탱크 앤 고)", priceLevel = 1, rating = 4.6,
            certNote = "오픈워터부터 가능 · 나침반 내비게이션 교육 추천", tip = "섬 전체가 공원이라 다이빙 태그(입장료)가 필요합니다. 차 운전 시 염전길 바람에 주의하세요."
        ),
        DiveSpot(
            id = "kona-manta", nameKo = "코나 만타 나이트 다이빙", nameEn = "Kona Manta Night Dive", country = "미국 하와이",
            region = DiveRegion.AMERICAS, lat = 19.64, lng = -155.99, emoji = "🌙",
            description = "하와이 빅아일랜드 코나 해안의 밤바다. 플랑크톤 불빛에 모여드는 만타레이와 마주하는 야간 다이빙이다.",
            highlights = listOf("밤하늘 아래 만타레이가 머리 위를 도는 경험", "용암동굴과 해안 절벽 낮 다이빙", "일몰 크루즈와 스노클링 결합", "하와이 화산섬 여행의 하이라이트"),
            marineLife = listOf("만타레이", "거북", "리프샤크", "용암해안 산호초"),
            bestMonths = listOf(5, 6, 7, 8, 9, 10), avoidMonths = listOf(12, 1, 2),
            peakNote = "5~10월 여름~가을 바다가 잔잔한 성수기입니다.", offSeasonNote = "12~2월 겨울 서핑 시즌에는 파도가 높습니다.",
            waterTempMin = 24, waterTempMax = 27, visibilityMin = 15, visibilityMax = 30, depthMax = 15,
            difficulty = Difficulty.BEGINNER, entryType = "리조트 보트 (야간)", priceLevel = 2, rating = 4.7,
            certNote = "오픈워터 이상 · 야간 다이빙 교육을 받으면 더 안전", tip = "만타는 조명 아래로 모입니다. 손전등 대신 가이드의 조명을 따라 위치를 유지하세요."
        ),
        DiveSpot(
            id = "noronha", nameKo = "페르난두 지 노로냐", nameEn = "Fernando de Noronha", country = "브라질",
            region = DiveRegion.AMERICAS, lat = -3.85, lng = -32.41, emoji = "🐬",
            description = "브라질 본토에서 멀리 떨어진 대서양의 해양보호제도. 방울돌고래와 크리스털 같은 투명도로 유명하다.",
            highlights = listOf("방울돌고래 무리와 함께 수영", "바다거북이 가득한 얕은 만", "40m까지 보이는 투명도", "엄격히 보호되는 해양국립공원 풍경"),
            marineLife = listOf("돌고래", "바다거북", "망치상어", "산호초 물고기"),
            bestMonths = listOf(8, 9, 10, 11, 12, 1), avoidMonths = listOf(4, 5, 6),
            peakNote = "8~1월 건기에 시야가 최고조에 이릅니다.", offSeasonNote = "4~6월 우기에는 파도와 탁한 물이 잦습니다.",
            waterTempMin = 24, waterTempMax = 28, visibilityMin = 20, visibilityMax = 40, depthMax = 40,
            difficulty = Difficulty.ADVANCED, entryType = "리조트 보트", priceLevel = 3, rating = 4.7,
            certNote = "어드밴스드 권장", tip = "입장 인원이 제한되고 섬 내 이동 규정이 엄격합니다. 환경세와 일정 제한을 미리 확인하세요."
        ),
        DiveSpot(
            id = "nassau-shark", nameKo = "나소 샤크 다이빙", nameEn = "Nassau Shark Dive", country = "바하마",
            region = DiveRegion.AMERICAS, lat = 25.05, lng = -77.35, emoji = "🦈",
            description = "바하마 수도 나소 앞바다. 상어가 가이드 손에서 먹이를 받아먹는 유명 샤크 피딩 다이빙 현장이다.",
            highlights = listOf("레몬상어·카리브 리프샤크 피딩 관찰", "얕은 수심에서 즐기는 상어 근접 촬영", "밝고 따뜻한 카리브해 색감", "나소 섬마을과 크루즈 여행 결합"),
            marineLife = listOf("레몬상어", "카리브 리프샤크", "간호사 상어", "거북"),
            bestMonths = listOf(11, 12, 1, 2, 3, 4, 5, 6), avoidMonths = listOf(8, 9, 10),
            peakNote = "11~6월이 허리케인 없는 성수기입니다.", offSeasonNote = "8~10월 허리케인 시즌에는 결항이 잦습니다.",
            waterTempMin = 25, waterTempMax = 29, visibilityMin = 20, visibilityMax = 35, depthMax = 25,
            difficulty = Difficulty.INTERMEDIATE, entryType = "리조트 보트", priceLevel = 2, rating = 4.4,
            certNote = "어드밴스드 권장 · 가이드 지시 엄수", tip = "피딩 구역은 카메라 위치가 지정되어 있습니다. 손을 물 밖으로 내미는 행동은 금지입니다."
        )
    )

    fun spot(id: String): DiveSpot? = spots.firstOrNull { it.id == id }

    fun spotsIn(region: DiveRegion?): List<DiveSpot> =
        if (region == null) spots else spots.filter { it.region == region }

    fun search(query: String, region: DiveRegion? = null, favoritesOnly: Boolean = false, favoriteIds: Set<String> = emptySet()): List<DiveSpot> {
        val q = query.trim().lowercase()
        return spots.filter { s ->
            (region == null || s.region == region) &&
                (!favoritesOnly || s.id in favoriteIds) &&
                (q.isEmpty() || listOf(
                    s.nameKo, s.nameEn, s.country, s.description,
                    s.highlights.joinToString(" "), s.marineLife.joinToString(" ")
                ).any { it.lowercase().contains(q) })
        }
    }
}
