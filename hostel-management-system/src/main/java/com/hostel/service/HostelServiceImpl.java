package com.hostel.service;

import com.hostel.dto.HostelStudentDTO;
import com.hostel.entity.HostelStudent;
import com.hostel.exception.InvalidDataException;
import com.hostel.exception.ResourceNotFoundException;
import com.hostel.repository.HostelRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional
public class HostelServiceImpl implements HostelService {

    private static final Pattern ROOM_PATTERN = Pattern.compile("^[A-Za-z]{1,2}-?\\d{1,3}$");

    private final HostelRepository repository;

    public HostelServiceImpl(HostelRepository repository) {
        this.repository = repository;
    }

    @Override
    public HostelStudentDTO addStudent(HostelStudentDTO dto) {
        validate(dto);
        HostelStudent entity = new HostelStudent();
        applyDtoToEntity(dto, entity);
        return toDto(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getAllStudents() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HostelStudentDTO getStudentById(Integer id) {
        return toDto(findOrThrow(id));
    }

    @Override
    public HostelStudentDTO updateStudent(Integer id, HostelStudentDTO dto) {
        HostelStudent existing = findOrThrow(id);
        validate(dto);
        applyDtoToEntity(dto, existing);
        return toDto(repository.save(existing));
    }

    @Override
    public void deleteStudent(Integer id) {
        repository.delete(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getStudentsWithPendingFees() {
        return repository.findByPendingFeesGreaterThan(BigDecimal.ZERO)
                .stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getStudentsByRoom(String roomNumber) {
        if (roomNumber == null || !ROOM_PATTERN.matcher(roomNumber).matches()) {
            throw new InvalidDataException("Invalid room number format: " + roomNumber);
        }
        return repository.findByRoomNumber(roomNumber).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<HostelStudentDTO> getAdmissionsBetween(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            throw new InvalidDataException("Start date must not be after end date");
        }
        return repository.findByAdmissionDateBetween(start, end).stream().map(this::toDto).toList();
    }

    private HostelStudent findOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hostel student not found with id: " + id));
    }

    /** Business validations: room format, non-negative fees, paid <= total. */
    private void validate(HostelStudentDTO dto) {
        if (dto.getRoomNumber() == null || !ROOM_PATTERN.matcher(dto.getRoomNumber()).matches()) {
            throw new InvalidDataException("Room number must match pattern like A-101 or B204");
        }
        if (dto.getTotalFees() == null || dto.getTotalFees().signum() < 0) {
            throw new InvalidDataException("Total fees cannot be negative");
        }
        if (dto.getFeesPaid() == null || dto.getFeesPaid().signum() < 0) {
            throw new InvalidDataException("Fees paid cannot be negative");
        }
        if (dto.getFeesPaid().compareTo(dto.getTotalFees()) > 0) {
            throw new InvalidDataException("Fees paid cannot exceed total fees");
        }
    }

    private void applyDtoToEntity(HostelStudentDTO dto, HostelStudent entity) {
        entity.setStudentName(dto.getStudentName().trim());
        entity.setRoomNumber(dto.getRoomNumber().toUpperCase());
        entity.setAdmissionDate(dto.getAdmissionDate());
        entity.setFeesPaid(dto.getFeesPaid());
        // PendingFees = TotalFees - FeesPaid
        entity.setPendingFees(dto.getTotalFees().subtract(dto.getFeesPaid()));
    }

    private HostelStudentDTO toDto(HostelStudent e) {
        HostelStudentDTO dto = new HostelStudentDTO();
        dto.setStudentId(e.getStudentId());
        dto.setStudentName(e.getStudentName());
        dto.setRoomNumber(e.getRoomNumber());
        dto.setAdmissionDate(e.getAdmissionDate());
        dto.setFeesPaid(e.getFeesPaid());
        dto.setPendingFees(e.getPendingFees());
        dto.setTotalFees(e.getFeesPaid().add(e.getPendingFees()));
        return dto;
    }
}
