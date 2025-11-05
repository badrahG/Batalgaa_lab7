package calendar;

import org.junit.jupiter.api.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Lab 08 - Structural Testing
 * Statement Coverage 100% хүрэх зорилготой тест
 * 
 * Энэ тест нь Lab 07-д хамрагдаагүй кодын хэсгүүдийг тестлэнэ:
 * - toString() методууд
 * - Getter методууд
 * - Branch boundary conditions
 * - Null parameter checks
 * - Edge cases
 */
@DisplayName("Structural Testing - Code Coverage 100%")
class StructuralTest {
    
    private CalendarManager calendar;
    private LocalDateTime validStart;
    private LocalDateTime validEnd;
    private Set<String> participants;

    @BeforeEach
    void setUp() {
        calendar = new CalendarManager();
        validStart = LocalDateTime.of(2025, 11, 5, 10, 0);
        validEnd = LocalDateTime.of(2025, 11, 5, 11, 0);
        
        participants = new HashSet<>();
        participants.add("Болд");
        participants.add("Дорж");
        
        // Өрөө болон ажилтан бүртгэх
        calendar.addRoom("Өрөө-101");
        calendar.addRoom("Өрөө-102");
        calendar.addEmployee("Болд");
        calendar.addEmployee("Дорж");
        calendar.addEmployee("Сэргэлэн");
    }

    // ==========================================
    // STATEMENT COVERAGE: toString() методууд
    // ==========================================

    @Test
    @DisplayName("Coverage: Meeting.toString() метод")
    void testMeetingToString() {
        Meeting meeting = new Meeting(
            "Долоо хоногийн уулзалт",
            validStart,
            validEnd,
            "Өрөө-101",
            participants
        );
        
        String result = meeting.toString();
        
        assertNotNull(result, "toString() null буцаахгүй байх ёстой");
        assertTrue(result.contains("Долоо хоногийн уулзалт"), "Уулзалтын нэр байх ёстой");
        assertTrue(result.contains("Өрөө-101"), "Өрөөний нэр байх ёстой");
        assertTrue(result.contains("Болд"), "Оролцогч байх ёстой");
    }

    // ==========================================
    // STATEMENT COVERAGE: Getter методууд
    // ==========================================

    @Test
    @DisplayName("Coverage: CalendarManager.getAllMeetings()")
    void testGetAllMeetings() {
        // Эхлээд хоосон
        List<Meeting> empty = calendar.getAllMeetings();
        assertEquals(0, empty.size(), "Эхлээд хоосон байх ёстой");
        
        // Уулзалт нэмэх
        Set<String> p1 = new HashSet<>(Arrays.asList("Болд"));
        calendar.scheduleMeeting("Уулзалт 1", validStart, validEnd, "Өрөө-101", p1);
        
        List<Meeting> meetings = calendar.getAllMeetings();
        assertEquals(1, meetings.size(), "1 уулзалт байх ёстой");
        
        // Returned list-г өөрчилсөн ч CalendarManager-д нөлөөлөхгүй (defensive copy)
        meetings.add(null);
        assertEquals(1, calendar.getAllMeetings().size(), "Immutable байх ёстой");
    }

    @Test
    @DisplayName("Coverage: CalendarManager.getRooms()")
    void testGetRooms() {
        Set<String> rooms = calendar.getRooms();
        
        assertEquals(2, rooms.size(), "2 өрөө байх ёстой");
        assertTrue(rooms.contains("Өрөө-101"), "Өрөө-101 байх ёстой");
        assertTrue(rooms.contains("Өрөө-102"), "Өрөө-102 байх ёстой");
        
        // Returned set-г өөрчилсөн ч нөлөөлөхгүй
        rooms.add("Өрөө-999");
        assertEquals(2, calendar.getRooms().size(), "Immutable байх ёстой");
    }

    @Test
    @DisplayName("Coverage: CalendarManager.getEmployees()")
    void testGetEmployees() {
        Set<String> employees = calendar.getEmployees();
        
        assertEquals(3, employees.size(), "3 ажилтан байх ёстой");
        assertTrue(employees.contains("Болд"));
        assertTrue(employees.contains("Дорж"));
        assertTrue(employees.contains("Сэргэлэн"));
        
        // Immutable шалгах
        employees.clear();
        assertEquals(3, calendar.getEmployees().size(), "Immutable байх ёстой");
    }

    @Test
    @DisplayName("Coverage: Meeting.getParticipants() - Defensive copy")
    void testGetParticipantsDefensiveCopy() {
        Meeting meeting = new Meeting("Уулзалт", validStart, validEnd, "Өрөө-101", participants);
        
        Set<String> returned = meeting.getParticipants();
        int originalSize = returned.size();
        
        // Returned set-г өөрчлөх
        returned.add("Мөнх");
        returned.add("Түмэн");
        
        // Анхны Meeting объектод нөлөөлөхгүй
        assertEquals(originalSize, meeting.getParticipants().size(), 
                    "getParticipants() defensive copy буцаах ёстой");
    }

    // ==========================================
    // BRANCH COVERAGE: overlaps() boundary conditions
    // ==========================================

    @Test
    @DisplayName("Branch: overlaps() - давхцахгүй (эхлэхээс өмнө дуусна)")
    void testOverlaps_EndBeforeStart() {
        Meeting meeting = new Meeting("Уулзалт 1", validStart, validEnd, "Өрөө-101", participants);
        
        // Шинэ уулзалт эхлэхээс өмнө дуусна
        LocalDateTime newStart = validStart.minusHours(2);
        LocalDateTime newEnd = validStart.minusMinutes(1);
        
        assertFalse(meeting.overlaps(newStart, newEnd), 
                   "Өмнө дууссан уулзалт давхцахгүй");
    }

    @Test
    @DisplayName("Branch: overlaps() - давхцахгүй (дууссаны дараа эхэлнэ)")
    void testOverlaps_StartAfterEnd() {
        Meeting meeting = new Meeting("Уулзалт 1", validStart, validEnd, "Өрөө-101", participants);
        
        // Шинэ уулзалт дууссаны дараа эхэлнэ
        LocalDateTime newStart = validEnd.plusMinutes(1);
        LocalDateTime newEnd = validEnd.plusHours(2);
        
        assertFalse(meeting.overlaps(newStart, newEnd), 
                   "Дараа эхэлсэн уулзалт давхцахгүй");
    }

    @Test
    @DisplayName("Branch: overlaps() - яг эхлэх цагт дуусна (boundary)")
    void testOverlaps_EndEqualsStart() {
        Meeting meeting = new Meeting("Уулзалт 1", validStart, validEnd, "Өрөө-101", participants);
        
        // Boundary: newEnd == meeting.startTime
        LocalDateTime newStart = validStart.minusHours(1);
        LocalDateTime newEnd = validStart; // Яг эхлэх цагт
        
        assertFalse(meeting.overlaps(newStart, newEnd), 
                   "end == startTime байвал давхцахгүй");
    }

    @Test
    @DisplayName("Branch: overlaps() - яг дуусах цагт эхэлнэ (boundary)")
    void testOverlaps_StartEqualsEnd() {
        Meeting meeting = new Meeting("Уулзалт 1", validStart, validEnd, "Өрөө-101", participants);
        
        // Boundary: newStart == meeting.endTime
        LocalDateTime newStart = validEnd; // Яг дуусах цагт
        LocalDateTime newEnd = validEnd.plusHours(1);
        
        assertFalse(meeting.overlaps(newStart, newEnd), 
                   "start == endTime байвал давхцахгүй");
    }

    @Test
    @DisplayName("Branch: overlaps() - Meeting object overload")
    void testOverlapsWithMeetingObject() {
        Set<String> p1 = new HashSet<>(Arrays.asList("Болд"));
        Set<String> p2 = new HashSet<>(Arrays.asList("Дорж"));
        
        Meeting meeting1 = new Meeting("Уулзалт 1", validStart, validEnd, "Өрөө-101", p1);
        
        // Давхцаж байгаа уулзалт
        LocalDateTime overlapStart = validStart.plusMinutes(30);
        LocalDateTime overlapEnd = validEnd.plusMinutes(30);
        Meeting meeting2 = new Meeting("Уулзалт 2", overlapStart, overlapEnd, "Өрөө-102", p2);
        
        assertTrue(meeting1.overlaps(meeting2), "Meeting object-той давхцал илрүүлэх");
        assertTrue(meeting2.overlaps(meeting1), "Харилцан давхцана");
    }

    // ==========================================
    // BRANCH COVERAGE: isRoomAvailable & isPersonAvailable
    // ==========================================

    @Test
    @DisplayName("Branch: isRoomAvailable - бүртгэлгүй өрөө")
    void testIsRoomAvailable_UnregisteredRoom() {
        boolean result = calendar.isRoomAvailable("Өрөө-999", validStart, validEnd);
        
        assertFalse(result, "Бүртгэлгүй өрөө false буцаах ёстой");
    }

    @Test
    @DisplayName("Branch: isPersonAvailable - бүртгэлгүй хүн")
    void testIsPersonAvailable_UnregisteredPerson() {
        boolean result = calendar.isPersonAvailable("Мөнх", validStart, validEnd);
        
        assertFalse(result, "Бүртгэлгүй хүн false буцаах ёстой");
    }

    @Test
    @DisplayName("Branch: isRoomAvailable - null parameters")
    void testIsRoomAvailable_NullParameters() {
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.isRoomAvailable(null, validStart, validEnd);
        }, "Null өрөө exception шидэх ёстой");
        
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.isRoomAvailable("Өрөө-101", null, validEnd);
        }, "Null startTime exception шидэх ёстой");
        
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.isRoomAvailable("Өрөө-101", validStart, null);
        }, "Null endTime exception шидэх ёстой");
    }

    @Test
    @DisplayName("Branch: isPersonAvailable - null parameters")
    void testIsPersonAvailable_NullParameters() {
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.isPersonAvailable(null, validStart, validEnd);
        }, "Null хүн exception шидэх ёстой");
        
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.isPersonAvailable("Болд", null, validEnd);
        }, "Null startTime exception шидэх ёстой");
        
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.isPersonAvailable("Болд", validStart, null);
        }, "Null endTime exception шидэх ёстой");
    }

    // ==========================================
    // BRANCH COVERAGE: scheduleBreak
    // ==========================================

    @Test
    @DisplayName("Branch: scheduleBreak - BREAK өрөө автомат үүсэх")
    void testScheduleBreak_AutoCreateBreakRoom() {
        // BREAK өрөө байхгүй
        assertFalse(calendar.getRooms().contains("BREAK"), "BREAK өрөө эхлээд байхгүй");
        
        // Амралт товлох
        boolean result = calendar.scheduleBreak("Болд", validStart, validEnd);
        
        assertTrue(result, "Амралт амжилттай товлогдох ёстой");
        assertTrue(calendar.getRooms().contains("BREAK"), "BREAK өрөө автоматаар үүсэх ёстой");
    }

    @Test
    @DisplayName("Branch: scheduleBreak - завгүй хүн")
    void testScheduleBreak_BusyPerson() {
        Set<String> p1 = new HashSet<>(Arrays.asList("Болд"));
        
        // Эхлээд уулзалт товлох
        calendar.scheduleMeeting("Уулзалт", validStart, validEnd, "Өрөө-101", p1);
        
        // Давхцаж байгаа амралт
        boolean result = calendar.scheduleBreak("Болд", validStart, validEnd);
        
        assertFalse(result, "Завгүй хүнд амралт товлогдохгүй");
    }

    @Test
    @DisplayName("Branch: scheduleBreak - бүртгэлгүй хүн")
    void testScheduleBreak_UnregisteredPerson() {
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.scheduleBreak("Мөнх", validStart, validEnd);
        }, "Бүртгэлгүй хүнд амралт товлох боломжгүй");
    }

    // ==========================================
    // STATEMENT COVERAGE: getRoomSchedule & getPersonSchedule
    // ==========================================

    @Test
    @DisplayName("Coverage: getRoomSchedule - null parameter")
    void testGetRoomSchedule_NullParameter() {
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.getRoomSchedule(null);
        }, "Null өрөө exception шидэх ёстой");
    }

    @Test
    @DisplayName("Coverage: getPersonSchedule - null parameter")
    void testGetPersonSchedule_NullParameter() {
        assertThrows(IllegalArgumentException.class, () -> {
            calendar.getPersonSchedule(null);
        }, "Null хүн exception шидэх ёстой");
    }

    @Test
    @DisplayName("Coverage: getRoomSchedule - хоосон хуваарь")
    void testGetRoomSchedule_Empty() {
        List<Meeting> schedule = calendar.getRoomSchedule("Өрөө-101");
        
        assertNotNull(schedule, "List null биш байх ёстой");
        assertEquals(0, schedule.size(), "Хоосон list буцаах ёстой");
    }

    @Test
    @DisplayName("Coverage: getPersonSchedule - хоосон хуваарь")
    void testGetPersonSchedule_Empty() {
        List<Meeting> schedule = calendar.getPersonSchedule("Болд");
        
        assertNotNull(schedule, "List null биш байх ёстой");
        assertEquals(0, schedule.size(), "Хоосон list буцаах ёстой");
    }

    @Test
    @DisplayName("Coverage: getRoomSchedule - цаг дарааллаар эрэмбэлэгдсэн")
    void testGetRoomSchedule_Sorted() {
        Set<String> p1 = new HashSet<>(Arrays.asList("Болд"));
        Set<String> p2 = new HashSet<>(Arrays.asList("Дорж"));
        Set<String> p3 = new HashSet<>(Arrays.asList("Сэргэлэн"));
        
        // Дараалал алдагдуулан нэмэх
        LocalDateTime time1 = LocalDateTime.of(2025, 11, 5, 14, 0);
        LocalDateTime time2 = LocalDateTime.of(2025, 11, 5, 9, 0);
        LocalDateTime time3 = LocalDateTime.of(2025, 11, 5, 11, 0);
        
        calendar.scheduleMeeting("Уулзалт 2", time1, time1.plusHours(1), "Өрөө-101", p1);
        calendar.scheduleMeeting("Уулзалт 1", time2, time2.plusHours(1), "Өрөө-101", p2);
        calendar.scheduleMeeting("Уулзалт 3", time3, time3.plusHours(1), "Өрөө-101", p3);
        
        List<Meeting> schedule = calendar.getRoomSchedule("Өрөө-101");
        
        assertEquals(3, schedule.size());
        assertEquals("Уулзалт 1", schedule.get(0).getTitle(), "Эхний уулзалт 09:00");
        assertEquals("Уулзалт 3", schedule.get(1).getTitle(), "Дунд уулзалт 11:00");
        assertEquals("Уулзалт 2", schedule.get(2).getTitle(), "Сүүлийн уулзалт 14:00");
    }

    // ==========================================
    // EDGE CASES & BOUNDARY VALUES
    // ==========================================

    @Test
    @DisplayName("Edge: Өдрийн эхлэл - 00:00")
    void testMidnightMeeting() {
        LocalDateTime midnight = LocalDateTime.of(2025, 11, 5, 0, 0);
        LocalDateTime end = midnight.plusHours(1);
        
        Meeting meeting = new Meeting("Шөнийн уулзалт", midnight, end, "Өрөө-101", participants);
        
        assertNotNull(meeting);
        assertEquals(0, meeting.getStartTime().getHour());
    }

    @Test
    @DisplayName("Edge: Өдрийн төгсгөл - 23:59")
    void testLateNightMeeting() {
        LocalDateTime lateNight = LocalDateTime.of(2025, 11, 5, 23, 0);
        LocalDateTime nextDay = LocalDateTime.of(2025, 11, 6, 1, 0);
        
        Meeting meeting = new Meeting("Шөнийн уулзалт", lateNight, nextDay, "Өрөө-101", participants);
        
        assertNotNull(meeting);
        assertEquals(23, meeting.getStartTime().getHour());
    }

    @Test
    @DisplayName("Edge: 1 секундын уулзалт")
    void testOneSecondMeeting() {
        LocalDateTime start = LocalDateTime.of(2025, 11, 5, 10, 0, 0);
        LocalDateTime end = start.plusSeconds(1);
        
        Meeting meeting = new Meeting("Богино уулзалт", start, end, "Өрөө-101", participants);
        
        assertNotNull(meeting);
        assertEquals(1, java.time.Duration.between(start, end).getSeconds());
    }

    @Test
    @DisplayName("Edge: Олон оролцогчтой уулзалт")
    void testManyParticipants() {
        Set<String> many = new HashSet<>();
        for (int i = 1; i <= 10; i++) {
            String name = "Хүн" + i;
            calendar.addEmployee(name);
            many.add(name);
        }
        
        boolean result = calendar.scheduleMeeting("Том уулзалт", 
                                                  validStart, validEnd, 
                                                  "Өрөө-101", many);
        
        assertTrue(result, "Олон оролцогчтой уулзалт амжилттай");
        assertEquals(10, calendar.getAllMeetings().get(0).getParticipants().size());
    }

    // ==========================================
    // COMPLEX SCENARIOS - Integration Style
    // ==========================================

    @Test
    @DisplayName("Complex: Stream filter operations хамралт")
    void testComplexFilteringScenario() {
        Set<String> p1 = new HashSet<>(Arrays.asList("Болд"));
        Set<String> p2 = new HashSet<>(Arrays.asList("Дорж"));
        Set<String> p3 = new HashSet<>(Arrays.asList("Сэргэлэн"));
        
        LocalDateTime time1 = LocalDateTime.of(2025, 11, 5, 9, 0);
        LocalDateTime time2 = LocalDateTime.of(2025, 11, 5, 11, 0);
        LocalDateTime time3 = LocalDateTime.of(2025, 11, 5, 14, 0);
        
        // Өрөө-101-д 2 уулзалт
        calendar.scheduleMeeting("У1", time1, time1.plusHours(1), "Өрөө-101", p1);
        calendar.scheduleMeeting("У2", time2, time2.plusHours(1), "Өрөө-101", p2);
        
        // Өрөө-102-д 1 уулзалт
        calendar.scheduleMeeting("У3", time3, time3.plusHours(1), "Өрөө-102", p3);
        
        // Filter бүх branch-ууд ажиллана
        assertEquals(2, calendar.getRoomSchedule("Өрөө-101").size());
        assertEquals(1, calendar.getRoomSchedule("Өрөө-102").size());
        assertEquals(1, calendar.getPersonSchedule("Болд").size());
        assertEquals(1, calendar.getPersonSchedule("Дорж").size());
        assertEquals(1, calendar.getPersonSchedule("Сэргэлэн").size());
    }

    @AfterEach
    void tearDown() {
        calendar = null;
        participants = null;
    }
}