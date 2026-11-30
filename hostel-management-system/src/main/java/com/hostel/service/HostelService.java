package com.hostel.service;

import com.hostel.dto.HostelStudentDTO;

import java.time.LocalDate;
import java.util.List;

public interface HostelService {
    HostelStudentDTO addStudent(HostelStudentDTO dto);
    List<HostelStudentDTO> getAllStudents();
    HostelStudentDTO getStudentById(Integer id);
    HostelStudentDTO updateStudent(Integer id, HostelStudentDTO dto);
    void deleteStudent(Integer id);

    List<HostelStudentDTO> getStudentsWithPendingFees();
    List<HostelStudentDTO> getStudentsByRoom(String roomNumber);
    List<HostelStudentDTO> getAdmissionsBetween(LocalDate start, LocalDate end);
}
