package ru.kafpin.lab2;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.kafpin.lab2.repository.EnrolleeRepository;

import java.util.List;
import java.util.stream.StreamSupport;

@Service
public class EnrolleeService {

    private final EnrolleeRepository enrolleeRepository;

    public EnrolleeService(EnrolleeRepository enrolleeRepository) {
        this.enrolleeRepository = enrolleeRepository;
    }

    public EnrolleeDTO getEnrolleeById(Long id) {
        Enrollee enrollee = enrolleeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Абитуриент не найден: " + id));
        return new EnrolleeDTO(enrollee);
    }

    public List<EnrolleeDTO> getEnrolleesByCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("Название города не может быть пустым");
        }
        Iterable<Enrollee> enrollees = enrolleeRepository.findByAddressCity(city.trim());
        return StreamSupport.stream(enrollees.spliterator(), false)
                .map(EnrolleeDTO::new)
                .toList();
    }

    public EnrolleeDTO createEnrollee(EnrolleeDTO dto) {
        if (dto.getPassingScore() < 0 || dto.getPassingScore() > 400) {
            throw new IllegalArgumentException("Некорректный проходной балл");
        }

        Enrollee enrollee = new Enrollee();
        enrollee.setLastName(dto.getLastName());
        enrollee.setFirstName(dto.getFirstName());
        enrollee.setMiddleName(dto.getMiddleName());
        enrollee.setGender(dto.getGender());
        enrollee.setNationality(dto.getNationality());
        enrollee.setBirthDate(dto.getBirthDate());
        enrollee.setPassingScore(dto.getPassingScore());

        Address address = new Address();
        address.setZipCode(dto.getZipCode());
        address.setCountry(dto.getCountry());
        address.setCity(dto.getCity());
        address.setStreet(dto.getStreet());
        address.setHouse(dto.getHouse());
        address.setApartment(dto.getApartment());
        enrollee.setAddress(address);

        Enrollee saved = enrolleeRepository.save(enrollee);
        return new EnrolleeDTO(saved);
    }

    public void deleteEnrollee(Long id) {
        enrolleeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Абитуриент не найден: " + id));
        enrolleeRepository.deleteById(id);
    }
}