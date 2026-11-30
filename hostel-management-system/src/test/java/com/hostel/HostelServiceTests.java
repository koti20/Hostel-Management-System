package com.hostel;

import com.hostel.dto.HostelStudentDTO;
import com.hostel.entity.HostelStudent;
import com.hostel.exception.InvalidDataException;
import com.hostel.repository.HostelRepository;
import com.hostel.service.HostelServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

/** Pure unit tests (no DB needed). */
class HostelServiceTests {

    private final HostelRepository repo = Mockito.mock(HostelRepository.class);
    private final HostelServiceImpl service = new HostelServiceImpl(repo);

    private HostelStudentDTO dto(String room, String total, String paid) {
        HostelStudentDTO d = new HostelStudentDTO();
        d.setStudentName("Asha");
        d.setRoomNumber(room);
        d.setAdmissionDate(LocalDate.of(2025, 6, 1));
        d.setTotalFees(new BigDecimal(total));
        d.setFeesPaid(new BigDecimal(paid));
        return d;
    }

    @Test
    void pendingFeesIsCalculated() {
        Mockito.when(repo.save(any(HostelStudent.class))).thenAnswer(i -> i.getArgument(0));
        HostelStudentDTO out = service.addStudent(dto("A-101", "50000.00", "20000.00"));
        assertEquals(new BigDecimal("30000.00"), out.getPendingFees());
    }

    @Test
    void invalidRoomRejected() {
        assertThrows(InvalidDataException.class, () -> service.addStudent(dto("ROOM#1", "100", "10")));
    }

    @Test
    void negativeFeesRejected() {
        assertThrows(InvalidDataException.class, () -> service.addStudent(dto("A-101", "100", "-5")));
    }

    @Test
    void paidMoreThanTotalRejected() {
        assertThrows(InvalidDataException.class, () -> service.addStudent(dto("A-101", "100", "150")));
    }
}
